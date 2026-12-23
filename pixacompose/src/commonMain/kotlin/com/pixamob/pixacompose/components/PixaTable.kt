package com.pixamob.pixacompose.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.ProvideContentStyle
import com.pixamob.pixacompose.theme.PixaTheme

/**
 * A table whose first column stays in place while the others scroll sideways together. When the
 * columns fit they share the width and nothing scrolls. Text in a cell wraps.
 *
 * It has no frame of its own: put it in a `PixaCard(contentPadding = PaddingValues(0.dp))`. All
 * rows are composed at once, so it suits a comparison in an article, not hundreds of rows.
 *
 * ```
 * PixaTable(columns = names.size, rows = data.size, header = { PixaText(names[it]) }) { row, column ->
 *     PixaText(data[row][column])
 * }
 * ```
 *
 * @param isSection rows that name the rows under them: only their first cell is drawn, across
 * the whole width.
 * @param firstColumnShare most of the table's width the first column takes, up to [firstColumnMax].
 * @param minColumnWidth the other columns are at least this wide, and scroll when they do not fit.
 */
@Composable
public fun PixaTable(
    columns: Int,
    rows: Int,
    header: @Composable (column: Int) -> Unit,
    modifier: Modifier = Modifier,
    isSection: (row: Int) -> Boolean = { false },
    firstColumnShare: Float = 0.4f,
    firstColumnMax: Dp = 256.dp,
    minColumnWidth: Dp = 132.dp,
    cell: @Composable (row: Int, column: Int) -> Unit,
) {
    if (columns < 1) return
    val colors = PixaTheme.colors
    val strong = PixaTheme.typography.label
    val scroll = rememberScrollState()
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val others = columns - 1
        val first = if (others == 0) maxWidth else minOf(maxWidth * firstColumnShare, firstColumnMax)
        val other = if (others == 0) 0.dp else maxOf((maxWidth - first) / others, minColumnWidth)
        Column {
            TableRow(columns, first, other, scroll, Modifier.semantics { heading() }) { column ->
                ProvideContentStyle(colors.foreground, strong) { header(column) }
            }
            repeat(rows) { row ->
                PixaSeparator()
                if (isSection(row)) {
                    PixaSurface(Modifier.fillMaxWidth(), color = colors.muted, contentColor = colors.foreground, shape = RectangleShape) {
                        Box(Modifier.padding(horizontal = PixaTheme.spacing.md, vertical = PixaTheme.spacing.sm).semantics { heading() }) {
                            ProvideContentStyle(colors.foreground, strong) { cell(row, 0) }
                        }
                    }
                } else {
                    TableRow(columns, first, other, scroll) { column ->
                        if (column == 0) ProvideContentStyle(colors.foreground, strong) { cell(row, 0) }
                        else ProvideContentStyle(colors.mutedForeground, PixaTheme.typography.bodySmall) { cell(row, column) }
                    }
                }
            }
        }
    }
}

@Composable
private fun TableRow(columns: Int, first: Dp, other: Dp, scroll: ScrollState, modifier: Modifier = Modifier, cell: @Composable (Int) -> Unit) {
    val line = PixaTheme.colors.border
    val thickness = PixaTheme.decoration.borderWidth.coerceAtLeast(1.dp)
    val padding = Modifier.padding(PixaTheme.spacing.md)
    Row(
        modifier.fillMaxWidth().drawBehind {
            if (columns < 2) return@drawBehind
            val x = if (layoutDirection == LayoutDirection.Ltr) first.toPx() else size.width - first.toPx()
            drawLine(line, Offset(x, 0f), Offset(x, size.height), thickness.toPx())
        },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(first).then(padding)) { cell(0) }
        // Every row has the same width and the same scroll state, so they move as one.
        Row(Modifier.weight(1f).horizontalScroll(scroll), verticalAlignment = Alignment.CenterVertically) {
            for (column in 1 until columns) Box(Modifier.width(other).then(padding)) { cell(column) }
        }
    }
}
