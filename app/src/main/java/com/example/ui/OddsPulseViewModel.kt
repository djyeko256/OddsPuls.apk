package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BetTipsStoreRepository
import com.example.data.ai.SampleAiTipsRepository
import com.example.data.local.AppDatabase
import com.example.model.DailyBetSlip
import com.example.model.OddsTarget
import com.example.model.SlipStatus
import com.example.model.SportFilter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

sealed interface DailySlipUiState {
    data object Loading : DailySlipUiState
    data class Success(val slip: DailyBetSlip) : DailySlipUiState
    data class Error(val message: String) : DailySlipUiState
}

data class DateSlot(
    val offsetDays: Int,
    val dateKey: String,
    val shortLabel: String,
    val fullDisplayDate: String
)

data class TrackerStats(
    val totalSlips: Int = 0,
    val wonCount: Int = 0,
    val lostCount: Int = 0,
    val pendingCount: Int = 0,
    val winRatePercent: Int = 0,
    val bestWonOdds: Double = 0.0
)

data class CalculatorLeg(
    val id: String,
    val label: String,
    val oddsText: String
)

data class OddsCalculatorState(
    val stakeText: String = "25",
    val legs: List<CalculatorLeg> = listOf(
        CalculatorLeg("c1", "Selection 1", "1.65"),
        CalculatorLeg("c2", "Selection 2", "1.75"),
        CalculatorLeg("c3", "Selection 3", "1.80")
    )
) {
    val parsedOdds: List<Double>
        get() = legs.mapNotNull { it.oddsText.toDoubleOrNull()?.takeIf { v -> v > 1.0 } }

    val combinedOdds: Double
        get() {
            val valid = parsedOdds
            if (valid.isEmpty()) return 1.0
            val product = valid.fold(1.0) { acc, v -> acc * v }
            return (product * 100.0).roundToInt() / 100.0
        }

    val impliedProbabilityPercent: Double
        get() {
            if (combinedOdds <= 1.0) return 0.0
            return ((100.0 / combinedOdds) * 10.0).roundToInt() / 10.0
        }

    val potentialPayout: Double
        get() {
            val stake = stakeText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            return ((stake * combinedOdds) * 100.0).roundToInt() / 100.0
        }
}

class OddsPulseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BetTipsStoreRepository by lazy {
        val db = AppDatabase.getInstance(application)
        BetTipsStoreRepository(
            betSlipDao = db.betSlipDao(),
            aiTipsRepository = SampleAiTipsRepository()
        )
    }

    val dateSlots: List<DateSlot> = buildDateSlots()

    private val _selectedDateOffset = MutableStateFlow(0)
    val selectedDateOffset: StateFlow<Int> = _selectedDateOffset.asStateFlow()

    private val _selectedTarget = MutableStateFlow(OddsTarget.ODD_5)
    val selectedTarget: StateFlow<OddsTarget> = _selectedTarget.asStateFlow()

    private val _selectedSport = MutableStateFlow(SportFilter.ALL)
    val selectedSport: StateFlow<SportFilter> = _selectedSport.asStateFlow()

    private val _stakeText = MutableStateFlow("25")
    val stakeText: StateFlow<String> = _stakeText.asStateFlow()

    private val _expandedLegId = MutableStateFlow<String?>(null)
    val expandedLegId: StateFlow<String?> = _expandedLegId.asStateFlow()

    private val _dailyUiState = MutableStateFlow<DailySlipUiState>(DailySlipUiState.Loading)
    val dailyUiState: StateFlow<DailySlipUiState> = _dailyUiState.asStateFlow()

    private val _calculatorState = MutableStateFlow(OddsCalculatorState())
    val calculatorState: StateFlow<OddsCalculatorState> = _calculatorState.asStateFlow()

    private var variationSeed = 0

    val savedSlips: StateFlow<List<DailyBetSlip>> = repository.savedSlips
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val trackerStats: StateFlow<TrackerStats> = savedSlips
        .map { slips ->
            val won = slips.count { it.status == SlipStatus.WON }
            val lost = slips.count { it.status == SlipStatus.LOST }
            val pending = slips.count { it.status == SlipStatus.PENDING }
            val settled = won + lost
            val winRate = if (settled > 0) ((won.toDouble() / settled) * 100.0).roundToInt() else 0
            val bestWon = slips.filter { it.status == SlipStatus.WON }.maxOfOrNull { it.combinedOdds } ?: 0.0
            TrackerStats(
                totalSlips = slips.size,
                wonCount = won,
                lostCount = lost,
                pendingCount = pending,
                winRatePercent = winRate,
                bestWonOdds = bestWon
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TrackerStats()
        )

    init {
        loadSlip(forceRefresh = false)
    }

    fun selectOddsTarget(target: OddsTarget) {
        if (_selectedTarget.value != target) {
            _selectedTarget.value = target
            _expandedLegId.value = null
            loadSlip(forceRefresh = false)
        }
    }

    fun selectSport(sport: SportFilter) {
        if (_selectedSport.value != sport) {
            _selectedSport.value = sport
            _expandedLegId.value = null
            loadSlip(forceRefresh = false)
        }
    }

    fun selectDateOffset(offsetDays: Int) {
        if (_selectedDateOffset.value != offsetDays) {
            _selectedDateOffset.value = offsetDays
            _expandedLegId.value = null
            loadSlip(forceRefresh = false)
        }
    }

    fun refreshCurrentSlip() {
        variationSeed += 1
        _expandedLegId.value = null
        loadSlip(forceRefresh = true)
    }

    fun updateStake(value: String) {
        if (value.isEmpty() || value.matches(Regex("^\\d{0,6}(\\.\\d{0,2})?$"))) {
            _stakeText.value = value
        }
    }

    fun toggleLegExpanded(legId: String) {
        _expandedLegId.value = if (_expandedLegId.value == legId) null else legId
    }

    fun toggleSaveCurrentSlip() {
        val current = (_dailyUiState.value as? DailySlipUiState.Success)?.slip ?: return
        viewModelScope.launch {
            repository.toggleSaveSlip(current)
            _dailyUiState.value = DailySlipUiState.Success(current.copy(isSaved = !current.isSaved))
        }
    }

    fun updateSlipStatus(slipId: String, status: SlipStatus) {
        viewModelScope.launch {
            repository.updateSlipStatus(slipId, status)
            val current = (_dailyUiState.value as? DailySlipUiState.Success)?.slip
            if (current != null && current.id == slipId) {
                _dailyUiState.value = DailySlipUiState.Success(current.copy(status = status))
            }
        }
    }

    fun removeSavedSlip(slipId: String) {
        viewModelScope.launch {
            repository.deleteSlip(slipId)
        }
    }

    fun updateCalculatorStake(value: String) {
        if (value.isEmpty() || value.matches(Regex("^\\d{0,6}(\\.\\d{0,2})?$"))) {
            _calculatorState.update { it.copy(stakeText = value) }
        }
    }

    fun updateCalculatorLegOdds(legId: String, odds: String) {
        if (odds.isEmpty() || odds.matches(Regex("^\\d{0,3}(\\.\\d{0,2})?$"))) {
            _calculatorState.update { state ->
                state.copy(
                    legs = state.legs.map { leg ->
                        if (leg.id == legId) leg.copy(oddsText = odds) else leg
                    }
                )
            }
        }
    }

    fun updateCalculatorLegLabel(legId: String, label: String) {
        _calculatorState.update { state ->
            state.copy(
                legs = state.legs.map { leg ->
                    if (leg.id == legId) leg.copy(label = label) else leg
                }
            )
        }
    }

    fun addCalculatorLeg() {
        _calculatorState.update { state ->
            if (state.legs.size >= 10) return@update state
            val nextNum = state.legs.size + 1
            state.copy(
                legs = state.legs + CalculatorLeg(
                    id = "c_${System.currentTimeMillis()}",
                    label = "Selection $nextNum",
                    oddsText = "1.50"
                )
            )
        }
    }

    fun removeCalculatorLeg(legId: String) {
        _calculatorState.update { state ->
            if (state.legs.size <= 1) return@update state
            state.copy(legs = state.legs.filterNot { it.id == legId })
        }
    }

    fun loadCurrentSlipIntoCalculator() {
        val current = (_dailyUiState.value as? DailySlipUiState.Success)?.slip ?: return
        _calculatorState.update { state ->
            state.copy(
                stakeText = _stakeText.value.ifBlank { "25" },
                legs = current.legs.mapIndexed { idx, leg ->
                    CalculatorLeg(
                        id = "imported_$idx",
                        label = "${leg.matchTitle} (${leg.pickMarket})",
                        oddsText = String.format(Locale.US, "%.2f", leg.odds)
                    )
                }
            )
        }
    }

    private fun loadSlip(forceRefresh: Boolean) {
        val slot = dateSlots.firstOrNull { it.offsetDays == _selectedDateOffset.value } ?: dateSlots.first()
        val target = _selectedTarget.value
        val sport = _selectedSport.value

        viewModelScope.launch {
            _dailyUiState.value = DailySlipUiState.Loading
            try {
                val result = repository.getOrGenerateDailySlip(
                    dateKey = slot.dateKey,
                    displayDate = slot.fullDisplayDate,
                    oddsTarget = target,
                    sportFilter = sport,
                    forceRefresh = forceRefresh,
                    variationSeed = variationSeed
                )
                result.fold(
                    onSuccess = { slip ->
                        _dailyUiState.value = DailySlipUiState.Success(slip)
                    },
                    onFailure = { error ->
                        _dailyUiState.value = DailySlipUiState.Error(
                            error.localizedMessage ?: "Unable to generate daily AI slip."
                        )
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _dailyUiState.value = DailySlipUiState.Error(
                    e.localizedMessage ?: "Unexpected error loading AI slip."
                )
            }
        }
    }

    private fun buildDateSlots(): List<DateSlot> {
        val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val shortFormat = SimpleDateFormat("EEE d", Locale.US)
        val fullFormat = SimpleDateFormat("EEE, MMM d", Locale.US)

        return listOf(-2, -1, 0, 1).map { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, offset)
            val date = cal.time
            val shortLabel = when (offset) {
                0 -> "Today"
                -1 -> "Yesterday"
                1 -> "Tomorrow"
                else -> shortFormat.format(date)
            }
            DateSlot(
                offsetDays = offset,
                dateKey = keyFormat.format(date),
                shortLabel = shortLabel,
                fullDisplayDate = fullFormat.format(date)
            )
        }
    }
}
