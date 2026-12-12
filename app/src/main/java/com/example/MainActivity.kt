package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.DailyBetSlip
import com.example.ui.DailySlipUiState
import com.example.ui.OddsPulseViewModel
import com.example.ui.screens.DailySlipScreen
import com.example.ui.screens.OddsLabScreen
import com.example.ui.screens.TrackerScreen
import com.example.ui.theme.OddsPulseTheme
import com.example.ui.theme.PitchObsidian
import kotlinx.coroutines.launch
import java.util.Locale

private const val ROUTE_DAILY = "daily"
private const val ROUTE_TRACKER = "tracker"
private const val ROUTE_ODDS_LAB = "odds_lab"

private data class NavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val appTabs = listOf(
    NavTab(
        route = ROUTE_DAILY,
        labelRes = R.string.tab_daily,
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome
    ),
    NavTab(
        route = ROUTE_TRACKER,
        labelRes = R.string.tab_history,
        selectedIcon = Icons.Rounded.Analytics,
        unselectedIcon = Icons.Outlined.Analytics
    ),
    NavTab(
        route = ROUTE_ODDS_LAB,
        labelRes = R.string.tab_calculator,
        selectedIcon = Icons.Rounded.Calculate,
        unselectedIcon = Icons.Outlined.Calculate
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(PitchObsidian.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(PitchObsidian.toArgb())
        )
        setContent {
            OddsPulseTheme(darkTheme = true) {
                OddsPulseApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OddsPulseApp(viewModel: OddsPulseViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_DAILY

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val dailyUiState by viewModel.dailyUiState.collectAsStateWithLifecycle()
    val selectedDateOffset by viewModel.selectedDateOffset.collectAsStateWithLifecycle()
    val selectedTarget by viewModel.selectedTarget.collectAsStateWithLifecycle()
    val selectedSport by viewModel.selectedSport.collectAsStateWithLifecycle()
    val stakeText by viewModel.stakeText.collectAsStateWithLifecycle()
    val expandedLegId by viewModel.expandedLegId.collectAsStateWithLifecycle()
    val savedSlips by viewModel.savedSlips.collectAsStateWithLifecycle()
    val trackerStats by viewModel.trackerStats.collectAsStateWithLifecycle()
    val calculatorState by viewModel.calculatorState.collectAsStateWithLifecycle()

    val copiedMessage = stringResource(R.string.copied_snackbar)
    val savedMessage = stringResource(R.string.saved_snackbar)

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        appTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            val label = stringResource(tab.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        appTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            val label = stringResource(tab.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_rail_${tab.route}")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_DAILY,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_DAILY) {
                        DailySlipScreen(
                            uiState = dailyUiState,
                            dateSlots = viewModel.dateSlots,
                            selectedDateOffset = selectedDateOffset,
                            selectedTarget = selectedTarget,
                            selectedSport = selectedSport,
                            stakeText = stakeText,
                            expandedLegId = expandedLegId,
                            onSelectDateOffset = viewModel::selectDateOffset,
                            onSelectTarget = viewModel::selectOddsTarget,
                            onSelectSport = viewModel::selectSport,
                            onRefreshSlip = viewModel::refreshCurrentSlip,
                            onToggleSaveSlip = {
                                val wasSaved = (dailyUiState as? DailySlipUiState.Success)?.slip?.isSaved == true
                                viewModel.toggleSaveCurrentSlip()
                                if (!wasSaved) {
                                    scope.launch { snackbarHostState.showSnackbar(savedMessage) }
                                }
                            },
                            onCopySlip = { slip ->
                                copySlipToClipboard(context, slip)
                                scope.launch { snackbarHostState.showSnackbar(copiedMessage) }
                            },
                            onStakeChange = viewModel::updateStake,
                            onToggleLegExpand = viewModel::toggleLegExpanded,
                            onOpenInOddsLab = {
                                viewModel.loadCurrentSlipIntoCalculator()
                                navigateToTab(ROUTE_ODDS_LAB)
                            }
                        )
                    }

                    composable(ROUTE_TRACKER) {
                        TrackerScreen(
                            stats = trackerStats,
                            savedSlips = savedSlips,
                            onUpdateStatus = viewModel::updateSlipStatus,
                            onDeleteSlip = viewModel::removeSavedSlip
                        )
                    }

                    composable(ROUTE_ODDS_LAB) {
                        OddsLabScreen(
                            state = calculatorState,
                            onStakeChange = viewModel::updateCalculatorStake,
                            onLegLabelChange = viewModel::updateCalculatorLegLabel,
                            onLegOddsChange = viewModel::updateCalculatorLegOdds,
                            onAddLeg = viewModel::addCalculatorLeg,
                            onRemoveLeg = viewModel::removeCalculatorLeg
                        )
                    }
                }
            }
        }
    }
}

private fun copySlipToClipboard(context: Context, slip: DailyBetSlip) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val formatted = buildString {
        appendLine("OddsPulse ${slip.oddsTarget.label} — ${slip.displayDate}")
        appendLine("Combined Odds: ${String.format(Locale.US, "%.2fx", slip.combinedOdds)}")
        appendLine()
        slip.legs.forEachIndexed { idx, leg ->
            appendLine("${idx + 1}. ${leg.matchTitle} (${leg.league})")
            appendLine("   Pick: ${leg.pickMarket} @ ${String.format(Locale.US, "%.2f", leg.odds)}")
        }
    }
    clipboard.setPrimaryClip(ClipData.newPlainText("OddsPulse Slip", formatted))
}
