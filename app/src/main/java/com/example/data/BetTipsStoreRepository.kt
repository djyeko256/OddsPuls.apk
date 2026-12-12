package com.example.data

import com.example.data.ai.AiTipsRepository
import com.example.data.local.BetSlipDao
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.model.DailyBetSlip
import com.example.model.OddsTarget
import com.example.model.SlipStatus
import com.example.model.SportFilter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BetTipsStoreRepository(
    private val betSlipDao: BetSlipDao,
    private val aiTipsRepository: AiTipsRepository
) {
    val isSampleMode: Boolean
        get() = aiTipsRepository.isSampleMode

    val allSlips: Flow<List<DailyBetSlip>> =
        betSlipDao.observeAllSlips().map { list -> list.map { it.toDomain() } }

    val savedSlips: Flow<List<DailyBetSlip>> =
        betSlipDao.observeSavedSlips().map { list -> list.map { it.toDomain() } }

    suspend fun getOrGenerateDailySlip(
        dateKey: String,
        displayDate: String,
        oddsTarget: OddsTarget,
        sportFilter: SportFilter,
        forceRefresh: Boolean = false,
        variationSeed: Int = 0
    ): Result<DailyBetSlip> {
        if (!forceRefresh) {
            val cached = betSlipDao.findDailySlip(
                dateKey = dateKey,
                oddsTarget = oddsTarget.name,
                sportFilter = sportFilter.name
            )
            if (cached != null) {
                return Result.success(cached.toDomain())
            }
        }

        val generated = aiTipsRepository.generateDailySlip(
            dateKey = dateKey,
            displayDate = displayDate,
            oddsTarget = oddsTarget,
            sportFilter = sportFilter,
            variationSeed = variationSeed
        )

        generated.onSuccess { slip ->
            betSlipDao.upsertSlip(slip.toEntity())
        }
        return generated
    }

    suspend fun toggleSaveSlip(slip: DailyBetSlip) {
        val updated = slip.copy(isSaved = !slip.isSaved)
        betSlipDao.upsertSlip(updated.toEntity())
    }

    suspend fun updateSlipStatus(slipId: String, status: SlipStatus) {
        betSlipDao.updateStatus(slipId, status.name)
    }

    suspend fun deleteSlip(slipId: String) {
        betSlipDao.deleteSlip(slipId)
    }
}
