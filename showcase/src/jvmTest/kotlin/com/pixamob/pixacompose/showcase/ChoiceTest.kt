package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.use
import com.pixamob.pixacompose.components.PixaAnimatedIcon
import com.pixamob.pixacompose.components.PixaAvatar
import com.pixamob.pixacompose.components.PixaAvatarTabs
import com.pixamob.pixacompose.components.PixaPictureOption
import com.pixamob.pixacompose.components.PixaQuantityPicker
import com.pixamob.pixacompose.components.PixaSegmentedControl
import com.pixamob.pixacompose.components.PixaSwatchPicker
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.styles.PixaStyles
import com.pixamob.pixacompose.theme.PixaTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Taps on the components that pick one of several, checked by what they call back. */
class ChoiceTest {
    private fun tap(x: Float, y: Float = 40f, rtl: Boolean = false, reduced: Boolean = true, content: @Composable () -> Unit) {
        ImageComposeScene(width = 800, height = 300, density = Density(2f)) {
            PixaTheme(style = PixaStyles.Minimal, reducedMotion = reduced) {
                CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                    Column(Modifier.fillMaxWidth()) { content() }
                }
            }
        }.use { scene ->
            var time = 0L
            fun frames(count: Int) = repeat(count) { time += 16_000_000; scene.render(nanoTime = time) }
            frames(20)
            scene.sendPointerEvent(PointerEventType.Press, Offset(x, y))
            frames(2)
            scene.sendPointerEvent(PointerEventType.Release, Offset(x, y))
            frames(10)
        }
    }

    /** The keys are 40 dp wide, the number between them 28. */
    private fun quantityAfter(x: Float, value: Int, onRemove: (() -> Unit)? = null): Int {
        var got = value
        tap(x) { PixaQuantityPicker(value, { got = it }, max = 3, onRemove = onRemove) }
        return got
    }

    @Test
    fun quantityStopsAtItsEnds() {
        assertEquals(1, quantityAfter(40f, 2))
        assertEquals(3, quantityAfter(176f, 2))
        assertEquals(3, quantityAfter(176f, 3))
        assertEquals(1, quantityAfter(40f, 1))
        var removed = 0
        assertEquals(1, quantityAfter(40f, 1) { removed++ })
        assertEquals(2, quantityAfter(40f, 3) { removed++ })
        assertEquals(1, removed)
    }

    private fun segmentAt(x: Float, rtl: Boolean = false, enabled: Boolean = true): String? {
        var got: String? = null
        tap(x, rtl = rtl) { PixaSegmentedControl(listOf("A", "B"), "A", { got = it }, Modifier.fillMaxWidth(), enabled) { PixaText(it) } }
        return got
    }

    @Test
    fun segmentsShareTheWidthAndMirror() {
        assertEquals("A", segmentAt(100f))
        assertEquals("B", segmentAt(700f))
        assertEquals("A", segmentAt(700f, rtl = true))
        assertEquals(null, segmentAt(700f, enabled = false))
    }

    private fun swatchAt(x: Float, y: Float = 40f, rtl: Boolean = false, enabled: Boolean = true): Int? {
        var got: Int? = null
        tap(x, y, rtl) {
            PixaSwatchPicker(List(10) { it }, null, { got = it }, { androidx.compose.ui.graphics.Color.Red }, { "Colour $it" }, Modifier.fillMaxWidth(), enabled)
        }
        return got
    }

    @Test
    fun swatchesWrapAndMirror() {
        // Seven fit in 400 dp; the eighth starts the next row.
        assertEquals(0, swatchAt(48f))
        assertEquals(0, swatchAt(752f, rtl = true))
        assertEquals(7, swatchAt(48f, y = 152f))
        assertEquals(null, swatchAt(48f, enabled = false))
    }

    @Test
    fun aPictureOptionIsPickedAnywhereOnIt() {
        var picked = false
        tap(700f, 180f) { PixaPictureOption(false, { picked = true }, Modifier.fillMaxWidth(), picture = {}) { PixaText("Round") } }
        assertTrue(picked)
    }

    private fun tabAt(x: Float, selected: Int = 0, rtl: Boolean = false): String? {
        var got: String? = null
        val items = List(20) { "T$it" }
        tap(x, rtl = rtl) {
            PixaAvatarTabs(items, items[selected], { got = it }, onAdd = { got = "add" }, label = { PixaText(it) }) { item, _ -> PixaAvatar { PixaText(item) } }
        }
        return got
    }

    @Test
    fun addStaysAtTheStart() {
        assertEquals("add", tabAt(60f))
        assertEquals("T0", tabAt(200f))
        assertEquals("add", tabAt(740f, rtl = true))
        // Also when the tabs have scrolled far.
        assertEquals("add", tabAt(60f, selected = 19))
    }

    @Test
    fun theSelectedTabIsScrolledIntoView() {
        assertEquals("T19", tabAt(740f, selected = 19))
    }

    @Test
    fun animatedIconPlaysOnceAndIsStillWithReducedMotion() {
        fun played(reduced: Boolean): List<Float> {
            val seen = mutableListOf<Float>()
            tap(790f, 290f, reduced = reduced) { PixaAnimatedIcon(durationMillis = 200) { progress, _ -> seen += progress } }
            return seen
        }
        val moving = played(reduced = false)
        assertEquals(0f, moving.first())
        assertEquals(1f, moving.last())
        assertEquals(moving.sorted(), moving)
        assertTrue(played(reduced = true).all { it == 1f })
    }
}
