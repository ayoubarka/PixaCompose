package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.pixamob.pixacompose.theme.PixaTheme
import kotlin.math.roundToInt

/** Declares the tiles of a [PixaBentoGrid]. */
public interface PixaBentoScope {
    /**
     * One tile, [span] columns wide and [rowSpan] rows tall. Its content is stretched to the
     * whole cell, so a [PixaCard] inside lines up with its neighbours.
     */
    public fun tile(span: Int = 1, rowSpan: Int = 1, key: Any? = null, content: @Composable () -> Unit)
}

/**
 * Tiles of mixed sizes in [columns] equal columns, placed in reading order into the first
 * free cell. Each row is as tall as its tallest tile, so tiles in a row line up, and a tile
 * spanning rows (a tall tile beside two stacked ones) is at least as tall as the rows it spans.
 * The grid does not scroll; put it in a scrolling column.
 *
 * ```
 * PixaBentoGrid {
 *     tile(span = 2) { PixaCard { ... } }
 *     tile(rowSpan = 2) { PixaStatTile(...) }
 *     tile { PixaStatTile(...) }
 *     tile { PixaStatTile(...) }
 * }
 * ```
 */
@Composable
public fun PixaBentoGrid(
    modifier: Modifier = Modifier,
    columns: Int = 2,
    gap: Dp = PixaTheme.spacing.md,
    content: PixaBentoScope.() -> Unit,
) {
    require(columns > 0) { "columns must be positive" }
    val tiles = BentoTiles().apply(content).tiles
    val cells = placeTiles(columns, tiles)
    Layout(
        modifier = modifier,
        content = {
            tiles.forEachIndexed { index, tile ->
                key(tile.key ?: index) { Box(propagateMinConstraints = true) { tile.content() } }
            }
        },
    ) { measurables, constraints ->
        check(constraints.hasBoundedWidth) { "PixaBentoGrid needs a bounded width" }
        val width = constraints.maxWidth
        val gapPx = gap.roundToPx()
        val cellWidth = (width - gapPx * (columns - 1)).coerceAtLeast(0) / columns.toFloat()
        fun x(column: Int) = (column * (cellWidth + gapPx)).roundToInt()
        fun tileWidth(cell: BentoCell) = x(cell.column + cell.span) - gapPx - x(cell.column)

        val rowCount = cells.maxOfOrNull { it.row + it.rowSpan } ?: 0
        val rows = IntArray(rowCount)
        // Single-row tiles set the row heights; tiles spanning rows then stretch them if needed.
        cells.forEachIndexed { i, cell ->
            if (cell.rowSpan == 1) {
                rows[cell.row] = maxOf(rows[cell.row], measurables[i].minIntrinsicHeight(tileWidth(cell)))
            }
        }
        cells.forEachIndexed { i, cell ->
            if (cell.rowSpan > 1) {
                val spanned = cell.row until cell.row + cell.rowSpan
                val available = spanned.sumOf { rows[it] } + gapPx * (cell.rowSpan - 1)
                val missing = measurables[i].minIntrinsicHeight(tileWidth(cell)) - available
                if (missing > 0) spanned.forEachIndexed { n, r -> rows[r] += missing / cell.rowSpan + if (n < missing % cell.rowSpan) 1 else 0 }
            }
        }
        val rowTop = IntArray(rowCount + 1)
        for (r in 0 until rowCount) rowTop[r + 1] = rowTop[r] + rows[r] + gapPx
        fun tileHeight(cell: BentoCell) = rowTop[cell.row + cell.rowSpan] - gapPx - rowTop[cell.row]

        val placeables = measurables.mapIndexed { i, measurable ->
            val cell = cells[i]
            measurable.measure(Constraints.fixed(tileWidth(cell), tileHeight(cell)))
        }
        val height = (rowTop[rowCount] - if (rowCount > 0) gapPx else 0).coerceAtLeast(0)
        layout(width, height) {
            placeables.forEachIndexed { i, placeable -> placeable.place(x(cells[i].column), rowTop[cells[i].row]) }
        }
    }
}

internal class BentoTile(val span: Int, val rowSpan: Int, val key: Any?, val content: @Composable () -> Unit)

private class BentoTiles : PixaBentoScope {
    val tiles = mutableListOf<BentoTile>()

    override fun tile(span: Int, rowSpan: Int, key: Any?, content: @Composable () -> Unit) {
        tiles += BentoTile(span.coerceAtLeast(1), rowSpan.coerceAtLeast(1), key, content)
    }
}

internal class BentoCell(val column: Int, val row: Int, val span: Int, val rowSpan: Int)

/** Places tiles in order, each in the first free cell at or after the previous tile's. */
internal fun placeTiles(columns: Int, tiles: List<BentoTile>): List<BentoCell> {
    val taken = mutableListOf<BooleanArray>()
    fun isTaken(row: Int, column: Int) = taken.getOrNull(row)?.get(column) == true
    var cursorRow = 0
    var cursorColumn = 0
    return tiles.map { tile ->
        val span = tile.span.coerceAtMost(columns)
        var row = cursorRow
        var column = cursorColumn
        while (true) {
            if (column + span > columns) { row++; column = 0; continue }
            val free = (row until row + tile.rowSpan).all { r -> (column until column + span).none { isTaken(r, it) } }
            if (free) break
            column++
        }
        for (r in row until row + tile.rowSpan) {
            while (taken.size <= r) taken += BooleanArray(columns)
            for (c in column until column + span) taken[r][c] = true
        }
        cursorRow = row
        cursorColumn = column + span
        BentoCell(column, row, span, tile.rowSpan)
    }
}
