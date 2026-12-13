package com.pixamob.pixacompose.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.theme.PixaTheme

/**
 * One row of a timeline in a list, lazy or not: a [node] at the start, centred on the row, joined
 * by a line to the rows above and below, and the [content] beside it. Put rows directly under
 * each other, without spacing, so their lines meet. The line starts at the [first] row and ends
 * at the [last], so marking them per group (a month, a day) breaks it between groups.
 *
 * [node] is usually a small [PixaIconTile]; use one size through a list. Give rows a common
 * height with `Modifier.heightIn(min = 64.dp)`. For a process with done and current steps use
 * [PixaTimeline].
 *
 * @param color the line, an app's accent or the input outline colour by default.
 */
@Composable
public fun PixaTimelineRow(
    first: Boolean,
    last: Boolean,
    node: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = PixaTheme.colors.input,
    content: @Composable () -> Unit,
) {
    val lineWidth = PixaTheme.decoration.borderWidth.coerceAtLeast(2.dp)
    val gap = PixaTheme.spacing.md
    Layout(
        modifier = modifier,
        content = {
            Box { node() }
            Box { content() }
            // Two pieces that stop at the node, so a translucent line or node never overlaps.
            Box(Modifier.background(if (first) Color.Transparent else color))
            Box(Modifier.background(if (last) Color.Transparent else color))
        },
    ) { (nodeBox, contentBox, above, below), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val nodeItem = nodeBox.measure(loose)
        val inset = nodeItem.width + gap.roundToPx()
        val room = if (constraints.hasBoundedWidth) (constraints.maxWidth - inset).coerceAtLeast(0) else Constraints.Infinity
        val contentItem = contentBox.measure(
            Constraints(minWidth = if (constraints.hasBoundedWidth) room else 0, maxWidth = room, maxHeight = constraints.maxHeight),
        )
        val width = constraints.constrainWidth(inset + contentItem.width)
        val height = constraints.constrainHeight(maxOf(nodeItem.height, contentItem.height))
        val nodeTop = (height - nodeItem.height) / 2
        val nodeBottom = nodeTop + nodeItem.height
        val stroke = lineWidth.roundToPx()
        val top = above.measure(Constraints.fixed(stroke, nodeTop.coerceAtLeast(0)))
        val bottom = below.measure(Constraints.fixed(stroke, (height - nodeBottom).coerceAtLeast(0)))
        layout(width, height) {
            val lineX = (nodeItem.width - stroke) / 2
            top.placeRelative(lineX, 0)
            bottom.placeRelative(lineX, nodeBottom)
            nodeItem.placeRelative(0, nodeTop)
            contentItem.placeRelative(inset, (height - contentItem.height) / 2)
        }
    }
}
