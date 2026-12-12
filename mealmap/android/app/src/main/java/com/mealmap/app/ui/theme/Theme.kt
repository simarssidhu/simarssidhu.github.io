package com.mealmap.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MealMapColorScheme = lightColorScheme(
    primary = SagePrimary,
    onPrimary = Color.White,
    primaryContainer = SagePrimaryContainer,
    onPrimaryContainer = SagePrimary,
    secondary = AmberDealHighlight,
    onSecondary = Color.White,
    secondaryContainer = AmberDealContainer,
    onSecondaryContainer = AmberDealHighlight,
    background = StoneBackground,
    onBackground = TextPrimary,
    surface = PureWhiteSurface,
    onSurface = TextPrimary,
    surfaceVariant = StoneBackground,
    onSurfaceVariant = TextSecondary,
    outline = StoneBorder,
    outlineVariant = StoneBorder,
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun MealMapTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MealMapColorScheme,
        content = content
    )
}
