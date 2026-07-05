package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = FoodPrimary,
    secondary = FoodSecondary,
    tertiary = FoodTertiary,
    background = DarkBg,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Color.White,
    onBackground = EggshellCream,
    onSurface = EggshellCream,
    onSurfaceVariant = EggshellCream
)

private val LightColorScheme = lightColorScheme(
    primary = BentoOrange,
    secondary = FoodSecondary,
    tertiary = FoodTertiary,
    background = BentoBg,
    surface = BentoWhite,
    surfaceVariant = BentoWhite,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Color.White,
    onBackground = BentoText,
    onSurface = BentoText,
    onSurfaceVariant = BentoGrayText
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Use the light Bento Grid theme by default
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
