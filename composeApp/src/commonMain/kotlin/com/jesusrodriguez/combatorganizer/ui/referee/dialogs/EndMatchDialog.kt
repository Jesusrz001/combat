package com.jesusrodriguez.combatorganizer.ui.referee.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jesusrodriguez.combatorganizer.core.ui.design.Theme
import com.jesusrodriguez.combatorganizer.core.ui.icons.CombatBracketIcons
import com.jesusrodriguez.combatorganizer.model.*

@Composable
fun EndMatchDialog(
    redName: String,
    redScore: Score,
    blueName: String,
    blueScore: Score,
    onConfirm: (winner: Corner, method: WinMethod) -> Unit,
    onDismiss: () -> Unit,
) {
    val result = determineWinner(redScore, blueScore)
    var manualWinner by remember { mutableStateOf<Corner?>(null) }
    var winMethod by remember { mutableStateOf(WinMethod.POINTS) }
    var showMethodDropdown by remember { mutableStateOf(false) }

    val finalWinner = if (result.isTied) manualWinner else result.winner

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Theme.colors.cardSurface,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "Match Complete — Select Winner",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Theme.colors.textPrimary,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                // Score summary
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = redName,
                            color = Theme.colors.redCorner,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        )
                        Text(
                            text = "${redScore.points}pts (${redScore.advantages}adv, ${redScore.penalties}pen)",
                            color = Theme.colors.textSecondary,
                            fontSize = 14.sp,
                        )
                    }
                    Text(
                        text = "VS",
                        color = Theme.colors.textSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End,
                    ) {
                        Text(
                            text = blueName,
                            color = Theme.colors.blueCorner,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            textAlign = TextAlign.End,
                        )
                        Text(
                            text = "${blueScore.points}pts (${blueScore.advantages}adv, ${blueScore.penalties}pen)",
                            color = Theme.colors.textSecondary,
                            fontSize = 14.sp,
                            textAlign = TextAlign.End,
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Result banner
                if (!result.isTied) {
                    val winnerLabel = if (result.winner == Corner.RED) "RED" else "BLUE"
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Theme.colors.startGreen.copy(alpha = 0.1f),
                                RoundedCornerShape(12.dp),
                            )
                            .border(2.dp, Theme.colors.startGreen, RoundedCornerShape(12.dp))
                            .padding(16.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = CombatBracketIcons.CheckCircle,
                                contentDescription = null,
                                tint = Theme.colors.startGreen,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "$winnerLabel WINS BY ${result.reason.uppercase()}",
                                color = Theme.colors.startGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                            )
                        }
                    }
                } else {
                    // Tied - referee decision required
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Theme.colors.penaltyYellow.copy(alpha = 0.1f),
                                RoundedCornerShape(12.dp),
                            )
                            .border(2.dp, Theme.colors.penaltyYellow, RoundedCornerShape(12.dp))
                            .padding(16.dp),
                    ) {
                        Text(
                            text = "TIED — Referee Decision Required",
                            color = Theme.colors.penaltyYellow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // Manual winner selection
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Button(
                            onClick = { manualWinner = Corner.RED },
                            modifier = Modifier.weight(1f).height(72.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (manualWinner == Corner.RED) Theme.colors.redCorner else Color.Transparent,
                                contentColor = if (manualWinner == Corner.RED) Color.White else Theme.colors.redCorner,
                            ),
                            border = if (manualWinner != Corner.RED) {
                                BorderStroke(1.dp, Theme.colors.redCorner)
                            } else null,
                        ) {
                            Text("RED WINS", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                        Button(
                            onClick = { manualWinner = Corner.BLUE },
                            modifier = Modifier.weight(1f).height(72.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (manualWinner == Corner.BLUE) Theme.colors.blueCorner else Color.Transparent,
                                contentColor = if (manualWinner == Corner.BLUE) Color.White else Theme.colors.blueCorner,
                            ),
                            border = if (manualWinner != Corner.BLUE) {
                                BorderStroke(1.dp, Theme.colors.blueCorner)
                            } else null,
                        ) {
                            Text("BLUE WINS", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Win method selector
                Text(
                    text = "Win Method",
                    color = Theme.colors.textSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                Box {
                    OutlinedButton(
                        onClick = { showMethodDropdown = true },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(
                            text = winMethod.displayName,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Start,
                        )
                    }
                    DropdownMenu(
                        expanded = showMethodDropdown,
                        onDismissRequest = { showMethodDropdown = false },
                    ) {
                        WinMethod.entries.forEach { method ->
                            DropdownMenuItem(
                                text = { Text(method.displayName) },
                                onClick = {
                                    winMethod = method
                                    showMethodDropdown = false
                                },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { finalWinner?.let { onConfirm(it, winMethod) } },
                enabled = finalWinner != null,
                modifier = Modifier.height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Theme.colors.startGreen,
                    contentColor = Color.White,
                ),
            ) {
                Text("CONFIRM RESULT", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.height(56.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("BACK TO MATCH", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        },
    )
}
