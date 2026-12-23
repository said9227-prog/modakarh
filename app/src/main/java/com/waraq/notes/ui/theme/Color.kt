package com.waraq.notes.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Editorial Stationery Palette — Light Mode ("وضع الورق الدافئ")
 * Inspired by fine alabaster paper, warm terracotta ink, and sage accents.
 */
val PaperCanvasLight = Color(0xFFF7F4EE)
val PaperSurfaceLight = Color(0xFFFFFFFF)
val PaperSurfaceVariantLight = Color(0xFFEDE8DE)
val InkPrimaryLight = Color(0xFF1C1917)
val InkSecondaryLight = Color(0xFF6B655D)
val InkMutedLight = Color(0xFF9A9287)
val HairlineLight = Color(0xFFE5DFD4)
val TerracottaLight = Color(0xFFB85D3B)
val TerracottaContainerLight = Color(0xFFF6E2D9)
val SageLight = Color(0xFF3E6B56)
val SageContainerLight = Color(0xFFDCECE3)
val CrimsonLight = Color(0xFFB33A3A)

/**
 * Editorial Ink Palette — Dark Mode ("وضع الحبر الليلي")
 * Warm obsidian charcoal with parchment text and muted earthy accents.
 */
val InkCanvasDark = Color(0xFF131210)
val InkSurfaceDark = Color(0xFF1D1B18)
val InkSurfaceVariantDark = Color(0xFF282520)
val ParchmentPrimaryDark = Color(0xFFF2EDE4)
val ParchmentSecondaryDark = Color(0xFFA89F93)
val ParchmentMutedDark = Color(0xFF777065)
val HairlineDark = Color(0xFF2E2A24)
val TerracottaDark = Color(0xFFDF8762)
val TerracottaContainerDark = Color(0xFF3E261C)
val SageDark = Color(0xFF79AD94)
val SageContainerDark = Color(0xFF1F3329)
val CrimsonDark = Color(0xFFE07A7A)

/**
 * Adaptive stationery card tint tokens for individual notes.
 */
data class NoteTintPalette(
    val lightBackground: Color,
    val lightBorder: Color,
    val darkBackground: Color,
    val darkBorder: Color,
    val swatch: Color
)

object NoteTints {
    val Classic = NoteTintPalette(
        lightBackground = Color(0xFFFFFFFF),
        lightBorder = Color(0xFFE5DFD4),
        darkBackground = Color(0xFF1D1B18),
        darkBorder = Color(0xFF2E2A24),
        swatch = Color(0xFFFFFFFF)
    )
    val WarmSand = NoteTintPalette(
        lightBackground = Color(0xFFFAF1E1),
        lightBorder = Color(0xFFEAD9BA),
        darkBackground = Color(0xFF28231B),
        darkBorder = Color(0xFF423828),
        swatch = Color(0xFFF1DEC0)
    )
    val SoftSage = NoteTintPalette(
        lightBackground = Color(0xFFEBF2EC),
        lightBorder = Color(0xFFCDE0D1),
        darkBackground = Color(0xFF1A251F),
        darkBorder = Color(0xFF2C3F35),
        swatch = Color(0xFFC5DAC9)
    )
    val MistBlue = NoteTintPalette(
        lightBackground = Color(0xFFEAF0F4),
        lightBorder = Color(0xFFCAD8E2),
        darkBackground = Color(0xFF1A2229),
        darkBorder = Color(0xFF2A3844),
        swatch = Color(0xFFC3D5E3)
    )
    val BlushClay = NoteTintPalette(
        lightBackground = Color(0xFFF8ECE8),
        lightBorder = Color(0xFFE6CCC3),
        darkBackground = Color(0xFF291F1C),
        darkBorder = Color(0xFF44322C),
        swatch = Color(0xFFE8C8BE)
    )
    val OliveMist = NoteTintPalette(
        lightBackground = Color(0xFFF0F1E6),
        lightBorder = Color(0xFFD6DAC0),
        darkBackground = Color(0xFF22241A),
        darkBorder = Color(0xFF383C2B),
        swatch = Color(0xFFD2D7B9)
    )
}
