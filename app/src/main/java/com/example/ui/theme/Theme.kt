package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val AsalabadColorScheme = darkColorScheme(
    primary = BerryPink,
    onPrimary = Color.White,
    primaryContainer = DeepPlum,
    onPrimaryContainer = CottonPink,
    secondary = SkyBlue,
    onSecondary = NebulaDeep,
    secondaryContainer = CeruleanBubble,
    onSecondaryContainer = Color.White,
    tertiary = RoyalGold,
    onTertiary = NebulaDeep,
    background = NebulaDeep,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceDarkCard,
    onSurfaceVariant = TextSecondaryDark,
    outline = LavenderMist,
    error = AwayRed,
    onError = Color.White
)

private val AsalabadShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun AsalabadTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = AsalabadColorScheme,
            typography = AppTypography,
            shapes = AsalabadShapes,
            content = content
        )
    }
}
