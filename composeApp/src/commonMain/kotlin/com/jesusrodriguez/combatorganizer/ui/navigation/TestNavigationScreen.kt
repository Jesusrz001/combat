package com.jesusrodriguez.combatorganizer.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jesusrodriguez.combatorganizer.core.ui.design.Theme
import com.jesusrodriguez.combatorganizer.core.ui.icons.CombatBracketIcons

data class NavSection(
    val title: String,
    val buttons: List<NavButton>,
)

data class NavButton(
    val label: String,
    val onClick: () -> Unit,
)

@Composable
fun TestNavigationScreen(
    onTournamentSelector: () -> Unit,
    onBracketView: () -> Unit,
    onRefereePanel: () -> Unit,
    onAudienceDisplay: () -> Unit,
    onDivisionResults: () -> Unit,
) {
    val sections = listOf(
        NavSection(
            title = "Block 1 — Tournament Selector + Bracket View",
            buttons = listOf(
                NavButton("Tournament Selector", onTournamentSelector),
                NavButton("Bracket View", onBracketView),
            ),
        ),
        NavSection(
            title = "Block 2 — Referee Control Panel",
            buttons = listOf(
                NavButton("Referee Panel V2 (BJJ Scoring)", onRefereePanel),
            ),
        ),
        NavSection(
            title = "Block 3 — Audience Display + Results",
            buttons = listOf(
                NavButton("Audience Display (TV/Large Screen)", onAudienceDisplay),
                NavButton("Division Results (Podium)", onDivisionResults),
            ),
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.colors.backgroundPrimary)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(16.dp))

        // Logo + title
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = CombatBracketIcons.Sports,
                contentDescription = null,
                tint = Theme.colors.primary,
                modifier = Modifier.size(32.dp),
            )
            Text(
                text = "CombatBracket",
                color = Theme.colors.textPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Test Navigation Menu",
            color = Theme.colors.textSecondary,
            fontSize = 18.sp,
        )

        Spacer(Modifier.height(24.dp))

        sections.forEach { section ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Theme.colors.cardSurface),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = section.title,
                        color = Theme.colors.statusInProgress,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    )
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    Spacer(Modifier.height(12.dp))
                    section.buttons.forEach { button ->
                        Button(
                            onClick = button.onClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .padding(bottom = 8.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Theme.colors.primary,
                                contentColor = Color.White,
                            ),
                        ) {
                            Text(
                                text = button.label,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "This test navigation menu allows you to quickly jump to any screen in the app.",
            color = Theme.colors.textTertiary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
        )
    }
}
