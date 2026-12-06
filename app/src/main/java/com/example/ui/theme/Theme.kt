package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val EchoDarkColorScheme = darkColorScheme(
    primary = EchoIndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = EchoIndigoDeep,
    onPrimaryContainer = EchoIndigoLight,
    secondary = EchoCyanAccent,
    onSecondary = EchoObsidian,
    secondaryContainer = EchoCyanContainer,
    onSecondaryContainer = Color(0xFFCFFAFE),
    tertiary = EchoAmberAlert,
    onTertiary = EchoObsidian,
    tertiaryContainer = EchoAmberContainer,
    onTertiaryContainer = EchoAmberText,
    error = EchoRedConflict,
    onError = Color.White,
    errorContainer = EchoRedContainer,
    onErrorContainer = EchoRedText,
    background = EchoObsidian,
    onBackground = EchoSlate100,
    surface = EchoSlate950,
    onSurface = EchoSlate100,
    surfaceVariant = EchoSlate900,
    onSurfaceVariant = EchoSlate400,
    surfaceContainerLowest = EchoObsidian,
    surfaceContainerLow = EchoSlate950,
    surfaceContainer = EchoSlate900,
    surfaceContainerHigh = EchoSlate800,
    surfaceContainerHighest = EchoSlate700,
    outline = EchoSlate700,
    outlineVariant = Color(0xFF26334A)
)

val EchoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ProjectEchoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EchoDarkColorScheme,
        typography = EchoTypography,
        shapes = EchoShapes,
        content = content
    )
}
