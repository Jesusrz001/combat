package com.jesusrodriguez.combatorganizer.ui.referee.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jesusrodriguez.combatorganizer.core.ui.design.Theme
import com.jesusrodriguez.combatorganizer.core.ui.icons.CombatBracketIcons
import com.jesusrodriguez.combatorganizer.model.*

@Composable
fun PreMatchConfigDialog(
    onApply: (MatchConfig) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedPreset by remember { mutableStateOf("ibjjf-white") }
    var duration by remember { mutableIntStateOf(300) }
    var actions by remember { mutableStateOf(DEFAULT_SCORING_ACTIONS) }

    val formatDuration = { seconds: Int ->
        val mins = seconds / 60
        val secs = seconds % 60
        "%d:%02d".format(mins, secs)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Theme.colors.surfacePrimary,
        shape = RoundedCornerShape(16.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Match Settings",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Theme.colors.textPrimary,
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = CombatBracketIcons.Close,
                        contentDescription = "Close",
                        tint = Theme.colors.textPrimary,
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                // Preset selector
                Text(
                    text = "Preset",
                    color = Theme.colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    MATCH_PRESETS.forEach { preset ->
                        FilterChip(
                            selected = selectedPreset == preset.id,
                            onClick = {
                                selectedPreset = preset.id
                                duration = preset.duration
                            },
                            label = {
                                Text(
                                    text = preset.label,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Theme.colors.blueCorner,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Match Duration
                Text(
                    text = "Match Duration",
                    color = Theme.colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Theme.colors.cardSurface, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = { duration = (duration - 30).coerceAtLeast(60) },
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                    ) {
                        Icon(
                            imageVector = CombatBracketIcons.Remove,
                            contentDescription = "Decrease",
                            tint = Theme.colors.textPrimary,
                        )
                    }
                    Text(
                        text = formatDuration(duration),
                        color = Theme.colors.textPrimary,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = { duration = (duration + 30).coerceAtMost(1800) },
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                    ) {
                        Icon(
                            imageVector = CombatBracketIcons.Add,
                            contentDescription = "Increase",
                            tint = Theme.colors.textPrimary,
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Scoring Actions
                Text(
                    text = "Scoring Actions",
                    color = Theme.colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
                Spacer(Modifier.height(8.dp))
                actions.forEachIndexed { index, action ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .background(Theme.colors.cardSurface, RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = action.name,
                                color = Theme.colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "+${action.points} points",
                                color = Theme.colors.textSecondary,
                                fontSize = 14.sp,
                            )
                        }
                        Switch(
                            checked = action.enabled,
                            onCheckedChange = { checked ->
                                actions = actions.toMutableList().apply {
                                    this[index] = action.copy(enabled = checked)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = Theme.colors.blueCorner,
                            ),
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Tiebreaker Order
                Text(
                    text = "Tiebreaker Order",
                    color = Theme.colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Theme.colors.cardSurface, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                ) {
                    DEFAULT_TIEBREAKER_ORDER.forEachIndexed { index, item ->
                        Text(
                            text = "${index + 1}. $item",
                            color = Theme.colors.textPrimary,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Penalty Escalation
                Text(
                    text = "Penalty Escalation",
                    color = Theme.colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Theme.colors.cardSurface, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                ) {
                    DEFAULT_PENALTY_ESCALATION.forEach { item ->
                        Text(
                            text = item,
                            color = Theme.colors.textSecondary,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApply(MatchConfig(
                        preset = selectedPreset,
                        duration = duration,
                        actions = actions,
                    ))
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Theme.colors.primary,
                    contentColor = Color.White,
                ),
            ) {
                Text("APPLY", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
    )
}
