package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.scene.ComposeScenePointer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.use
import com.pixamob.pixacompose.media.PixaZoomState
import com.pixamob.pixacompose.media.PixaZoomable
import com.pixamob.pixacompose.styles.PixaStyles
import com.pixamob.pixacompose.theme.PixaTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Fingers on a zoomable page of a pager. */
@OptIn(ExperimentalComposeUiApi::class, InternalComposeUiApi::class)
class ZoomTest {
    private class Fingers(val scene: ImageComposeScene) {
        private var time = 0L

        fun frames(count: Int = 1) = repeat(count) { time += 16_000_000; scene.render(nanoTime = time) }

        fun send(type: PointerEventType, vararg at: Pair<Offset, Boolean>) {
            scene.sendPointerEvent(
                type,
                at.mapIndexed { index, (place, down) -> ComposeScenePointer(PointerId(index.toLong()), place, down, PointerType.Touch) },
                timeMillis = time / 1_000_000,
            )
            frames()
        }

        fun drag(from: Offset, to: Offset) {
            send(PointerEventType.Press, from to true)
            repeat(10) { send(PointerEventType.Move, from + (to - from) * ((it + 1) / 10f) to true) }
            send(PointerEventType.Release, to to false)
            frames(60)
        }

        /** Two fingers either side of [centre], [from] and then [to] apart. */
        fun pinch(centre: Offset, from: Float, to: Float) {
            fun at(gap: Float) = Offset(gap / 2, 0f)
            send(PointerEventType.Press, centre - at(from) to true)
            send(PointerEventType.Press, centre - at(from) to true, centre + at(from) to true)
            repeat(10) { step -> at(from + (to - from) * (step + 1) / 10).let { send(PointerEventType.Move, centre - it to true, centre + it to true) } }
            send(PointerEventType.Release, centre - at(to) to false, centre + at(to) to true)
            send(PointerEventType.Release, centre - at(to) to false, centre + at(to) to false)
            frames(60)
        }

        fun tap(at: Offset) {
            send(PointerEventType.Press, at to true)
            send(PointerEventType.Release, at to false)
        }
    }

    private fun test(block: Fingers.(PixaZoomState, PagerState, () -> Int) -> Unit) {
        val zoom = PixaZoomState()
        val pager = PagerState { 2 }
        var taps = 0
        ImageComposeScene(400, 400, Density(1f)) {
            PixaTheme(PixaStyles.Minimal) {
                HorizontalPager(pager, Modifier.fillMaxSize()) { page ->
                    PixaZoomable(Modifier.fillMaxSize(), if (page == 0) zoom else PixaZoomState(), onTap = { taps++ }) {}
                }
            }
        }.use { scene -> Fingers(scene).apply { frames(3) }.block(zoom, pager) { taps } }
    }

    @Test
    fun aPinchZoomsAndADragMovesItWithinItsEdges() = test { zoom, pager, _ ->
        pinch(Offset(200f, 200f), 100f, 200f)
        assertEquals(2f, zoom.scale, 0.3f)
        drag(Offset(350f, 200f), Offset(20f, 200f))
        assertEquals(0, pager.currentPage)
        assertEquals(-200f * (zoom.scale - 1f), zoom.offset.x, 1f)
        pinch(Offset(200f, 200f), 300f, 50f)
        assertEquals(1f, zoom.scale)
        assertEquals(Offset.Zero, zoom.offset)
    }

    @Test
    fun aDoubleTapZoomsInWhereItWasAndOutAgain() = test { zoom, _, taps ->
        tap(Offset(300f, 200f)); frames(4); tap(Offset(300f, 200f)); frames(120)
        assertTrue(zoom.isZoomed)
        assertTrue(zoom.offset.x < 0f, "${zoom.offset}")
        tap(Offset(300f, 200f)); frames(4); tap(Offset(300f, 200f)); frames(120)
        assertFalse(zoom.isZoomed)
        assertEquals(0, taps())
    }

    @Test
    fun aDragOnAPictureThatIsNotZoomedTurnsThePage() = test { zoom, pager, _ ->
        drag(Offset(350f, 200f), Offset(20f, 200f))
        assertEquals(1, pager.currentPage)
        assertFalse(zoom.isZoomed)
    }
}
