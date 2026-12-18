package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.i18n.LocalStrings
import com.example.i18n.stringsFor
import com.example.model.AppLanguage

private val DarkColorScheme = darkColorScheme(
    primary = SoftLavender,
    onPrimary = Color(0xFF1A0A3D),
    primaryContainer = Color(0xFF311B6E),
    onPrimaryContainer = Color(0xFFEDE9FE),
    secondary = SkyBlue,
    onSecondary = Color(0xFF0A192F),
    secondaryContainer = Color(0xFF1A2D5C),
    onSecondaryContainer = Color(0xFFDBEAFE),
    tertiary = CyanGlow,
    onTertiary = Color(0xFF042F39),
    background = DarkBg,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = DarkOutline,
    outlineVariant = DarkOutlineSubtle,
    error = ErrorRose,
    onError = Color.White,
    errorContainer = ErrorRoseBgDark,
    onErrorContainer = Color(0xFFFECDD3),
)

private val LightColorScheme = lightColorScheme(
    primary = ElectricViolet,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = DeepPurple,
    secondary = RoyalBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = Color(0xFF0891B2),
    onTertiary = Color.White,
    background = LightBg,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    outline = LightOutline,
    outlineVariant = Color(0xFFE3E7F7),
    error = ErrorRose,
    onError = Color.White,
    errorContainer = ErrorRoseBgLight,
    onErrorContainer = Color(0xFF881337),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ContentAiTheme(
    darkTheme: Boolean = true,
    language: AppLanguage = AppLanguage.FA,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val isPersian = language == AppLanguage.FA
    val layoutDirection = if (isPersian) LayoutDirection.Rtl else LayoutDirection.Ltr
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalStrings provides stringsFor(language),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildTypography(isPersian),
            shapes = AppShapes,
            content = content,
        )
    }
}
