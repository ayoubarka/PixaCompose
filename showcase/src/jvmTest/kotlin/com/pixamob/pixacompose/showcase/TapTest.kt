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
import com.pixamob.pixacompose.styles.PixaStyles
import com.pixamob.pixacompose.theme.PixaTheme
import kotlin.test.Test
import kotlin.test.assertEquals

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
}
