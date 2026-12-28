package com.pixamob.pixacompose.media

import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** How far a [PixaZoomable] is zoomed in, and where it has been moved to. */
@Stable
public class PixaZoomState(
    /** The most it can be zoomed in, as a multiple of its own size. */
    public val maxScale: Float = 5f,
) {
    public var scale: Float by mutableStateOf(1f)
        private set
    public var offset: Offset by mutableStateOf(Offset.Zero)
        private set
    internal var size: IntSize = IntSize.Zero

    public val isZoomed: Boolean get() = scale > 1f

    public fun reset() {
        scale = 1f
        offset = Offset.Zero
    }

    /** Zooms by [zoom] keeping the point under [at] where it is, then moves by [pan]. */
    internal fun transform(at: Offset, pan: Offset, zoom: Float) {
        val from = scale
        val to = (from * zoom).coerceIn(1f, maxScale)
        val centre = Offset(size.width / 2f, size.height / 2f)
        val moved = at - centre - (at - centre - offset) * (to / from) + pan
        scale = to
        offset = clamped(moved, to)
    }

    internal fun set(scale: Float, offset: Offset) {
        this.scale = scale
        this.offset = clamped(offset, scale)
    }

    /** No further than the edges of the zoomed content. */
    private fun clamped(offset: Offset, scale: Float): Offset {
        val room = size.toSize() * ((scale - 1f) / 2f)
        return Offset(offset.x.coerceIn(-room.width, room.width), offset.y.coerceIn(-room.height, room.height))
    }
}

@Composable
public fun rememberPixaZoomState(maxScale: Float = 5f): PixaZoomState = remember(maxScale) { PixaZoomState(maxScale) }

/** How far a double tap zooms in. */
private const val DoubleTapScale = 2.5f

/**
 * Content that can be zoomed by pinching or a double tap, and moved while zoomed in. While it is
 * not zoomed in, a drag with one finger is left to what holds it, so it can sit in a pager.
 */
@Composable
public fun PixaZoomable(
    modifier: Modifier = Modifier,
    state: PixaZoomState = rememberPixaZoomState(),
    onTap: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val scope = rememberCoroutineScope()
    val tap by rememberUpdatedState(onTap)
    val zooming = remember { arrayOfNulls<Job>(1) }
    Box(
        modifier
            .clipToBounds()
            .onSizeChanged { state.size = it }
            .pointerInput(state) {
                detectTapGestures(
                    onTap = { tap?.invoke() },
                    onDoubleTap = { at ->
                        val fromScale = state.scale
                        val fromOffset = state.offset
                        val to = if (state.isZoomed) 1f else DoubleTapScale.coerceAtMost(state.maxScale)
                        val centre = Offset(size.width / 2f, size.height / 2f)
                        val toOffset = (centre - at) * (to - 1f)
                        zooming[0] = scope.launch {
                            animate(0f, 1f) { part, _ ->
                                state.set(fromScale + (to - fromScale) * part, fromOffset + (toOffset - fromOffset) * part)
                            }
                        }
                    },
                )
            }
            .pointerInput(state) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var moved = Offset.Zero
                    var dragging = false
                    do {
                        val event = awaitPointerEvent()
                        val pinching = event.changes.count { it.pressed } > 1
                        if (pinching || state.isZoomed) {
                            val pan = event.calculatePan()
                            moved += pan
                            // A finger that only rests keeps its taps.
                            dragging = dragging || pinching || moved.getDistance() > viewConfiguration.touchSlop
                            if (dragging) {
                                zooming[0]?.cancel()
                                val centre = event.calculateCentroid(useCurrent = false)
                                // None while a finger is put down or lifted.
                                if (centre.isSpecified) state.transform(centre, pan, event.calculateZoom())
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.matchParentSize().graphicsLayer {
                scaleX = state.scale
                scaleY = state.scale
                translationX = state.offset.x
                translationY = state.offset.y
            },
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}
