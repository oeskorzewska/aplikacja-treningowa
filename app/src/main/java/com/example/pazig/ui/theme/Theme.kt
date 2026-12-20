package com.example.pazig.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Jedna, wspólna kolorystyka dla wszystkich ekranów (bez kolorów dynamicznych z systemu,
// żeby aplikacja wyglądała tak samo na każdym telefonie).
private val PazigColorScheme = lightColorScheme(
    primary = PinkPrimary,
    onPrimary = PinkOnPrimary,
    primaryContainer = PinkPrimaryContainer,
    onPrimaryContainer = PinkOnPrimaryContainer,
    secondary = RoseSecondary,
    onSecondary = PinkOnPrimary,
    secondaryContainer = RoseSecondaryContainer,
    onSecondaryContainer = RoseOnSecondaryContainer,
    background = ScreenBackground,
    onBackground = TextDark,
    surface = ScreenBackground,
    onSurface = TextDark,
    surfaceVariant = CardColor,
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = ScreenBackground,
    surfaceContainerLow = CardColorLow,
    surfaceContainer = CardColor,
    surfaceContainerHigh = CardColor,
    surfaceContainerHighest = CardColor, // domyślny kolor kart (Card)
    outline = OutlineRose,
    outlineVariant = OutlineRoseVariant
)

private val PazigShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun PazigTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PazigColorScheme,
        typography = Typography,
        shapes = PazigShapes,
        content = content
    )
}
