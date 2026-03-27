package com.jesusrodriguez.combatorganizer.core.ui.design

import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class CombatBracketColorScheme(
    // Corner colors
    val redCorner: Color,
    val redCornerBg: Color,
    val blueCorner: Color,
    val blueCornerBg: Color,

    // Timer
    val timerWarning: Color,
    val timerDanger: Color,

    // Match status
    val statusPending: Color,
    val statusInProgress: Color,
    val statusCompleted: Color,
    val statusBye: Color,

    // Medals
    val gold: Color,
    val silver: Color,
    val bronze: Color,

    // Text
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,

    // Surfaces
    val backgroundPrimary: Color,
    val surfacePrimary: Color,
    val cardSurface: Color,

    // Accents
    val primary: Color,
    val onPrimary: Color,

    // Action colors
    val startGreen: Color,
    val pauseOrange: Color,
    val penaltyYellow: Color,
)

internal val combatBracketDarkColors = CombatBracketColorScheme(
    redCorner = Color(0xFFC62828),
    redCornerBg = Color(0xFFC62828).copy(alpha = 0.1f),
    blueCorner = Color(0xFF1565C0),
    blueCornerBg = Color(0xFF1565C0).copy(alpha = 0.1f),

    timerWarning = Color(0xFFFFC107),
    timerDanger = Color(0xFFF44336),

    statusPending = Color(0xFF757575),
    statusInProgress = Color(0xFF1E88E5),
    statusCompleted = Color(0xFF43A047),
    statusBye = Color(0xFF424242),

    gold = Color(0xFFFFD700),
    silver = Color(0xFFC0C0C0),
    bronze = Color(0xFFCD7F32),

    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xB3FFFFFF),
    textTertiary = Color(0x80FFFFFF),

    backgroundPrimary = Color(0xFF121212),
    surfacePrimary = Color(0xFF1E1E1E),
    cardSurface = Color(0xFF2A2A2A),

    primary = Color(0xFF1A237E),
    onPrimary = Color(0xFFFFFFFF),

    startGreen = Color(0xFF4CAF50),
    pauseOrange = Color(0xFFFF9800),
    penaltyYellow = Color(0xFFFFC107),
)

internal fun CombatBracketColorScheme.materialColorScheme() = darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    secondary = blueCorner,
    onSecondary = textPrimary,
    tertiary = statusCompleted,
    background = backgroundPrimary,
    onBackground = textPrimary,
    surface = surfacePrimary,
    onSurface = textPrimary,
    surfaceVariant = cardSurface,
    onSurfaceVariant = textSecondary,
    error = redCorner,
    onError = textPrimary,
)
