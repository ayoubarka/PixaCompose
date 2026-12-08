package com.pixamob.pixacompose.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.pixamob.pixacompose.primitives.PixaBorder
import com.pixamob.pixacompose.theme.PixaTheme

/** How strongly an accent color shows through as a fill behind content drawn in that color. */
private const val TintFillAlpha = 0.16f

/**
 * Soft fill for icon tiles and selected tiles of an accent [color]. It is opaque, blended over
 * the card color, so a style's hard shadow does not show through it.
 */
@Composable
internal fun tintFill(color: Color): Color =
    color.copy(alpha = color.alpha * TintFillAlpha).compositeOver(PixaTheme.colors.card)

/** How much an accent is darkened when drawn on a light theme. */
private const val LightThemeDarken = 0.3f

/** How much an accent is lifted toward the foreground when drawn on a dark theme. */
private const val DarkThemeLift = 0.35f

/**
 * An accent [color] as icon or text on its own [tintFill]. On a light theme it is darkened so
 * mid-tone accents (yellow, orange, light green) keep at least 3:1 contrast with the fill; on a
 * dark theme it is lifted toward the light foreground, so dark accents (navy, plum, forest)
 * still read on the dark fill.
 */
@Composable
internal fun tintContent(color: Color): Color =
    if (PixaTheme.isDark) lerp(color, PixaTheme.colors.foreground.copy(alpha = color.alpha), DarkThemeLift)
    else lerp(color, Color.Black.copy(alpha = color.alpha), LightThemeDarken)

/** Outline of a selected tile: at least 2dp so selection reads even in thin-lined styles. */
@Composable
internal fun selectedBorder(color: Color): PixaBorder =
    PixaBorder(max(PixaTheme.decoration.borderWidth, 2.dp), color)
