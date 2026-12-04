package com.youabsorb.mobile.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Brand = Color(0xFF6757E9)
val BrandLight = Color(0xFFEEEAFE)
val TextDark = Color(0xFF161D35)
val Muted = Color(0xFF81899B)
val Background = Color(0xFFF8F9FD)
val Border = Color(0xFFEDEEF5)
val New = Color(0xFFE76C70)
val Learning = Color(0xFFD69434)
val Mastered = Color(0xFF2BAB7C)

private val scheme = lightColorScheme(
    primary = Brand,
    background = Background,
    surface = Color.White,
    onPrimary = Color.White,
    onBackground = TextDark,
    onSurface = TextDark,
    outline = Border,
    secondary = Color(0xFF8F83F1)
)

@Composable
fun YouAbsorbTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = Typography(), content = content)
}
