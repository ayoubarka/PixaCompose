package com.pixamob.pixacompose.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/** WCAG 2 contrast for normal text: the least a label on a coloured fill should have. */
public const val PixaMinTextContrast: Float = 4.5f

/** The WCAG contrast ratio between two opaque colours, from 1 (same) to 21 (black on white). */
public fun pixaContrastRatio(a: Color, b: Color): Float {
    val first = a.luminance()
    val second = b.luminance()
    return (maxOf(first, second) + 0.05f) / (minOf(first, second) + 0.05f)
}

/**
 * The colour for text and icons drawn on this fill: the light one of the theme's background and
 * foreground when it reaches [PixaMinTextContrast], otherwise the dark one. Use it for content on
 * an app's own accent fills, such as a tinted chip, a coloured header or a gradient card.
 *
 * ```
 * PixaCard(color = petColor, contentColor = petColor.pixaContentOn()) { ... }
 * ```
 */
@Composable
public fun Color.pixaContentOn(): Color {
    val colors = PixaTheme.colors
    val (light, dark) = if (colors.background.luminance() > colors.foreground.luminance()) {
        colors.background to colors.foreground
    } else {
        colors.foreground to colors.background
    }
    return if (pixaContrastRatio(light, this) >= PixaMinTextContrast) light else dark
}
