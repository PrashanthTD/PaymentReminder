package com.paymentreminder.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerLight,
    secondary = SecondaryLight,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = OnSecondaryContainerLight,
    tertiary = TertiaryLight,
    onTertiary = OnTertiaryLight,
    tertiaryContainer = TertiaryContainerLight,
    onTertiaryContainer = OnTertiaryContainerLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighestLight,
    inverseSurface = InverseSurfaceLight,
    inverseOnSurface = InverseOnSurfaceLight,
    inversePrimary = InversePrimaryLight
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    tertiary = TertiaryDark,
    onTertiary = OnTertiaryDark,
    tertiaryContainer = TertiaryContainerDark,
    onTertiaryContainer = OnTertiaryContainerDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark,
    inverseSurface = InverseSurfaceDark,
    inverseOnSurface = InverseOnSurfaceDark,
    inversePrimary = InversePrimaryDark
)

@Immutable
data class AppColors(
    val statusUpcoming: Color,
    val statusDueSoon: Color,
    val statusOverdue: Color,
    val statusPaid: Color,
    // Glass look: backdrop gradient, colour glows and frosted surfaces
    val backdropTop: Color,
    val backdropBottom: Color,
    val glowA: Color,
    val glowB: Color,
    val glowC: Color,
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val glassBorderLight: Color,
    val glassBorderDark: Color,
    val glassBar: Color
)

private val LightAppColors = AppColors(
    statusUpcoming = StatusUpcomingLight,
    statusDueSoon = StatusDueSoonLight,
    statusOverdue = StatusOverdueLight,
    statusPaid = StatusPaidLight,
    backdropTop = Color(0xFFF3F5F9),
    backdropBottom = Color(0xFFEDF0F5),
    glowA = Color(0x262F6BEA),
    glowB = Color(0x14000000),
    glowC = Color(0x00000000),
    glassFillTop = Color.White.copy(alpha = 0.72f),
    glassFillBottom = Color.White.copy(alpha = 0.46f),
    glassBorderLight = Color.White.copy(alpha = 0.95f),
    glassBorderDark = Color.White.copy(alpha = 0.30f),
    glassBar = Color.White.copy(alpha = 0.55f)
)

private val DarkAppColors = AppColors(
    statusUpcoming = StatusUpcomingDark,
    statusDueSoon = StatusDueSoonDark,
    statusOverdue = StatusOverdueDark,
    statusPaid = StatusPaidDark,
    backdropTop = Color(0xFF0F1218),
    backdropBottom = Color(0xFF0A0C10),
    glowA = Color(0x2E3B6FD6),
    glowB = Color(0x12FFFFFF),
    glowC = Color(0x00000000),
    glassFillTop = Color.White.copy(alpha = 0.13f),
    glassFillBottom = Color.White.copy(alpha = 0.05f),
    glassBorderLight = Color.White.copy(alpha = 0.30f),
    glassBorderDark = Color.White.copy(alpha = 0.06f),
    glassBar = Color(0xFF1A1E26).copy(alpha = 0.60f)
)

val LocalAppColors = staticCompositionLocalOf { LightAppColors }

@Composable
fun PaymentReminderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val appColors = if (darkTheme) DarkAppColors else LightAppColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
