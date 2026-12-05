package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.theme.PixaTheme

/** Share of each slot taken by the gap between bars. */
private const val GapShare = 0.3f

/**
 * Small bars with no axes or labels, for a week of values inside a tile. Bars rise from the
 * bottom in proportion to the highest value; a zero still shows as a sliver. With
 * [highlightLast], only the latest bar takes [color] and the others the muted colour.
 * It has no size of its own beyond a small minimum: give it one.
 */
@Composable
public fun PixaMiniBars(
    values: List<Number>,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    highlightLast: Boolean = false,
    /** What the bars say, for screen readers, e.g. "4 workouts this week". */
    contentDescription: String? = null,
) {
    val bar = color.takeOrElse { PixaTheme.colors.primary }
    val rest = if (highlightLast) PixaTheme.colors.muted else bar
    val points = values.map { it.toFloat().coerceAtLeast(0f) }
    Box(modifier.defaultMinSize(minWidth = 48.dp, minHeight = 24.dp).describedAs(contentDescription).drawBehind {
        if (points.isEmpty()) return@drawBehind
        val high = points.max().takeIf { it > 0f } ?: 1f
        val slot = size.width / points.size
        val gap = slot * GapShare
        val width = slot - gap
        val radius = CornerRadius(width / 2)
        points.forEachIndexed { i, v ->
            val h = (size.height * v / high).coerceAtLeast(width.coerceAtMost(size.height))
            drawRoundRect(
                color = if (i == points.lastIndex) bar else rest,
                topLeft = Offset(i * slot + gap / 2, size.height - h),
                size = Size(width, h),
                cornerRadius = radius,
            )
        }
    })
}
