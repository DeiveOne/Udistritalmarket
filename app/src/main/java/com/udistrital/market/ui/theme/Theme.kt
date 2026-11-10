package com.udistrital.market.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Green = Color(0xFF00914C)
val GreenLight = Color(0xFFE3F5EA)
val AppBg = Color(0xFFF5F9F7)
val TextDark = Color(0xFF1A1A1A)
val Gray = Color(0xFF6B7280)

@Composable
fun UDistritalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Green,
            onPrimary = Color.White,
            secondary = GreenLight,
            background = AppBg,
            surface = Color.White,
            onSurface = TextDark
        ),
        content = content
    )
}
