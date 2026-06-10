package com.adm.perros2026.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Orange,
    onPrimary = White,
    primaryContainer = Orange,
    background = BackgroundLight,
    surface = White,
    onBackground = NearBlack,
    onSurface = NearBlack
)

@Composable
fun ADMPerros2026Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
