package com.jesusrodriguez.combatorganizer.ui.referee

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import com.jesusrodriguez.combatorganizer.core.ui.design.Theme
import com.jesusrodriguez.combatorganizer.core.ui.icons.CombatBracketIcons
import com.jesusrodriguez.combatorganizer.model.*
import com.jesusrodriguez.combatorganizer.platform.LockLandscape
import com.jesusrodriguez.combatorganizer.ui.referee.dialogs.DQDialog
import com.jesusrodriguez.combatorganizer.ui.referee.dialogs.EndMatchDialog
import com.jesusrodriguez.combatorganizer.ui.referee.dialogs.PreMatchConfigDialog
import com.jesusrodriguez.combatorganizer.ui.referee.dialogs.SubmissionDialog

@Composable
fun RefereePanelScreen(
    viewModel: RefereePanelViewModel,
    matchId: Int,
    onBack: () -> Unit,
) {
    LockLandscape()

    val uiState by viewModel.state.collectAsState()

    RefereePanelContent(
        uiState = uiState,
        onAddScore = viewModel::addScore,
        onAddPenalty = viewModel::addPenalty,
        onSubmission = viewModel::openSubmissionDialog,
        onUndo = viewModel::undo,
        onToggleTimer = viewModel::toggleTimer,
        onResetTimer = viewModel::resetTimer,
        onEndMatch = viewModel::openEndMatchDialog,
        onOpenSettings = viewModel::openPreMatchConfig,
        onDQ = viewModel::openDQDialog,
        onConfirmSubmission = viewModel::confirmSubmission,
        onDismissSubmission = viewModel::dismissSubmissionDialog,
        onConfirmEndMatch = viewModel::confirmEndMatch,
        onDismissEndMatch = viewModel::dismissEndMatchDialog,
        onApplyConfig = viewModel::applyMatchConfig,
        onDismissConfig = viewModel::dismissPreMatchConfig,
        onConfirmDQ = viewModel::confirmDQ,
        onDismissDQ = viewModel::dismissDQDialog,
        getUndoText = viewModel::getUndoText,
        onBack = onBack,
    )
}

@Composable
private fun RefereePanelContent(
    uiState: RefereePanelUiState,
    onAddScore: (Corner, String, Int) -> Unit,
    onAddPenalty: (Corner) -> Unit,
    onSubmission: (Corner) -> Unit,
    onUndo: () -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onEndMatch: () -> Unit,
    onOpenSettings: () -> Unit,
    onDQ: () -> Unit,
    onConfirmSubmission: () -> Unit,
    onDismissSubmission: () -> Unit,
    onConfirmEndMatch: (Corner, WinMethod) -> Unit,
    onDismissEndMatch: () -> Unit,
    onApplyConfig: (MatchConfig) -> Unit,
    onDismissConfig: () -> Unit,
    onConfirmDQ: (Corner) -> Unit,
    onDismissDQ: () -> Unit,
    getUndoText: () -> String,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colors.backgroundPrimary),
    ) {
        // Top Status Bar
        TopStatusBar(
            matchInfo = uiState.matchInfo,
            connectedDisplays = uiState.connectedDisplays,
            onBack = onBack,
        )

        // Main 3-column layout
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Red corner
            CornerPanel(
                modifier = Modifier.weight(1f),
                name = uiState.redName,
                gym = uiState.redGym,
                score = uiState.redScore,
                cornerColor = Theme.colors.redCorner,
                cornerBg = Theme.colors.redCornerBg,
                corner = Corner.RED,
                onAddScore = onAddScore,
                onAddPenalty = { onAddPenalty(Corner.RED) },
                onSubmission = { onSubmission(Corner.RED) },
            )

            // Center panel
            CenterPanel(
                modifier = Modifier.weight(1f),
                roundInfo = uiState.roundInfo,
                timeRemaining = uiState.timeRemaining,
                matchState = uiState.matchState,
                onToggleTimer = onToggleTimer,
                onEndMatch = onEndMatch,
            )

            // Blue corner
            CornerPanel(
                modifier = Modifier.weight(1f),
                name = uiState.blueName,
                gym = uiState.blueGym,
                score = uiState.blueScore,
                cornerColor = Theme.colors.blueCorner,
                cornerBg = Theme.colors.blueCornerBg,
                corner = Corner.BLUE,
                onAddScore = onAddScore,
                onAddPenalty = { onAddPenalty(Corner.BLUE) },
                onSubmission = { onSubmission(Corner.BLUE) },
            )
        }

        // Bottom Control Strip
        BottomControlStrip(
            undoEnabled = uiState.history.isNotEmpty(),
            undoText = getUndoText(),
            onUndo = onUndo,
            onSettings = onOpenSettings,
            onResetTimer = onResetTimer,
            onDQ = onDQ,
        )
    }

    // Dialogs
    if (uiState.showSubmissionDialog) {
        val name = if (uiState.submissionCorner == Corner.RED) uiState.redName else uiState.blueName
        val club = if (uiState.submissionCorner == Corner.RED) uiState.redGym else uiState.blueGym
        SubmissionDialog(
            corner = uiState.submissionCorner,
            athleteName = name,
            club = club,
            onConfirm = onConfirmSubmission,
            onDismiss = onDismissSubmission,
        )
    }

    if (uiState.showEndMatchDialog) {
        EndMatchDialog(
            redName = uiState.redName,
            redScore = uiState.redScore,
            blueName = uiState.blueName,
            blueScore = uiState.blueScore,
            onConfirm = onConfirmEndMatch,
            onDismiss = onDismissEndMatch,
        )
    }

    if (uiState.showPreMatchConfig) {
        PreMatchConfigDialog(
            onApply = onApplyConfig,
            onDismiss = onDismissConfig,
        )
    }

    if (uiState.showDQDialog) {
        DQDialog(
            redAthlete = uiState.redName,
            blueAthlete = uiState.blueName,
            onConfirm = onConfirmDQ,
            onDismiss = onDismissDQ,
        )
    }
}

@Composable
private fun TopStatusBar(
    matchInfo: String,
    connectedDisplays: Int,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(Theme.colors.surfacePrimary)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = CombatBracketIcons.ArrowBack,
                    contentDescription = "Back",
                    tint = Theme.colors.textPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = matchInfo,
                color = Theme.colors.textPrimary,
                fontSize = 14.sp,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = CombatBracketIcons.Wifi,
                contentDescription = null,
                tint = Theme.colors.startGreen,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = "$connectedDisplays displays connected",
                color = Theme.colors.textSecondary,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun CornerPanel(
    modifier: Modifier,
    name: String,
    gym: String,
    score: Score,
    cornerColor: Color,
    cornerBg: Color,
    corner: Corner,
    onAddScore: (Corner, String, Int) -> Unit,
    onAddPenalty: () -> Unit,
    onSubmission: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(cornerBg)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Athlete info
        Text(
            text = name,
            color = Theme.colors.textPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = gym,
            color = Theme.colors.textSecondary,
            fontSize = 14.sp,
        )

        Spacer(Modifier.height(4.dp))

        // Score display with advantages and penalties
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "${score.points}",
                color = Theme.colors.textPrimary,
                fontSize = 120.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                lineHeight = 120.sp,
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Text(
                    text = "${score.advantages} adv",
                    color = cornerColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${score.penalties} pen",
                    color = Theme.colors.textSecondary,
                    fontSize = 14.sp,
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        // BJJ Action Buttons - 3-column grid (first 5: Takedown, Sweep, Guard Pass, Mount, Back Control)
        val actions = DEFAULT_BJJ_ACTIONS
        val gridActions = actions.dropLast(1) // All except Advantage
        for (rowStart in 0 until gridActions.size step 3) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                val rowEnd = (rowStart + 3).coerceAtMost(gridActions.size)
                for (i in rowStart until rowEnd) {
                    val action = gridActions[i]
                    BJJActionButton(
                        label = action.label,
                        points = action.points,
                        color = cornerColor,
                        onClick = { onAddScore(corner, action.label, action.points) },
                        modifier = Modifier.weight(1f),
                    )
                }
                // Fill remaining slots if row not full
                val remaining = 3 - (rowEnd - rowStart)
                repeat(remaining) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
        // Advantage button spanning full width
        val advantageAction = actions.last()
        BJJActionButton(
            label = advantageAction.label,
            points = advantageAction.points,
            color = cornerColor,
            onClick = { onAddScore(corner, advantageAction.label, advantageAction.points) },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(4.dp))

        // Penalty + Submission
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedButton(
                onClick = onAddPenalty,
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Theme.colors.penaltyYellow,
                ),
                border = BorderStroke(2.dp, Theme.colors.penaltyYellow),
            ) {
                Text("PENALTY", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            OutlinedButton(
                onClick = onSubmission,
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Theme.colors.textPrimary,
                ),
            ) {
                Text("SUBMISSION", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun BJJActionButton(
    label: String,
    points: Int,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(72.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.White,
        ),
    ) {
        Text(
            text = if (points > 0) "$label +$points" else label,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CenterPanel(
    modifier: Modifier,
    roundInfo: String,
    timeRemaining: Int,
    matchState: MatchState,
    onToggleTimer: () -> Unit,
    onEndMatch: () -> Unit,
) {
    val minutes = timeRemaining / 60
    val seconds = timeRemaining % 60
    val timerText = "%d:%02d".format(minutes, seconds)

    val timerColor = when {
        timeRemaining <= 10 -> Theme.colors.timerDanger
        timeRemaining <= 30 -> Theme.colors.timerWarning
        else -> Theme.colors.textPrimary
    }

    val matchStateColor = when (matchState) {
        MatchState.RUNNING -> Theme.colors.startGreen
        MatchState.PAUSED -> Theme.colors.pauseOrange
        MatchState.PENDING -> Theme.colors.statusPending
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(Theme.colors.backgroundPrimary)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = roundInfo,
            color = Theme.colors.textSecondary,
            fontSize = 14.sp,
        )

        Spacer(Modifier.height(16.dp))

        // Timer
        Text(
            text = timerText,
            color = timerColor,
            fontSize = 96.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            lineHeight = 96.sp,
        )

        Spacer(Modifier.height(8.dp))

        // Match state chip
        SuggestionChip(
            onClick = {},
            label = {
                Text(
                    text = matchState.name,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            },
            colors = SuggestionChipDefaults.suggestionChipColors(
                containerColor = matchStateColor,
            ),
        )

        Spacer(Modifier.height(24.dp))

        // START/PAUSE button
        Button(
            onClick = onToggleTimer,
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (matchState == MatchState.RUNNING) Theme.colors.pauseOrange else Theme.colors.startGreen,
                contentColor = Color.White,
            ),
        ) {
            Icon(
                imageVector = if (matchState == MatchState.RUNNING) CombatBracketIcons.Pause else CombatBracketIcons.PlayArrow,
                contentDescription = null,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (matchState == MatchState.RUNNING) "PAUSE" else "START",
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
            )
        }

        Spacer(Modifier.height(12.dp))

        // END MATCH button
        Button(
            onClick = onEndMatch,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Theme.colors.timerDanger,
                contentColor = Color.White,
            ),
        ) {
            Icon(
                imageVector = CombatBracketIcons.Stop,
                contentDescription = null,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "END MATCH",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
            )
        }
    }
}

@Composable
private fun BottomControlStrip(
    undoEnabled: Boolean,
    undoText: String,
    onUndo: () -> Unit,
    onSettings: () -> Unit,
    onResetTimer: () -> Unit,
    onDQ: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(Theme.colors.surfacePrimary)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // UNDO
        OutlinedButton(
            onClick = onUndo,
            enabled = undoEnabled,
            modifier = Modifier.weight(1f).height(48.dp),
            shape = RoundedCornerShape(12.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("UNDO", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    text = undoText,
                    fontSize = 10.sp,
                    color = Theme.colors.textTertiary,
                    maxLines = 1,
                )
            }
        }

        // SETTINGS
        OutlinedButton(
            onClick = onSettings,
            modifier = Modifier.weight(1f).height(48.dp),
            shape = RoundedCornerShape(12.dp),
        ) {
            Icon(
                imageVector = CombatBracketIcons.Settings,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text("SETTINGS", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        // RESET TIMER
        OutlinedButton(
            onClick = onResetTimer,
            modifier = Modifier.weight(1f).height(48.dp),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text("RESET TIMER", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        // DQ
        OutlinedButton(
            onClick = onDQ,
            modifier = Modifier.weight(1f).height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Theme.colors.timerDanger,
            ),
            border = BorderStroke(2.dp, Theme.colors.timerDanger),
        ) {
            Text("DQ", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}
