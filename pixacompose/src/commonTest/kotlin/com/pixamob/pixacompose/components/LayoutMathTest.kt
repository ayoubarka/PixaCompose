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

    @Test
    fun stepsFromTheStartValueWhileEmpty() {
        assertEquals("62.5", steppedValue("", 2.5, 60.0, 0.0, '.'))
        assertEquals("63,5", steppedValue("", 1.0, 62.5, 0.0, ','))
        assertEquals("1", steppedValue("", 1.0, null, 0.0, '.'))
        assertEquals("0", steppedValue("", -1.0, null, 0.0, '.'))
        // A typed value wins over the start.
        assertEquals("11", steppedValue("10", 1.0, 60.0, 0.0, '.'))
    }

    @Test
    fun searchIgnoresCaseAndAccents() {
        assertEquals("pastor aleman", "Pastor alemán".searchKey())
        assertEquals("grosser munsterlander", " Großer Münsterländer".searchKey())
        assertEquals("epagneul breton", "Épagneul-Breton".searchKey())
    }

    @Test
    fun ordersAndFiltersOptions() {
        val names = listOf("Other", "Whippet", "Épagneul", "Mixed", "Beagle")
        val listed = names.mapIndexed { i, name -> NamedOption(i, name, name, if (name == "Mixed") -1 else if (name == "Other") 1 else 0) }.inOrder()
        assertEquals(listOf("Mixed", "Beagle", "Épagneul", "Whippet", "Other"), listed.map { it.name })
        assertEquals(listOf("Épagneul", "Other"), listed.matching("epa") { it == "Other" }.map { it.name })
        assertEquals(emptyList(), listed.matching("zzz") { false }.map { it.name })
    }
}
