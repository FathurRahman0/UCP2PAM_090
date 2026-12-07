package com.example.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val TernakColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = SurfaceCream,
    primaryContainer = GreenTint,
    onPrimaryContainer = DarkGreen,
    secondary = SecondaryGreen,
    onSecondary = SurfaceCream,
    tertiary = EarthBrown,
    onTertiary = SurfaceCream,
    tertiaryContainer = BrownTint,
    onTertiaryContainer = WoodBrown,
    background = WarmCream,
    onBackground = TextDark,
    surface = SurfaceCream,
    onSurface = TextDark,
    surfaceVariant = WarmCream,
    onSurfaceVariant = TextSecondary,
    outline = BorderColor,
    outlineVariant = BorderColor,
    error = ErrorRed,
    onError = SurfaceCream,
    errorContainer = ErrorTint,
    onErrorContainer = ErrorRed
)

private val TernakShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun TernakKuTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TernakColorScheme,
        typography = Typography,
        shapes = TernakShapes,
        content = content
    )
}