package io.github.nurlankkz2502.explorer.core.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Accent = Color(0xFF7F52FF) // Kotlin purple

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) {
        darkColorScheme(primary = Accent, secondary = Color(0xFFE24462))
    } else {
        lightColorScheme(primary = Accent, secondary = Color(0xFFE24462))
    }
    MaterialTheme(colorScheme = colors, content = content)
}
