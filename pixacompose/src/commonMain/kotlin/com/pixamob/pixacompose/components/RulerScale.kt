package com.pixamob.pixacompose.components

import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * The steps of a [PixaRulerPicker], counted as whole numbers from zero, so moving a thousand steps
 * of 0.1 and back ends on the value it started from. [first] and [last] are the ends of the range.
 */
internal data class RulerScale(val step: Double, val first: Int, val last: Int) {
    fun indexOf(value: Double): Int = if (value.isNaN()) first else (value / step).coerceIn(first.toDouble(), last.toDouble()).roundToInt()

    /** The step nearest to a [position] between steps, inside the range. */
    fun nearest(position: Float): Int = clamp(position).roundToInt()

    fun clamp(position: Float): Float = position.coerceIn(first.toFloat(), last.toFloat())

    /** Rounded to a billionth, which drops what multiplying by a step such as 0.1 leaves behind. */
    fun valueAt(index: Int): Double = (index * step * Precision).roundToLong() / Precision

    /** The steps within [reach] steps of [position]: the only ones worth drawing. */
    fun visible(position: Float, reach: Float): IntRange =
        kotlin.math.ceil(position - reach).toInt().coerceAtLeast(first)..kotlin.math.floor(position + reach).toInt().coerceAtMost(last)

    companion object {
        private const val Precision = 1e9

        fun of(range: ClosedFloatingPointRange<Double>, step: Double): RulerScale {
            require(step > 0.0) { "step must be above zero, was $step" }
            // The ends snap inward to whole steps; the small slack keeps 0.3 / 0.1 at 3.
            val first = kotlin.math.ceil(range.start / step - 1e-6).toInt()
            val last = kotlin.math.floor(range.endInclusive / step + 1e-6).toInt()
            return RulerScale(step, first, last.coerceAtLeast(first))
        }
    }
}
