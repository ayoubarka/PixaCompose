package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.use
import com.pixamob.pixacompose.components.PixaButton
import com.pixamob.pixacompose.components.PixaRulerPicker
import com.pixamob.pixacompose.components.PixaSwipeAction
import com.pixamob.pixacompose.components.PixaSwipeActions
import com.pixamob.pixacompose.components.PixaSwipeRow
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.components.PixaWeekStrip
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.styles.PixaStyles
import com.pixamob.pixacompose.theme.PixaTheme
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Swipes on the components that react to them, checked by what they call back. */
class GestureTest {
    private fun swipe(from: Float, to: Float, y: Float = 40f, content: @Composable () -> Unit) {
        ImageComposeScene(width = 840, height = 200, density = Density(2f)) {
            PixaTheme(style = PixaStyles.Minimal) { Column(Modifier.fillMaxWidth()) { content() } }
        }.use { scene ->
            var time = 0L
            fun frame() { time += 16_000_000; scene.render(nanoTime = time) }
            frame()
            scene.sendPointerEvent(PointerEventType.Press, Offset(from, y))
            frame()
            repeat(10) { step ->
                scene.sendPointerEvent(PointerEventType.Move, Offset(from + (to - from) * (step + 1) / 10, y))
                frame()
            }
            scene.sendPointerEvent(PointerEventType.Release, Offset(to, y))
            repeat(120) { frame() }
        }
    }

    /** Drags a ruler at 12.3 and returns every value it called back with. */
    private fun rulerValues(from: Float, to: Float, start: Double = 12.3, enabled: Boolean = true, rtl: Boolean = false): List<Double> {
        val seen = mutableListOf<Double>()
        swipe(from, to) {
            var value by remember { mutableDoubleStateOf(start) }
            CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                PixaRulerPicker(value, { value = it; seen += it }, valueRange = 0.1..90.0, enabled = enabled)
            }
        }
        return seen
    }

    @Test
    fun rulerGoesUpWhenDraggedTowardTheStart() {
        val seen = rulerValues(from = 600f, to = 360f)
        assertTrue(seen.last() > 12.3, "$seen")
        // Every step passed is reported once, each a clean tenth.
        assertEquals(seen.distinct(), seen)
        seen.forEach { assertEquals(kotlin.math.round(it * 10) / 10, it) }
    }

    @Test
    fun rulerMirrorsRightToLeft() {
        assertTrue(rulerValues(from = 600f, to = 360f, rtl = true).last() < 12.3)
    }

    @Test
    fun rulerStopsAtTheEndOfItsRange() {
        assertEquals(0.1, rulerValues(from = 100f, to = 800f, start = 0.6).last())
    }

    @Test
    fun rulerIsStillUntilTouchedAndWhenDisabled() {
        assertEquals(emptyList(), rulerValues(from = 600f, to = 600f))
        assertEquals(emptyList(), rulerValues(from = 600f, to = 360f, enabled = false))
    }

    @Test
    fun swipeRowDeletesPastThreshold() {
        var deleted = 0
        swipe(from = 760f, to = 120f) { PixaSwipeRow(onSwipeDelete = { deleted++ }) { PixaText("Set 1") } }
        assertEquals(1, deleted)
    }

    @Test
    fun swipeRowSpringsBackOnShortSwipe() {
        var deleted = 0
        swipe(from = 760f, to = 640f) { PixaSwipeRow(onSwipeDelete = { deleted++ }) { PixaText("Set 1") } }
        assertEquals(0, deleted)
    }

    /** Swipes from [from] to [to] over ten frames, then taps at [tapX]; event times follow the frames. */
    private fun swipeThenTap(from: Float, to: Float, tapX: Float, y: Float = 40f, content: @Composable () -> Unit) {
        ImageComposeScene(width = 840, height = 200, density = Density(2f)) {
            PixaTheme(style = PixaStyles.Minimal) { Column(Modifier.fillMaxWidth()) { content() } }
        }.use { scene ->
            var time = 0L
            fun frame() { time += 16_000_000; scene.render(nanoTime = time) }
            frame()
            scene.sendPointerEvent(PointerEventType.Press, Offset(from, y), timeMillis = time / 1_000_000)
            frame()
            repeat(10) { step ->
                scene.sendPointerEvent(PointerEventType.Move, Offset(from + (to - from) * (step + 1) / 10, y), timeMillis = time / 1_000_000)
                frame()
            }
            scene.sendPointerEvent(PointerEventType.Release, Offset(to, y), timeMillis = time / 1_000_000)
            repeat(120) { frame() }
            scene.sendPointerEvent(PointerEventType.Press, Offset(tapX, y), timeMillis = time / 1_000_000)
            frame()
            scene.sendPointerEvent(PointerEventType.Release, Offset(tapX, y), timeMillis = time / 1_000_000)
            repeat(60) { frame() }
        }
    }

    @Composable
    private fun TwoSided(onDelete: () -> Unit, onDone: () -> Unit, onRow: () -> Unit = {}) {
        PixaSwipeActions(
            start = listOf(PixaSwipeAction(PixaIcons.Close, "Delete", onClick = onDelete)),
            end = listOf(PixaSwipeAction(PixaIcons.Check, "Done", onClick = onDone)),
        ) { PixaButton(onClick = onRow, modifier = Modifier.fillMaxWidth()) { PixaText("Walk") } }
    }

    @Test
    fun swipeActionsRevealDeleteAtTheStart() {
        var deleted = 0
        var done = 0
        // Swiping right shows delete on the left; a swipe alone runs nothing.
        swipeThenTap(from = 200f, to = 600f, tapX = 60f) { TwoSided({ deleted++ }, { done++ }) }
        assertEquals(1, deleted)
        assertEquals(0, done)
    }

    @Test
    fun swipeActionsRevealDoneAtTheEnd() {
        var deleted = 0
        var done = 0
        swipeThenTap(from = 600f, to = 200f, tapX = 790f) { TwoSided({ deleted++ }, { done++ }) }
        assertEquals(0, deleted)
        assertEquals(1, done)
    }

    @Test
    fun swipeActionsShortSwipeRevealsNothing() {
        var deleted = 0
        var row = 0
        swipeThenTap(from = 400f, to = 440f, tapX = 60f) { TwoSided({ deleted++ }, {}, { row++ }) }
        assertEquals(0, deleted)
        assertEquals(1, row)
    }

    @Test
    fun weekStripSwipesBetweenWeeks() {
        val monday = LocalDate(2026, 11, 30)
        val week = List(7) { monday.plus(it, DateTimeUnit.DAY) }
        var moved = 0
        swipe(from = 600f, to = 200f) { PixaWeekStrip(week, today = monday, onPrevious = { moved-- }, onNext = { moved++ }) }
        assertEquals(1, moved)
        swipe(from = 200f, to = 600f) { PixaWeekStrip(week, today = monday, onPrevious = { moved-- }, onNext = { moved++ }) }
        assertEquals(0, moved)
    }
}
