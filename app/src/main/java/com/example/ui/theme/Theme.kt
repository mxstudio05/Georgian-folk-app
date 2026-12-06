package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FolkloreDarkColorScheme = darkColorScheme(
    primary = GeorgianGold,
    onPrimary = GraphiteAbyss,
    primaryContainer = GeorgianGoldContainerDark,
    onPrimaryContainer = GeorgianGoldOnContainerDark,
    secondary = SaperaviWine,
    onSecondary = WarmIvory,
    secondaryContainer = SaperaviWineContainerDark,
    onSecondaryContainer = SaperaviWineOnContainerDark,
    tertiary = AgedBronze,
    onTertiary = GraphiteAbyss,
    tertiaryContainer = AgedBronzeContainerDark,
    onTertiaryContainer = WarmIvory,
    background = GraphiteBackground,
    onBackground = WarmIvory,
    surface = GraphiteSurface,
    onSurface = WarmIvory,
    surfaceVariant = GraphiteCardHigh,
    onSurfaceVariant = WarmSilver,
    surfaceContainerLowest = GraphiteAbyss,
    surfaceContainerLow = GraphiteSurfaceLow,
    surfaceContainer = GraphiteCard,
    surfaceContainerHigh = GraphiteCardHigh,
    surfaceContainerHighest = GraphiteCardHighest,
    outline = GraphiteOutline,
    outlineVariant = GraphiteOutlineVariant,
    error = StatusRejected,
    onError = WarmIvory,
    errorContainer = StatusRejectedContainer,
    onErrorContainer = SaperaviWineOnContainerDark
)

private val FolkloreLightColorScheme = lightColorScheme(
    primary = SaperaviWineDeep,
    onPrimary = AlabasterSurface,
    primaryContainer = SaperaviWineOnContainerDark,
    onPrimaryContainer = SaperaviWineDeep,
    secondary = GeorgianGoldDeep,
    onSecondary = AlabasterSurface,
    secondaryContainer = GeorgianGoldOnContainerDark,
    onSecondaryContainer = GeorgianGoldContainerDark,
    tertiary = AgedBronze,
    onTertiary = InkGraphite,
    background = AlabasterBackground,
    onBackground = InkGraphite,
    surface = AlabasterSurface,
    onSurface = InkGraphite,
    surfaceVariant = AlabasterCardHigh,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = AlabasterSurface,
    surfaceContainerLow = AlabasterBackground,
    surfaceContainer = AlabasterCard,
    surfaceContainerHigh = AlabasterCardHigh,
    surfaceContainerHighest = LightOutlineVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = StatusRejected,
    onError = AlabasterSurface
)

val FolkloreShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FolkloreGeorgiaTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) FolkloreDarkColorScheme else FolkloreLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FolkloreTypography,
        shapes = FolkloreShapes,
        content = content
    )
}
