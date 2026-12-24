package com.pixamob.pixacompose.primitives

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt

/**
 * Lets the content melt into whatever is behind it: each edge goes from clear to solid over its
 * length in [fade], so a picture has no hard side on a coloured panel. An edge of zero stays as
 * it is. Start and end swap in a right-to-left layout.
 *
 * ```
 * PixaImage(photo, null, Modifier.size(200.dp).pixaFadeEdges(PaddingValues(start = 90.dp, top = 24.dp)))
 * ```
 */
public fun Modifier.pixaFadeEdges(fade: PaddingValues): Modifier = this
    // Its own layer, so only this content is rubbed out and not what lies under it.
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val left = fade.calculateLeftPadding(layoutDirection).toPx()
        val right = fade.calculateRightPadding(layoutDirection).toPx()
        val top = fade.calculateTopPadding().toPx()
        val bottom = fade.calculateBottomPadding().toPx()
        fun rub(from: Offset, to: Offset) = drawRect(Brush.linearGradient(*Ease, start = from, end = to), blendMode = BlendMode.DstIn)
        if (left > 0f) rub(Offset.Zero, Offset(left, 0f))
        if (right > 0f) rub(Offset(size.width, 0f), Offset(size.width - right, 0f))
        if (top > 0f) rub(Offset.Zero, Offset(0f, top))
        if (bottom > 0f) rub(Offset(0f, size.height), Offset(0f, size.height - bottom))
    }

/**
 * Shows the content as a quarter of a circle around one [corner] of its box, for a picture that
 * sits in the corner of a panel. The arc's radius is the shorter side; the content is solid from
 * the corner out and melts away over the last [fade] before the arc. The two sides that meet in
 * the corner stay as they are. [corner] follows the layout direction.
 *
 * ```
 * PixaImage(photo, null, Modifier.align(Alignment.BottomEnd).size(180.dp).pixaFadeArc(fade = 40.dp))
 * ```
 */
public fun Modifier.pixaFadeArc(fade: Dp, corner: Alignment = Alignment.BottomEnd): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val radius = size.minDimension
        if (radius <= 0f) return@drawWithContent
        val soft = (fade.toPx() / radius).coerceIn(0.01f, 1f)
        val stops = Ease.map { (at, color) -> 1f - at * soft to color }.reversed().toTypedArray()
        val center = corner.align(IntSize.Zero, IntSize(size.width.roundToInt(), size.height.roundToInt()), layoutDirection)
        drawRect(Brush.radialGradient(*stops, center = Offset(center.x.toFloat(), center.y.toFloat()), radius = radius), blendMode = BlendMode.DstIn)
    }

/** Slow at both ends: a straight ramp shows a line where it starts and stops. */
private val Ease = arrayOf(
    0f to Color.Transparent,
    0.25f to Color.Black.copy(alpha = 0.16f),
    0.5f to Color.Black.copy(alpha = 0.5f),
    0.75f to Color.Black.copy(alpha = 0.84f),
    1f to Color.Black,
)
