package com.xenon.vpn.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object XenonTheme {
    val Bg = Color(0xFF05070F)
    val Card = Color(0x8C18223A) // rgba(24,34,58,.55)
    val CardStrong = Color(0xCC18223A)
    val Border = Color(0x296EB4FF)
    val Cyan = Color(0xFF22D3EE)
    val Blue = Color(0xFF3B82F6)
    val Green = Color(0xFF3CE6A0)
    val Gold = Color(0xFFFBBF24)
    val Text = Color(0xFFEEF3FB)
    val Dim = Color(0xFF7C8BAB)
}

@Composable
fun XenonTheme(content: @Composable () -> Unit) {
    val scheme = darkColorScheme(
        primary = XenonTheme.Cyan,
        background = XenonTheme.Bg,
        surface = XenonTheme.Card,
        onBackground = XenonTheme.Text,
        onSurface = XenonTheme.Text
    )
    MaterialTheme(colorScheme = scheme, content = content)
}
