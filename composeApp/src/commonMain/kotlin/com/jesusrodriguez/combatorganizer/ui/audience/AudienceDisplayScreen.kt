package com.jesusrodriguez.combatorganizer.ui.audience

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jesusrodriguez.combatorganizer.core.ui.design.Theme
import com.jesusrodriguez.combatorganizer.core.ui.icons.CombatBracketIcons
import kotlinx.coroutines.delay

@Composable
fun AudienceDisplayScreen(
    matchId: Int,
    onBack: () -> Unit,
) {
    // Local timer state (independent, hardcoded demo)
    var timeRemaining by remember { mutableIntStateOf(135) }
    var isRunning by remember { mutableStateOf(true) }

    LaunchedEffect(isRunning) {
        while (isRunning && timeRemaining > 0) {
            delay(1000)
            timeRemaining--
        }
        if (timeRemaining <= 0) isRunning = false
    }

    AudienceDisplayContent(
        timeRemaining = timeRemaining,
        onBack = onBack,
    )
}

@Composable
private fun AudienceDisplayContent(
    timeRemaining: Int,
    onBack: () -> Unit,
) {
    val minutes = timeRemaining / 60
    val seconds = timeRemaining % 60
    val timerText = "%d:%02d".format(minutes, seconds)

    val timerColor = when {
        timeRemaining <= 10 -> Theme.colors.timerDanger
        timeRemaining <= 30 -> Theme.colors.timerWarning
        else -> Color.White
    }

    // Pulsing LIVE indicator
    val infiniteTransition = rememberInfiniteTransition()
    val liveAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse,
        ),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // Back button (subtle, top-left)
        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
        ) {
            Icon(
                imageVector = CombatBracketIcons.ArrowBack,
                contentDescription = "Back",
                tint = Color.White.copy(alpha = 0.3f),
                modifier = Modifier.size(20.dp),
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar: match info + LIVE
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.weight(1f))
                Text(
                    text = "Male -73kg Blue — Semi Final",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.weight(1f))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .alpha(liveAlpha)
                            .background(Theme.colors.statusCompleted, CircleShape),
                    )
                    Text(
                        text = "LIVE",
                        color = Theme.colors.statusCompleted,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.alpha(liveAlpha),
                    )
                }
            }

            // Main score area
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Red corner
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Diego Fernandez",
                        color = Color.White,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Checkmat",
                        color = Theme.colors.redCorner,
                        fontSize = 24.sp,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "3",
                        color = Color.White,
                        fontSize = 160.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 160.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "1 adv",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 32.sp,
                    )
                }

                // Left divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(Color(0xFF333333)),
                )

                // Center: timer
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    Text(
                        text = "vs",
                        color = Color.White.copy(alpha = 0.3f),
                        fontSize = 24.sp,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = timerText,
                        color = timerColor,
                        fontSize = 120.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                    )
                }

                // Right divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(Color(0xFF333333)),
                )

                // Blue corner
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Mike Chen",
                        color = Color.White,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "AOJ",
                        color = Theme.colors.blueCorner,
                        fontSize = 24.sp,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "0",
                        color = Color.White,
                        fontSize = 160.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 160.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "0 adv",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 32.sp,
                    )
                }
            }

            // Bottom bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Mat 2",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 16.sp,
                )
                Text(
                    text = "IN PROGRESS",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

