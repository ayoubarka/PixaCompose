package com.pixamob.pixacompose.components

import kotlin.test.Test
import kotlin.test.assertEquals

class LayoutMathTest {
    private fun tile(span: Int = 1, rowSpan: Int = 1) = BentoTile(span, rowSpan, null) {}

    private fun cells(columns: Int, vararg tiles: BentoTile) =
        placeTiles(columns, tiles.toList()).map { listOf(it.column, it.row, it.span, it.rowSpan) }

    @Test
    fun tallTileBesideTwoStacked() {
        assertEquals(
            listOf(listOf(0, 0, 1, 2), listOf(1, 0, 1, 1), listOf(1, 1, 1, 1), listOf(0, 2, 1, 1)),
            cells(2, tile(rowSpan = 2), tile(), tile(), tile()),
        )
    }

    @Test
    fun wideTileWrapsToANewRow() {
        assertEquals(
            listOf(listOf(0, 0, 1, 1), listOf(0, 1, 2, 1), listOf(0, 2, 2, 1)),
            cells(2, tile(), tile(span = 2), tile(span = 5)),
        )
    }

    @Test
    fun formatsSteppedNumbers() {
        assertEquals("62.5", formatDecimal(60.0 + 2.5, 1))
        assertEquals("10", formatDecimal(10.0, 2))
        assertEquals("0.3", formatDecimal(0.1 + 0.2, 2))
        assertEquals("2,25", formatDecimal(2.25, 2, ','))
    }
}
