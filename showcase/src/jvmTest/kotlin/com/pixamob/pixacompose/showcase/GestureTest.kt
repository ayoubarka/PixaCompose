package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.Density
import androidx.compose.ui.use
import com.pixamob.pixacompose.components.PixaSwipeRow
import com.pixamob.pixacompose.components.PixaWeekStrip
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.styles.PixaStyles
import com.pixamob.pixacompose.theme.PixaTheme
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals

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
