package com.jesusrodriguez.combatorganizer.ui.referee.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.jesusrodriguez.combatorganizer.model.Corner

@Composable
fun DQDialog(
    redAthlete: String,
    blueAthlete: String,
    onConfirm: (Corner) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedAthlete by remember { mutableStateOf<Corner?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Theme.colors.cardSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.border(
            2.dp,
            Theme.colors.timerDanger.copy(alpha = 0.3f),
            RoundedCornerShape(16.dp),
        ),
        title = null,
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Spacer(Modifier.height(8.dp))

                // Warning icon
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(
                            Theme.colors.timerDanger.copy(alpha = 0.1f),
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = CombatBracketIcons.Warning,
                        contentDescription = null,
                        tint = Theme.colors.timerDanger,
                        modifier = Modifier.size(32.dp),
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Disqualify Athlete?",
                    color = Theme.colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "This will end the match and award the win to the opposing corner.",
                    color = Theme.colors.textSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(24.dp))

                // Athlete selection
                AthleteSelectionRow(
                    label = "$redAthlete (Red)",
                    dotColor = Theme.colors.redCorner,
                    isSelected = selectedAthlete == Corner.RED,
                    onClick = { selectedAthlete = Corner.RED },
                )
                Spacer(Modifier.height(8.dp))
                AthleteSelectionRow(
                    label = "$blueAthlete (Blue)",
                    dotColor = Theme.colors.blueCorner,
                    isSelected = selectedAthlete == Corner.BLUE,
                    onClick = { selectedAthlete = Corner.BLUE },
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { selectedAthlete?.let { onConfirm(it) } },
                enabled = selectedAthlete != null,
                modifier = Modifier.height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Theme.colors.timerDanger,
                    contentColor = Color.White,
                ),
            ) {
                Text("CONFIRM DQ", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.height(56.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("CANCEL", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        },
    )
}

@Composable
private fun AthleteSelectionRow(
    label: String,
    dotColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val borderColor = if (isSelected) dotColor else Color.White.copy(alpha = 0.3f)
    val bgColor = if (isSelected) dotColor.copy(alpha = 0.1f) else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, borderColor, RoundedCornerShape(12.dp))
            .background(bgColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(dotColor, CircleShape),
        )
        Text(
            text = label,
            color = Theme.colors.textPrimary,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}
