package com.jesusrodriguez.combatorganizer.ui.tournament

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jesusrodriguez.combatorganizer.core.ui.design.Theme
import com.jesusrodriguez.combatorganizer.core.ui.icons.CombatBracketIcons
import com.jesusrodriguez.combatorganizer.data.HardcodedData
import com.jesusrodriguez.combatorganizer.model.Tournament
import com.jesusrodriguez.combatorganizer.model.TournamentStatus

@Composable
fun TournamentSelectorScreen(
    onTournamentClick: (String) -> Unit,
) {
    TournamentSelectorContent(
        tournaments = HardcodedData.tournaments,
        onTournamentClick = onTournamentClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TournamentSelectorContent(
    tournaments: List<Tournament>,
    onTournamentClick: (String) -> Unit,
) {
    Scaffold(
        containerColor = Theme.colors.backgroundPrimary,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = CombatBracketIcons.Sports,
                            contentDescription = null,
                            tint = Theme.colors.textPrimary,
                        )
                        Text(
                            text = "CombatBracket",
                            fontWeight = FontWeight.Bold,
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = "Select Tournament",
                    style = MaterialTheme.typography.titleLarge,
                    color = Theme.colors.textPrimary,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            items(tournaments) { tournament ->
                TournamentCard(
                    tournament = tournament,
                    onClick = { onTournamentClick(tournament.id) },
                )
            }
        }
    }
}

@Composable
private fun TournamentCard(
    tournament: Tournament,
    onClick: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Theme.colors.cardSurface,
        ),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = tournament.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Theme.colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                StatusChip(status = tournament.status)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                InfoRow(
                    icon = CombatBracketIcons.Calendar,
                    text = tournament.date,
                )
                InfoRow(
                    icon = CombatBracketIcons.Location,
                    text = tournament.venue,
                )
            }

            HorizontalDivider(color = Theme.colors.textTertiary.copy(alpha = 0.2f))

            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                InfoRow(
                    icon = CombatBracketIcons.People,
                    text = "${tournament.athletes} Athletes",
                )
                InfoRow(
                    icon = CombatBracketIcons.Grid,
                    text = "${tournament.divisions} Divisions",
                )
            }
        }
    }
}

@Composable
private fun StatusChip(status: TournamentStatus) {
    val (label, color) = when (status) {
        TournamentStatus.IN_PROGRESS -> "IN PROGRESS" to Theme.colors.statusInProgress
        TournamentStatus.UPCOMING -> "UPCOMING" to Theme.colors.statusPending
    }
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Theme.colors.textSecondary,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = Theme.colors.textSecondary,
        )
    }
}
