package com.jesusrodriguez.combatorganizer.ui.bracket

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jesusrodriguez.combatorganizer.core.ui.design.Theme
import com.jesusrodriguez.combatorganizer.core.ui.icons.CombatBracketIcons
import com.jesusrodriguez.combatorganizer.data.HardcodedData
import com.jesusrodriguez.combatorganizer.model.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BracketViewScreen(
    tournamentId: String,
    onBack: () -> Unit,
    onMatchClick: (Int) -> Unit,
    onAudienceClick: (Int) -> Unit,
    onResultsClick: (String) -> Unit,
) {
    val tournament = HardcodedData.tournaments.find { it.id == tournamentId }
    val divisions = HardcodedData.divisions
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = Theme.colors.backgroundPrimary,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = tournament?.name ?: "Bracket",
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = CombatBracketIcons.ArrowBack,
                            contentDescription = "Back",
                            tint = Theme.colors.textPrimary,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Theme.colors.surfacePrimary,
                    titleContentColor = Theme.colors.textPrimary,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // Division tabs
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Theme.colors.surfacePrimary,
                contentColor = Theme.colors.textPrimary,
                edgePadding = 16.dp,
            ) {
                divisions.forEachIndexed { index, division ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = division.name,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            )
                        },
                    )
                }
            }

            val currentDivision = divisions.getOrNull(selectedTab)

            if (currentDivision != null && currentDivision.rounds.all { it.matches.isEmpty() }) {
                // Empty division placeholder
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "No matches scheduled yet",
                        color = Theme.colors.textSecondary,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            } else if (currentDivision != null) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Results button
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = { onResultsClick(currentDivision.id) },
                            ) {
                                Icon(
                                    imageVector = CombatBracketIcons.Trophy,
                                    contentDescription = null,
                                    tint = Theme.colors.gold,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("View Results", color = Theme.colors.gold)
                            }
                        }
                    }

                    currentDivision.rounds.forEach { round ->
                        item {
                            Text(
                                text = round.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Theme.colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp),
                            )
                        }

                        items(round.matches) { match ->
                            MatchCard(
                                match = match,
                                onMatchClick = onMatchClick,
                                onAudienceClick = onAudienceClick,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchCard(
    match: Match,
    onMatchClick: (Int) -> Unit,
    onAudienceClick: (Int) -> Unit,
) {
    val borderColor = when (match.status) {
        MatchStatus.COMPLETED -> Theme.colors.statusCompleted
        MatchStatus.IN_PROGRESS -> Theme.colors.statusInProgress
        else -> Color.Transparent
    }

    val isClickable = match.status == MatchStatus.IN_PROGRESS

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isClickable) Modifier.clickable { onMatchClick(match.id) }
                else Modifier
            )
            .drawBehind {
                if (borderColor != Color.Transparent) {
                    drawRect(
                        color = borderColor,
                        topLeft = Offset.Zero,
                        size = size.copy(width = 4.dp.toPx()),
                    )
                }
            },
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (match.status == MatchStatus.BYE)
                Theme.colors.statusBye.copy(alpha = 0.3f)
            else Theme.colors.cardSurface,
        ),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Status row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Match ${match.id}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Theme.colors.textTertiary,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (match.status == MatchStatus.IN_PROGRESS) {
                        IconButton(
                            onClick = { onAudienceClick(match.id) },
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(
                                imageVector = CombatBracketIcons.Tv,
                                contentDescription = "Audience view",
                                tint = Theme.colors.textSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    MatchStatusChip(status = match.status)
                }
            }

            Spacer(Modifier.height(8.dp))

            // Fighters row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Red corner
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            Theme.colors.redCornerBg,
                            MaterialTheme.shapes.small,
                        )
                        .padding(8.dp),
                    horizontalAlignment = Alignment.Start,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (match.winner == Corner.RED) {
                            Icon(
                                imageVector = CombatBracketIcons.CheckCircle,
                                contentDescription = "Winner",
                                tint = Theme.colors.statusCompleted,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            text = match.redCorner,
                            color = Theme.colors.redCorner,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        )
                    }
                    if (match.redGym != null) {
                        Text(
                            text = match.redGym,
                            color = Theme.colors.textTertiary,
                            fontSize = 11.sp,
                        )
                    }
                    if (match.redScore != null) {
                        Text(
                            text = match.redScore,
                            color = Theme.colors.redCorner.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                // VS / Time
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "vs",
                        color = Theme.colors.textTertiary,
                        fontSize = 12.sp,
                    )
                    if (match.timeRemaining != null) {
                        Text(
                            text = match.timeRemaining,
                            color = Theme.colors.timerWarning,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Blue corner
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            Theme.colors.blueCornerBg,
                            MaterialTheme.shapes.small,
                        )
                        .padding(8.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = match.blueCorner,
                            color = Theme.colors.blueCorner,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        )
                        if (match.winner == Corner.BLUE) {
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = CombatBracketIcons.CheckCircle,
                                contentDescription = "Winner",
                                tint = Theme.colors.statusCompleted,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    if (match.blueGym != null) {
                        Text(
                            text = match.blueGym,
                            color = Theme.colors.textTertiary,
                            fontSize = 11.sp,
                            textAlign = TextAlign.End,
                        )
                    }
                    if (match.blueScore != null) {
                        Text(
                            text = match.blueScore,
                            color = Theme.colors.blueCorner.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.End,
                        )
                    }
                }
            }

            // Note
            if (match.note != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = match.note,
                    color = Theme.colors.textTertiary,
                    fontSize = 11.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun MatchStatusChip(status: MatchStatus) {
    val (label, color) = when (status) {
        MatchStatus.COMPLETED -> "COMPLETED" to Theme.colors.statusCompleted
        MatchStatus.IN_PROGRESS -> "IN PROGRESS" to Theme.colors.statusInProgress
        MatchStatus.PENDING -> "PENDING" to Theme.colors.statusPending
        MatchStatus.WAITING -> "WAITING" to Theme.colors.statusPending
        MatchStatus.BYE -> "BYE" to Theme.colors.statusBye
    }
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}
