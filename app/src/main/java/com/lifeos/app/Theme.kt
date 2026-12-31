
package com.lifeos.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val NavyBackground = Color(0xFF090B18)
val NavySurface = Color(0xFF12162A)
val NavyCard = Color(0xFF191F38)
val PurplePrimary = Color(0xFF9B7BFF)
val PurpleSecondary = Color(0xFF7555E8)
val TextPrimary = Color(0xFFF7F5FF)
val TextSecondary = Color(0xFFA6A9C0)
val SuccessGreen = Color(0xFF52D6A0)
val AccentBlue = Color(0xFF63B3FF)
val AccentPink = Color(0xFFFF80B5)

private val LifeOSColors = darkColorScheme(
    primary = PurplePrimary,
    secondary = PurpleSecondary,
    background = NavyBackground,
    surface = NavySurface,
    onPrimary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun LifeOSTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LifeOSColors,
        content = content
    )
}
