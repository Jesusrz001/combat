package com.jesusrodriguez.combatorganizer.ui.results

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.jesusrodriguez.combatorganizer.data.HardcodedData
import com.jesusrodriguez.combatorganizer.model.DivisionResult
import com.jesusrodriguez.combatorganizer.model.Medal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DivisionResultsScreen(
    divisionId: String,
    onBack: () -> Unit,
) {
    val results = HardcodedData.results
    val snackbarHostState = remember { SnackbarHostState() }
    var showSnackbar by remember { mutableStateOf(false) }

    LaunchedEffect(showSnackbar) {
        if (showSnackbar) {
            snackbarHostState.showSnackbar("Coming soon")
            showSnackbar = false
        }
    }

    Scaffold(
        containerColor = Theme.colors.backgroundPrimary,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = CombatBracketIcons.Trophy,
                            contentDescription = null,
                            tint = Theme.colors.gold,
                            modifier = Modifier.size(24.dp),
                        )
                        Text(
                            text = "Male -73kg Blue — Results",
                            fontWeight = FontWeight.Bold,
                        )
                    }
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Podium
            item {
                PodiumSection(results = results.take(3))
            }

            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Full Results",
                    style = MaterialTheme.typography.titleMedium,
                    color = Theme.colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }

            // Full results list
            items(results) { result ->
                ResultRow(result = result)
            }

            // Action buttons
            item {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(
                        onClick = { showSnackbar = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Theme.colors.primary,
                        ),
                    ) {
                        Icon(
                            imageVector = CombatBracketIcons.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Share Results")
                    }
                    OutlinedButton(
                        onClick = { showSnackbar = true },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = CombatBracketIcons.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Export PDF")
                    }
                }
            }
        }
    }
}

@Composable
private fun PodiumSection(results: List<DivisionResult>) {
    if (results.size < 3) return

    val silver = results[1]
    val gold = results[0]
    val bronze = results[2]

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        // Silver (2nd) — shorter
        PodiumCard(
            result = silver,
            medalColor = Theme.colors.silver,
            height = 180,
            modifier = Modifier.weight(1f),
        )

        // Gold (1st) — tallest
        PodiumCard(
            result = gold,
            medalColor = Theme.colors.gold,
            height = 220,
            modifier = Modifier.weight(1f),
        )

        // Bronze (3rd) — shortest
        PodiumCard(
            result = bronze,
            medalColor = Theme.colors.bronze,
            height = 140,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PodiumCard(
    result: DivisionResult,
    medalColor: Color,
    height: Int,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        modifier = modifier.height(height.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Theme.colors.cardSurface,
        ),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .drawTopBorder(medalColor)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Rank badge
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(medalColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${result.place}",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                )
            }

            Spacer(Modifier.height(8.dp))

            Icon(
                imageVector = CombatBracketIcons.Trophy,
                contentDescription = null,
                tint = medalColor,
                modifier = Modifier.size(28.dp),
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = result.name,
                color = Theme.colors.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
            Text(
                text = result.club,
                color = Theme.colors.textSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ResultRow(result: DivisionResult) {
    val medalColor = when (result.medal) {
        Medal.GOLD -> Theme.colors.gold
        Medal.SILVER -> Theme.colors.silver
        Medal.BRONZE -> Theme.colors.bronze
        null -> null
    }

    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(
            containerColor = Theme.colors.cardSurface,
        ),
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Rank badge
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .then(
                        if (medalColor != null) Modifier.background(medalColor, CircleShape)
                        else Modifier.border(1.dp, Theme.colors.textTertiary, CircleShape)
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${result.place}",
                    color = if (medalColor != null) Color.Black else Theme.colors.textTertiary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = result.name,
                    color = Theme.colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                )
                Text(
                    text = result.club,
                    color = Theme.colors.textSecondary,
                    fontSize = 12.sp,
                )
            }

            if (medalColor != null) {
                Icon(
                    imageVector = CombatBracketIcons.Medal,
                    contentDescription = result.medal?.name,
                    tint = medalColor,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

private fun Modifier.drawTopBorder(color: Color): Modifier =
    this.drawBehind {
        drawRect(
            color = color,
            size = size.copy(height = 4.dp.toPx()),
        )
    }
