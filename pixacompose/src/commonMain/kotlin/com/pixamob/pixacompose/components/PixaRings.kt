package com.pixamob.pixacompose.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.ProvideContentStyle
import com.pixamob.pixacompose.theme.PixaTheme

/**
 * Several progress rings inside each other, outermost first: a goal per ring, such as move,
 * exercise and stand. [values] are clamped to 0..1, and [colors] gives each ring its colour.
 * Each ring's track is a faint tint of its colour unless [trackColor] is set. [content] sits in
 * the middle. Each ring is its own progress item for a screen reader.
 */
@Composable
public fun PixaRings(
    values: List<Float>,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    strokeWidth: Dp = 9.dp,
    /** Space between two rings. */
    gap: Dp = 2.dp,
    trackColor: Color = Color.Unspecified,
    roundCaps: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    require(colors.size >= values.size) { "PixaRings needs a colour for every value" }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        values.forEachIndexed { index, value ->
            val target = value.coerceIn(0f, 1f)
            val fraction by animateFloatAsState(target, PixaTheme.motion.state.spec())
            val color = colors[index]
            val track = trackColor.takeOrElse { tintFill(color) }
            Box(
                Modifier
                    .matchParentSize()
                    .progressSemantics(target)
                    .drawBehind {
                        val inset = index * (strokeWidth.toPx() + gap.toPx())
                        drawRing(color, track, fraction, strokeWidth.toPx(), inset, roundCaps)
                    },
            )
        }
        ProvideContentStyle(PixaTheme.colors.foreground, PixaTheme.typography.caption) { content() }
    }
}

/** A full [track] circle and an arc of [color] from the top, [inset] from the edge of the area. */
internal fun DrawScope.drawRing(color: Color, track: Color, fraction: Float, stroke: Float, inset: Float, roundCaps: Boolean) {
    val edge = inset + stroke / 2
    val arcSize = Size(size.width - edge * 2, size.height - edge * 2)
    if (arcSize.minDimension <= 0f) return
    val topLeft = Offset(edge, edge)
    drawArc(track, 0f, 360f, useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(stroke))
    // A bouncy style may overshoot; the arc itself must stay a single turn.
    val sweep = 360f * fraction.coerceIn(0f, 1f)
    if (sweep > 0f) {
        val cap = if (roundCaps) StrokeCap.Round else StrokeCap.Butt
        drawArc(color, -90f, sweep, useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(stroke, cap = cap))
    }
}
