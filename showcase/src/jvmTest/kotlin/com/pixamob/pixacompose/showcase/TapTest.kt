package com.pixamob.pixacompose.showcase

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.use
import com.pixamob.pixacompose.components.PixaBottomBar
import com.pixamob.pixacompose.components.PixaBottomBarItem
import com.pixamob.pixacompose.components.PixaCalendar
import com.pixamob.pixacompose.components.PixaExpandableText
import com.pixamob.pixacompose.components.PixaOptionRow
import com.pixamob.pixacompose.components.PixaTimelineRow
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.styles.PixaStyles
import com.pixamob.pixacompose.theme.PixaTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Taps on laid-out components, checked by what they call back and how tall they become. */
class TapTest {
    /** Lays [content] out at the top of a 420 dp wide scene, then taps each of [taps] in turn. */
    private fun tap(taps: List<Offset>, content: @Composable () -> Unit) {
        ImageComposeScene(width = 840, height = 800, density = Density(2f)) {
            PixaTheme(style = PixaStyles.Minimal) { Column(Modifier.fillMaxWidth()) { content() } }
        }.use { scene ->
            var time = 0L
            fun frame() { time += 16_000_000; scene.render(nanoTime = time) }
            repeat(5) { frame() }
            for (at in taps) {
                scene.sendPointerEvent(PointerEventType.Press, at, timeMillis = time / 1_000_000)
                frame()
                scene.sendPointerEvent(PointerEventType.Release, at, timeMillis = time / 1_000_000)
                repeat(120) { frame() }
            }
        }
    }

    @Test
    fun pillNavBarFillsTheWidthWithItsActionAtTheEnd() {
        var picked = -1
        var added = 0
        // The last tab sits against the action; the action ends at the bar's edge.
        tap(listOf(Offset(660f, 56f), Offset(800f, 56f))) { PillNavActionBar(0, { picked = it }, { added++ }) }
        assertEquals(3, picked)
        assertEquals(1, added)
    }

    @Test
    fun pillNavBarMirrorsRightToLeft() {
        var picked = -1
        var added = 0
        tap(listOf(Offset(180f, 56f), Offset(40f, 56f))) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                PillNavActionBar(0, { picked = it }, { added++ })
            }
        }
        assertEquals(3, picked)
        assertEquals(1, added)
    }

    /** Height in pixels of a note folded to two lines, after tapping its button [taps] times. */
    private fun noteHeight(text: String, taps: Int): Int {
        var height = 0
        // The button sits under two lines of text, its label near the start.
        var button = 0
        tap(emptyList()) { Note(text) { button = it } }
        val folded = button
        repeat(taps) { tapped ->
            val times = List(tapped + 1) { if (it % 2 == 0) folded else height }
            tap(times.map { Offset(40f, it - 20f) }) { Note(text) { height = it } }
        }
        return if (taps == 0) folded else height
    }

    @Composable
    private fun Note(text: String, onHeight: (Int) -> Unit) {
        PixaExpandableText(text, moreLabel = "More", lessLabel = "Less", modifier = Modifier.onSizeChanged { onHeight(it.height) })
    }

    @Test
    fun expandableTextOpensAndFoldsBack() {
        val folded = noteHeight(LongNote, taps = 0)
        assertTrue(noteHeight(LongNote, taps = 1) > folded)
        assertEquals(folded, noteHeight(LongNote, taps = 2))
    }

    @Test
    fun expandableTextHasNoButtonWhenTheTextFits() {
        assertTrue(noteHeight("Fine.", taps = 0) < noteHeight(LongNote, taps = 0) / 2)
        assertEquals(noteHeight("Fine.", taps = 0), noteHeight("Fine.", taps = 1))
    }

    @Test
    fun timelineRowsMeetAndCentreTheirNodes() {
        val node = mutableListOf<Float>()
        var height = 0
        tap(emptyList()) {
            PixaTimelineRow(
                first = true,
                last = false,
                node = { Box(Modifier.size(32.dp).onGloballyPositioned { node += it.boundsInRoot().center.y }) },
                modifier = Modifier.heightIn(min = 64.dp).onSizeChanged { height = it.height },
            ) { PixaText("12 Dec") }
        }
        assertEquals(128, height)
        assertEquals(64f, node.last())
    }

    /** Title, an earlier year, March (second row, first column), then the first cell of the third week. */
    @Test
    fun calendarJumpsToAYearAndMonth() {
        val shown = mutableListOf<LocalDate>()
        var picked: LocalDate? = null
        tap(listOf(Offset(280f, 48f), Offset(90f, 200f), Offset(280f, 255f), Offset(40f, 400f))) {
            PixaCalendar(
                selected = LocalDate(2026, 11, 12),
                onSelect = { picked = it },
                years = 1926..2026,
                onMonthChange = { shown += it; true },
            )
        }
        assertEquals(2, shown.size)
        assertTrue(shown[0].year < 2026)
        assertEquals(11, shown[0].month.number)
        assertEquals(LocalDate(shown[0].year, 3, 1), shown[1])
        assertEquals(shown[1].year to shown[1].month, picked?.let { it.year to it.month })
    }

    @Test
    fun barsKeepTouchesFromWhatIsBehind() {
        var behind = 0
        // Between two idle items, then in the gap before the action.
        tap(listOf(Offset(330f, 56f), Offset(720f, 56f))) {
            Box {
                Box(Modifier.matchParentSize().clickable { behind++ })
                PillNavActionBar(0, {}, {})
            }
        }
        // The bar's own edge, beside its first item.
        tap(listOf(Offset(6f, 60f))) {
            Box {
                Box(Modifier.matchParentSize().clickable { behind++ })
                PixaBottomBar { PixaBottomBarItem(true, {}) { PixaText("Home") } }
            }
        }
        assertEquals(0, behind)
    }

    @Test
    fun linkInsideTextIsTapped() {
        var opened = 0
        tap(listOf(Offset(20f, 16f), Offset(200f, 16f))) {
            PixaText(
                buildAnnotatedString {
                    withLink(LinkAnnotation.Clickable("guide") { opened++ }) { append("Guide") }
                    append(" and plain words after it")
                },
            )
        }
        assertEquals(1, opened)
    }

    @Test
    fun optionRowPicksTheTappedOption() {
        var picked = ""
        tap(listOf(Offset(700f, 60f))) {
            PixaOptionRow(listOf("kg", "lb"), "kg", { picked = it }) { PixaText(it) }
        }
        assertEquals("lb", picked)
    }

    /** Frames until a state animation of the theme arrives, after its target changes. */
    private fun framesToArrive(reducedMotion: Boolean): Int {
        var on by mutableStateOf(false)
        var value = 0f
        ImageComposeScene(width = 100, height = 100) {
            PixaTheme(style = PixaStyles.Cartoon, reducedMotion = reducedMotion) {
                val shown by animateFloatAsState(if (on) 1f else 0f, PixaTheme.motion.state.spec())
                value = shown
            }
        }.use { scene ->
            var time = 0L
            fun frame() { time += 16_000_000; scene.render(nanoTime = time) }
            repeat(3) { frame() }
            on = true
            for (count in 1..200) {
                frame()
                if (value == 1f) return count
            }
        }
        return Int.MAX_VALUE
    }

    @Test
    fun reducedMotionArrivesAtOnce() {
        val reduced = framesToArrive(reducedMotion = true)
        assertTrue(reduced <= 4, "took $reduced frames")
        assertTrue(framesToArrive(reducedMotion = false) > reduced * 2)
    }
}
