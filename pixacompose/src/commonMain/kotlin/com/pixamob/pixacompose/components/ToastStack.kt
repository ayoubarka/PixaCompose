package com.pixamob.pixacompose.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.pixamob.pixacompose.theme.PixaTheme
import kotlin.math.roundToInt

private const val MaxVisibleToasts = 3

/** How much narrower each toast is than the one in front of it. */
private const val ScaleStep = 0.05f

/** The longest step one frame takes off a countdown, so time spent in the background is not counted. */
private const val MaxFrameMillis = 100f

private val MaxToastWidth = 420.dp

/** How many toasts are in front of [toast], counting one that is entering or leaving in part. */
private fun PixaToastState.depthOf(toast: PixaToastData): Float {
    var depth = 0f
    for (i in toasts.lastIndex downTo 0) {
        if (toasts[i] === toast) break
        depth += toasts[i].presence.value
    }
    return depth.coerceAtLeast(0f)
}

@Composable
internal fun ToastStack(host: ToastLayer.Host, modifier: Modifier) {
    val state = host.state
    if (state.toasts.isEmpty()) return
    val top = host.position == PixaToastPosition.Top
    var held by remember { mutableStateOf(false) }
    val expansion = animateFloatAsState(if (held) 1f else 0f, PixaTheme.motion.state.spec())
    // One more than fits, invisible, so it is laid out by the time it moves up.
    val shown = state.toasts.filterIndexed { i, _ -> newerThan(state, i) <= MaxVisibleToasts }
    val gap = PixaTheme.spacing.sm
    val peek = PixaTheme.spacing.md

    Layout(
        modifier = modifier
            .padding(top = if (top) host.offset else 0.dp, bottom = if (top) 0.dp else host.offset)
            .padding(PixaTheme.spacing.lg)
            .holdable { held = it },
        content = {
            shown.forEach { toast ->
                key(toast.id) {
                    val waiting = newerThan(state, state.toasts.indexOf(toast)) >= MaxVisibleToasts
                    ToastTimer(toast, paused = held || waiting, onGone = { state.remove(toast) })
                    // Text of a toast behind would show in the strip that peeks out.
                    ToastItem(toast) { lerp(1f - state.depthOf(toast), 1f, expansion.value).coerceIn(0f, 1f) }
                }
            }
        },
    ) { measurables, constraints ->
        val open = expansion.value.coerceIn(0f, 1f)
        val width = constraints.maxWidth.coerceAtMost(MaxToastWidth.roundToPx())
        val depths = shown.map { state.depthOf(it) }
        val natural = measurables.map { it.maxIntrinsicHeight(width) }

        // Collapsed, every toast is as tall as the front one; that height blends as the front changes.
        var weights = 0f
        var front = 0f
        shown.forEachIndexed { i, toast ->
            val weight = (toast.presence.value * (1f - depths[i])).coerceIn(0f, 1f)
            weights += weight
            front += weight * natural[i]
        }
        front = if (weights > 0f) front / weights else natural.last().toFloat()

        val placeables = measurables.mapIndexed { i, measurable ->
            val collapsed = lerp(natural[i].toFloat(), front, depths[i].coerceIn(0f, 1f))
            measurable.measure(Constraints.fixed(width, lerp(collapsed, natural[i].toFloat(), open).roundToInt()))
        }
        // Distance of each toast from the screen edge, the newest first.
        val distances = FloatArray(shown.size)
        var fanned = 0f
        for (i in shown.indices.reversed()) {
            distances[i] = lerp(peek.toPx() * depths[i].coerceAtMost(MaxVisibleToasts - 1f), fanned, open)
            fanned += (natural[i] + gap.toPx()) * shown[i].presence.value
        }
        fun fade(i: Int) = (MaxVisibleToasts - depths[i]).coerceIn(0f, 1f)
        val height = shown.indices
            .maxOf { if (fade(it) > 0f) distances[it] + placeables[it].height else 0f }
            .roundToInt()

        layout(width, height) {
            placeables.forEachIndexed { i, placeable ->
                val y = if (top) distances[i] else height - distances[i] - placeable.height
                placeable.placeWithLayer(0, y.roundToInt()) {
                    val presence = shown[i].presence.value
                    val scale = lerp(1f - ScaleStep * depths[i], 1f, open)
                    // Scaled toward the edge that peeks out, so the strip keeps its height.
                    transformOrigin = TransformOrigin(0.5f, if (top) 1f else 0f)
                    scaleX = scale
                    scaleY = scale
                    alpha = presence.coerceIn(0f, 1f) * fade(i)
                    translationY = (if (top) -1 else 1) * (1f - presence) * placeable.height / 2
                }
            }
        }
    }
}

/** How many toasts that are staying are in front of the one at [index]. */
private fun newerThan(state: PixaToastState, index: Int): Int =
    (index + 1..state.toasts.lastIndex).count { !state.toasts[it].leaving }

/**
 * Reports whether a finger is down on this or a mouse is over it. Touches stop here: a tap must
 * not reach the backdrop of a modal behind the toasts, which would close it.
 */
private fun Modifier.holdable(onHeldChange: (Boolean) -> Unit): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            val pressed = event.changes.any { it.pressed }
            val hovered = event.type != PointerEventType.Exit && event.changes.any { it.type == PointerType.Mouse }
            onHeldChange(pressed || hovered)
            if (event.type != PointerEventType.Scroll) event.changes.forEach { it.consume() }
        }
    }
}

/** Brings [toast] in, runs its countdown down while not [paused], and takes it out at the end. */
@Composable
private fun ToastTimer(toast: PixaToastData, paused: Boolean, onGone: () -> Unit) {
    val motion = PixaTheme.motion.overlay
    LaunchedEffect(toast.leaving) {
        if (toast.leaving) {
            toast.presence.animateTo(0f, motion.exitSpec())
            onGone()
        } else {
            toast.presence.animateTo(1f, motion.spec())
        }
    }
    if (paused || toast.leaving || !toast.timed) return
    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        while (toast.remainingMillis > 0f) {
            withFrameNanos { now ->
                toast.remainingMillis -= ((now - last) / 1_000_000f).coerceAtMost(MaxFrameMillis)
                last = now
            }
        }
        toast.leaving = true
    }
}
