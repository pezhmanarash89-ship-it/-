package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.EnglishStrings
import com.example.localization.LocalStrings
import com.example.localization.PersianStrings

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = ForestGreenSoft,
    onPrimaryContainer = ForestGreenDeep,
    secondary = WarmGold,
    onSecondary = CharcoalText,
    secondaryContainer = WarmGoldSoft,
    onSecondaryContainer = CharcoalText,
    tertiary = TileAccent,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = CharcoalText,
    surface = LightSurface,
    onSurface = CharcoalText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = MutedCharcoalText,
    outline = LightOutline,
    error = ErrorRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = ForestGreenDarkPrimary,
    onPrimary = ForestGreenDeep,
    primaryContainer = ForestGreenDarkContainer,
    onPrimaryContainer = ForestGreenSoft,
    secondary = WarmGoldBright,
    onSecondary = CharcoalText,
    secondaryContainer = WarmGoldDarkContainer,
    onSecondaryContainer = WarmGoldSoft,
    tertiary = TileAccent,
    onTertiary = Color.White,
    background = DarkBackground,
    onBackground = LightText,
    surface = DarkSurface,
    onSurface = LightText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = MutedLightText,
    outline = DarkOutline,
    error = ErrorRedDark,
    onError = CharcoalText
)

val SakhtYarShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SakhtYarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    language: AppLanguage = AppLanguage.PERSIAN,
    content: @Composable () -> Unit
) {
    val isPersian = language == AppLanguage.PERSIAN
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val layoutDirection = if (isPersian) LayoutDirection.Rtl else LayoutDirection.Ltr
    val strings = if (isPersian) PersianStrings else EnglishStrings

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = sakhtYarTypography(isPersian = isPersian),
            shapes = SakhtYarShapes,
            content = content
        )
    }
}
