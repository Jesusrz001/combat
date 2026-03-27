package com.jesusrodriguez.combatorganizer.core.ui.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalCombatBracketColorScheme = staticCompositionLocalOf { combatBracketDarkColors }

@Composable
fun CombatBracketTheme(content: @Composable () -> Unit) {
    val colors = combatBracketDarkColors
    CompositionLocalProvider(LocalCombatBracketColorScheme provides colors) {
        MaterialTheme(
            colorScheme = colors.materialColorScheme(),
            typography = combatBracketTypography().materialTypography(),
            shapes = CombatBracketShapes,
            content = content,
        )
    }
}

object Theme {
    val colors: CombatBracketColorScheme
        @Composable get() = LocalCombatBracketColorScheme.current
}
