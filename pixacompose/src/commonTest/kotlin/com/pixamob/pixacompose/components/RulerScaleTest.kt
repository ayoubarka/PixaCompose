package com.pixamob.pixacompose.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RulerScaleTest {
    private val weight = RulerScale.of(0.1..90.0, 0.1)

    @Test
    fun endsAreWholeSteps() {
        assertEquals(1 to 900, weight.first to weight.last)
        // 0.3 / 0.1 is a hair under 3, and must still count as 3.
        assertEquals(3 to 7, RulerScale.of(0.3..0.7, 0.1).let { it.first to it.last })
        assertEquals(1 to 3, RulerScale.of(0.04..0.17, 0.05).let { it.first to it.last })
    }

    @Test
    fun everyStepComesBackToItself() {
        for (index in weight.first..weight.last) assertEquals(index, weight.indexOf(weight.valueAt(index)))
    }

    @Test
    fun valuesDoNotDrift() {
        assertEquals(12.3, weight.valueAt(123))
        assertEquals(0.3, weight.valueAt(3))
        assertEquals(0.15, RulerScale.of(0.05..50.0, 0.05).valueAt(3))
    }

    @Test
    fun outsideTheRangeIsClamped() {
        assertEquals(900, weight.indexOf(500.0))
        assertEquals(1, weight.indexOf(-4.0))
        assertEquals(1, weight.indexOf(Double.NaN))
        assertEquals(900, weight.nearest(1200f))
        assertEquals(124, weight.nearest(123.6f))
    }

    @Test
    fun onlyTicksNearTheNeedleAreVisible() {
        assertEquals(118..128, weight.visible(123.2f, 5.2f))
        assertEquals(1..6, weight.visible(1f, 5f))
    }

    @Test
    fun negativeRangesWork() {
        val degrees = RulerScale.of(-10.0..10.0, 0.5)
        assertEquals(-20 to 20, degrees.first to degrees.last)
        assertEquals(-2.5, degrees.valueAt(-5))
    }

    @Test
    fun aStepOfZeroIsRefused() {
        assertFailsWith<IllegalArgumentException> { RulerScale.of(0.0..1.0, 0.0) }
    }
}
