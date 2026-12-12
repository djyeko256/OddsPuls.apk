package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DailyBetSlip
import com.example.model.OddsTarget
import com.example.model.SportFilter
import com.example.ui.DailySlipUiState
import com.example.ui.DateSlot
import com.example.ui.components.BetLegCard
import com.example.ui.components.DateSlotRow
import com.example.ui.components.HeroDailyBanner
import com.example.ui.components.OddsTargetSelector
import com.example.ui.components.ResponsibleDisclaimerFooter
import com.example.ui.components.SampleModeNoticeBanner
import com.example.ui.components.SportFilterRow
import com.example.ui.components.StakePayoutCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.MintSignal

@Composable
fun DailySlipScreen(
    uiState: DailySlipUiState,
    dateSlots: List<DateSlot>,
    selectedDateOffset: Int,
    selectedTarget: OddsTarget,
    selectedSport: SportFilter,
    stakeText: String,
    expandedLegId: String?,
    onSelectDateOffset: (Int) -> Unit,
    onSelectTarget: (OddsTarget) -> Unit,
    onSelectSport: (SportFilter) -> Unit,
    onRefreshSlip: () -> Unit,
    onToggleSaveSlip: () -> Unit,
    onCopySlip: (DailyBetSlip) -> Unit,
    onStakeChange: (String) -> Unit,
    onToggleLegExpand: (String) -> Unit,
    onOpenInOddsLab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSlot = dateSlots.firstOrNull { it.offsetDays == selectedDateOffset } ?: dateSlots.first()
    val accentColor = if (selectedTarget == OddsTarget.ODD_5) MintSignal else AmberGold

    val currentSlip = (uiState as? DailySlipUiState.Success)?.slip

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SampleModeNoticeBanner()
            }

            item {
                HeroDailyBanner(
                    selectedTarget = selectedTarget,
                    displayDate = activeSlot.fullDisplayDate,
                    combinedOdds = currentSlip?.combinedOdds,
                    averageConfidence = currentSlip?.averageConfidence
                )
            }

            item {
                OddsTargetSelector(
                    selectedTarget = selectedTarget,
                    onSelectTarget = onSelectTarget
                )
            }

            item {
                DateSlotRow(
                    slots = dateSlots,
                    selectedOffset = selectedDateOffset,
                    onSelectOffset = onSelectDateOffset
                )
            }

            item {
                SportFilterRow(
                    selectedSport = selectedSport,
                    onSelectSport = onSelectSport
                )
            }

            when (uiState) {
                is DailySlipUiState.Loading -> {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = accentColor)
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Building ${selectedTarget.label} AI slip...",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                is DailySlipUiState.Error -> {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = "Error",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = uiState.message,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = onRefreshSlip,
                                    modifier = Modifier.testTag("retry_slip_button")
                                ) {
                                    Text("Try Again")
                                }
                            }
                        }
                    }
                }

                is DailySlipUiState.Success -> {
                    val slip = uiState.slip

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = slip.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${slip.legs.size} Legs",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = accentColor
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = slip.aiSummary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    itemsIndexed(slip.legs, key = { _, leg -> leg.id }) { index, leg ->
                        BetLegCard(
                            leg = leg,
                            index = index,
                            expanded = expandedLegId == leg.id,
                            accentColor = accentColor,
                            onToggleExpand = { onToggleLegExpand(leg.id) }
                        )
                    }

                    item {
                        StakePayoutCard(
                            stakeText = stakeText,
                            combinedOdds = slip.combinedOdds,
                            accentColor = accentColor,
                            onStakeChange = onStakeChange
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onToggleSaveSlip,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("save_slip_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentColor,
                                    contentColor = MaterialTheme.colorScheme.background
                                )
                            ) {
                                Icon(
                                    imageVector = if (slip.isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (slip.isSaved) stringResource(R.string.saved_slip) else stringResource(R.string.save_slip),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            FilledTonalButton(
                                onClick = { onCopySlip(slip) },
                                modifier = Modifier
                                    .height(50.dp)
                                    .testTag("copy_slip_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(R.string.copy_slip),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.copy_slip))
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onRefreshSlip,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("refresh_slip_button"),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.generate_slip))
                            }

                            OutlinedButton(
                                onClick = onOpenInOddsLab,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("open_in_lab_button"),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Calculate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Test in Odds Lab")
                            }
                        }
                    }
                }
            }

            item {
                ResponsibleDisclaimerFooter()
            }
        }
    }
}
