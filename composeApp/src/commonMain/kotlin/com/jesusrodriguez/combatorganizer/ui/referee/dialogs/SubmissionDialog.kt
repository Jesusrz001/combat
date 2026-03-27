package com.jesusrodriguez.combatorganizer.ui.referee.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jesusrodriguez.combatorganizer.core.ui.design.Theme
import com.jesusrodriguez.combatorganizer.model.Corner

@Composable
fun SubmissionDialog(
    corner: Corner,
    athleteName: String,
    club: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val cornerColor = if (corner == Corner.RED) Theme.colors.redCorner else Theme.colors.blueCorner
    val cornerLabel = if (corner == Corner.RED) "RED" else "BLUE"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Theme.colors.cardSurface,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "Submission Victory",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Theme.colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Award submission win to ",
                    color = Theme.colors.textPrimary,
                    fontSize = 16.sp,
                )
                Text(
                    text = "$cornerLabel corner",
                    color = cornerColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
                Text(
                    text = "?",
                    color = Theme.colors.textPrimary,
                    fontSize = 16.sp,
                )

                Spacer(Modifier.height(24.dp))

                // Avatar
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(cornerColor)
                        .border(3.dp, cornerColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = athleteName.first().toString(),
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = athleteName,
                    color = cornerColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = club,
                    color = Theme.colors.textSecondary,
                    fontSize = 14.sp,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Theme.colors.startGreen,
                    contentColor = Color.White,
                ),
            ) {
                Text("CONFIRM SUBMISSION", fontWeight = FontWeight.Bold, fontSize = 14.sp)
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
