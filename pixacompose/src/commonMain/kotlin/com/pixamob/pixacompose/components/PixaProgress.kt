package com.pixamob.pixacompose.components

import androidx.compose.ui.graphics.isSpecified
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.ProvideContentStyle
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.theme.PixaTheme

/**
 * A horizontal bar showing how far along something is. [value] is clamped to 0..1 for drawing.
 *
 * @param color the bar; the primary colour by default.
 * @param overColor when set, a [value] past 1 (over a goal) fills the whole bar in this colour
 * and turns the caption the same colour. Unspecified keeps the bar full in [color].
 * @param segments when above 0, draws that many separate steps, filled up to [value], such as
 * the days of a course; 0 draws one continuous bar.
 * @param caption a line under the bar that says the progress in words ("12 g left", "320 over",
 * "Day 3 of 7"), so the colour is never the only cue.
 */
@Composable
public fun PixaProgress(
    value: Float,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
    color: Color = Color.Unspecified,
    overColor: Color = Color.Unspecified,
    segments: Int = 0,
    caption: (@Composable () -> Unit)? = null,
) {
    val over = overColor.isSpecified && value > 1f
    val fill = if (over) overColor else color.takeOrElse { PixaTheme.colors.primary }
    if (caption == null) {
        ProgressBar(value, modifier, height, fill, segments)
        return
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(PixaTheme.spacing.xs)) {
        ProgressBar(value, Modifier, height, fill, segments)
        ProvideContentStyle(if (over) overColor else PixaTheme.colors.mutedForeground, PixaTheme.typography.caption) { caption() }
    }
}

@Composable
private fun ProgressBar(value: Float, modifier: Modifier, height: Dp, fill: Color, segments: Int) {
    val target = value.coerceIn(0f, 1f)
    val fraction by animateFloatAsState(target, PixaTheme.motion.state.spec())
    if (segments > 0) {
        val done = (target * segments).toInt()
        Row(
            modifier.fillMaxWidth().height(height).progressSemantics(target),
            horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.xs),
        ) {
            repeat(segments) { index ->
                PixaSurface(
                    Modifier.weight(1f).fillMaxHeight(),
                    color = if (index < done) fill else PixaTheme.colors.muted,
                    shape = PixaTheme.shapes.full,
                    border = filledBorder(),
                ) {}
            }
        }
        return
    }
    PixaSurface(
        modifier = modifier.fillMaxWidth().height(height).progressSemantics(target),
        color = PixaTheme.colors.muted,
        shape = PixaTheme.shapes.full,
        border = filledBorder(),
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                // A bouncy style may overshoot; the bar itself must stay inside the track.
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .background(fill, PixaTheme.shapes.full),
        )
    }
}

/**
 * A ring showing how far along something is. [value] is clamped to 0..1. [content] sits in the
 * middle, for a percentage or an icon. [color] tints the ring and [trackColor] the full circle
 * behind it; the primary and muted colours by default. For several rings inside each other,
 * use [PixaRings].
 */
@Composable
public fun PixaCircularProgress(
    value: Float,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    strokeWidth: Dp = 6.dp,
    color: Color = Color.Unspecified,
    trackColor: Color = Color.Unspecified,
    /** The text and icon in the middle; set it when the ring sits on a colour of its own. */
    contentColor: Color = PixaTheme.colors.foreground,
    /** Rounds the ends of the arc; false gives square ends. */
    roundCaps: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val target = value.coerceIn(0f, 1f)
    val fraction by animateFloatAsState(target, PixaTheme.motion.state.spec())
    val track = trackColor.takeOrElse { PixaTheme.colors.muted }
    val indicator = color.takeOrElse { PixaTheme.colors.primary }
    Box(
        modifier = modifier
            .size(size)
            .progressSemantics(target)
            .drawBehind { drawRing(indicator, track, fraction, strokeWidth.toPx(), inset = 0f, roundCaps) },
        contentAlignment = Alignment.Center,
    ) {
        ProvideContentStyle(contentColor, PixaTheme.typography.caption) { content() }
    }
}
