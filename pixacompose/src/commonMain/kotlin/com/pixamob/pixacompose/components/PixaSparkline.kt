package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.theme.PixaTheme

/** Strength of the fill under the line, at its top. */
private const val AreaAlpha = 0.22f

/**
 * A small line chart with no axes or labels, for a trend inside a tile. The line spans the
 * lowest to the highest value; [fill] shades the area under it, and [highlightLast] puts a dot
 * on the latest value. It has no size of its own beyond a small minimum: give it one.
 * Charts with axes, several series or touch are in `pixacompose-charts`.
 */
@Composable
public fun PixaSparkline(
    values: List<Number>,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    strokeWidth: Dp = 2.dp,
    fill: Boolean = true,
    highlightLast: Boolean = true,
    /** What the trend says, for screen readers, e.g. "Volume up 12% this month". */
    contentDescription: String? = null,
) {
    val line = color.takeOrElse { PixaTheme.colors.primary }
    val points = values.map { it.toFloat() }
    Box(modifier.defaultMinSize(minWidth = 48.dp, minHeight = 24.dp).describedAs(contentDescription).drawBehind {
        if (points.isEmpty()) return@drawBehind
        val stroke = strokeWidth.toPx()
        // Room at the edges for the stroke and the end dot.
        val pad = if (highlightLast) stroke * 2 else stroke / 2
        val low = points.min()
        val range = (points.max() - low).takeIf { it > 0f }
        val width = size.width - pad * 2
        val height = size.height - pad * 2
        val step = if (points.size > 1) width / (points.size - 1) else 0f
        val offsets = points.mapIndexed { i, v ->
            val y = if (range == null) 0.5f else 1f - (v - low) / range
            Offset(pad + if (points.size > 1) i * step else width / 2, pad + y * height)
        }
        val path = Path().apply {
            moveTo(offsets.first().x, offsets.first().y)
            offsets.drop(1).forEach { lineTo(it.x, it.y) }
        }
        if (fill && offsets.size > 1) {
            val area = Path().apply {
                addPath(path)
                lineTo(offsets.last().x, size.height)
                lineTo(offsets.first().x, size.height)
                close()
            }
            drawPath(area, Brush.verticalGradient(listOf(line.copy(alpha = line.alpha * AreaAlpha), Color.Transparent)))
        }
        drawPath(path, line, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        if (highlightLast) drawCircle(line, stroke * 2, offsets.last())
    })
}

internal fun Modifier.describedAs(description: String?): Modifier =
    if (description == null) this else semantics { contentDescription = description }
