package com.pixel.callreminderprototype.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RemindoLightColorScheme = lightColorScheme(
    primary = RemindoColors.EspressoDark,
    onPrimary = Color.White,
    secondary = RemindoColors.ActionOrange,
    onSecondary = Color.White,
    tertiary = RemindoColors.RustAccent,
    onTertiary = Color.White,
    background = RemindoColors.PaperTan,
    onBackground = RemindoColors.InkBlack,
    surface = RemindoColors.WarmCardTan,
    onSurface = RemindoColors.InkBlack,
    surfaceVariant = RemindoColors.MutedCream,
    onSurfaceVariant = RemindoColors.BrownSubtle,
    outline = RemindoColors.EspressoBorder,
    error = RemindoColors.ErrorRed,
    onError = Color.White
)

private val RemindoDarkColorScheme = darkColorScheme(
    primary = RemindoColors.ActiveNavTan,
    onPrimary = RemindoColors.EspressoDark,
    secondary = RemindoColors.CalendarTeal,
    onSecondary = Color(0xFF10201E),
    background = RemindoColors.PureBlack,
    onBackground = Color.White,
    surface = RemindoColors.DarkSurface,
    onSurface = Color.White,
    surfaceVariant = RemindoColors.DropbuyCardBg,
    onSurfaceVariant = RemindoColors.DropbuyBorder,
    outline = RemindoColors.DarkBorder,
    error = RemindoColors.DeleteRed,
    onError = Color.White
)

@Composable
fun RemindoTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RemindoDarkColorScheme else RemindoLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = RemindoTypography,
        shapes = RemindoShapes,
        content = content
    )
}
