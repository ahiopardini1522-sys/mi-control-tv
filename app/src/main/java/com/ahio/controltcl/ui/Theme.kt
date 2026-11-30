package com.ahio.controltcl.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFF0E1014)
val Panel = Color(0xFF171A20)
val KeyBg = Color(0xFF22262E)
val KeyBg2 = Color(0xFF2E3440)
val Accent = Color(0xFF4F8CFF)
val PowerRed = Color(0xFFE5484D)
val Ok = Color(0xFF3DD68C)
val Warn = Color(0xFFF5A524)
val TextMain = Color(0xFFECEFF4)
val TextDim = Color(0xFF8A93A3)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            onPrimary = Color.White,
            background = Bg,
            onBackground = TextMain,
            surface = Panel,
            onSurface = TextMain,
            surfaceVariant = KeyBg,
            onSurfaceVariant = TextDim,
            error = PowerRed
        ),
        content = content
    )
}
