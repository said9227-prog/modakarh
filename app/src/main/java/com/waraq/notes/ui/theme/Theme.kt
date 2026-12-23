package com.waraq.notes.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat

private val WaraqLightColorScheme = lightColorScheme(
    primary = TerracottaLight,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainerLight,
    onPrimaryContainer = Color(0xFF4A1D0D),
    secondary = SageLight,
    onSecondary = Color.White,
    secondaryContainer = SageContainerLight,
    onSecondaryContainer = Color(0xFF142E22),
    background = PaperCanvasLight,
    onBackground = InkPrimaryLight,
    surface = PaperSurfaceLight,
    onSurface = InkPrimaryLight,
    surfaceVariant = PaperSurfaceVariantLight,
    onSurfaceVariant = InkSecondaryLight,
    outline = HairlineLight,
    outlineVariant = InkMutedLight,
    error = CrimsonLight,
    onError = Color.White
)

private val WaraqDarkColorScheme = darkColorScheme(
    primary = TerracottaDark,
    onPrimary = Color(0xFF281209),
    primaryContainer = TerracottaContainerDark,
    onPrimaryContainer = Color(0xFFF6CBB8),
    secondary = SageDark,
    onSecondary = Color(0xFF0E2118),
    secondaryContainer = SageContainerDark,
    onSecondaryContainer = Color(0xFFC2E0D1),
    background = InkCanvasDark,
    onBackground = ParchmentPrimaryDark,
    surface = InkSurfaceDark,
    onSurface = ParchmentPrimaryDark,
    surfaceVariant = InkSurfaceVariantDark,
    onSurfaceVariant = ParchmentSecondaryDark,
    outline = HairlineDark,
    outlineVariant = ParchmentMutedDark,
    error = CrimsonDark,
    onError = Color(0xFF2B0E0E)
)

val LocalIsDarkTheme = staticCompositionLocalOf { false }

@Composable
fun WaraqTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isRtl: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) WaraqDarkColorScheme else WaraqLightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalIsDarkTheme provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = WaraqTypography,
            shapes = WaraqShapes,
            content = content
        )
    }
}
