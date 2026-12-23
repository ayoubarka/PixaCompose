package com.pixamob.pixacompose.components

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.DisabledAlpha
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.theme.PixaTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private val TickGap = 12.dp
private val TickWidth = 2.dp
private val TickTop = 10.dp
private val LabelledTick = 40.dp
private val MiddleTick = 30.dp
private val SmallTick = 20.dp
private val NeedleWidth = 5.dp
private val NeedleTop = 2.dp
private val NeedleHeight = 52.dp
private val LabelTop = 58.dp

/** The share of the width over which ticks fade out toward each side. */
private const val FadeFraction = 0.22f

/** How strongly ticks without a label show. */
private const val SmallTickAlpha = 0.55f

/** Labels kept measured: more than fit on a wide screen at once. */
private const val LabelCache = 32

/**
 * Picks a number by dragging a ruler under a fixed needle: a weight, a height, a dose. It flings,
 * settles on a step and stops at the ends of [valueRange]. For a rough share of a whole, use
 * [PixaSlider]. Show the value itself above it, in the size the screen needs.
 *
 * ```
 * PixaRulerPicker(weight, { weight = it }, valueRange = 0.1..90.0, contentDescription = "Weight", valueText = { "$it kg" })
 * ```
 *
 * @param value snapped to the nearest step for display; [onValueChange] is not called for that.
 * @param onValueChange called once for each step passed, never twice in a row with the same value.
 * @param step the value between two ticks. The ends of [valueRange] snap inward to whole steps.
 * @param ticksPerLabel a tall tick with a [label] every this many, and a middle one halfway.
 * @param valueText what a screen reader says for a value, with its unit.
 */
@Composable
public fun PixaRulerPicker(
    value: Double,
    onValueChange: (Double) -> Unit,
    valueRange: ClosedFloatingPointRange<Double>,
    modifier: Modifier = Modifier,
    step: Double = 0.1,
    ticksPerLabel: Int = 10,
    enabled: Boolean = true,
    contentDescription: String? = null,
    label: (Double) -> String = { formatDecimal(it, 2) },
    valueText: (Double) -> String = label,
) {
    val scale = remember(valueRange.start, valueRange.endInclusive, step) { RulerScale.of(valueRange, step) }
    val index = scale.indexOf(value)
    // Where the needle stands, in steps. Another scale (kg to lb) starts from the new value at once.
    var position by remember(scale) { mutableFloatStateOf(index.toFloat()) }
    var moving by remember(scale) { mutableStateOf(false) }
    var settling by remember(scale) { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val onChange by rememberUpdatedState(onValueChange)
    val spec = PixaTheme.motion.state.spec<Float>()
    val still = PixaTheme.reducedMotion
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val gap = with(LocalDensity.current) { TickGap.toPx() }

    fun moveTo(next: Float) {
        val before = scale.nearest(position)
        position = scale.clamp(next)
        val now = scale.nearest(position)
        if (now != before) onChange(scale.valueAt(now))
    }

    fun settle(from: suspend () -> Unit = {}) {
        settling?.cancel()
        moving = true
        settling = scope.launch {
            from()
            animate(position, scale.nearest(position).toFloat(), animationSpec = spec) { at, _ -> moveTo(at) }
            moving = false
        }
    }

    /** A key or a screen reader: straight to the step, so repeats never wait for a glide. */
    fun jumpTo(target: Int): Boolean {
        val to = target.coerceIn(scale.first, scale.last)
        if (to == scale.nearest(position)) return false
        settling?.cancel()
        moving = false
        moveTo(to.toFloat())
        return true
    }

    // The caller set another value, or refused one: glide there without calling back.
    LaunchedEffect(scale, index, moving) {
        if (!moving && index != scale.nearest(position)) {
            animate(position, index.toFloat(), animationSpec = spec) { at, _ -> position = scale.clamp(at) }
        }
    }

    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val drag = rememberDraggableState { delta -> moveTo(position + (if (rtl) delta else -delta) / gap) }

    val colors = PixaTheme.colors
    val style = PixaTheme.typography.bodySmall
    val measurer = rememberTextMeasurer(LabelCache)
    val labelHeight = with(LocalDensity.current) { measurer.measure("0", style).size.height.toDp() }
    val spoken = valueText(scale.valueAt(index))

    PixaSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(LabelTop + labelHeight + PixaTheme.spacing.xs)
            .graphicsLayer { alpha = if (enabled) 1f else DisabledAlpha }
            .semantics(mergeDescendants = true) {
                if (contentDescription != null) this.contentDescription = contentDescription
                stateDescription = spoken
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = scale.valueAt(index).toFloat(),
                    range = scale.valueAt(scale.first).toFloat()..scale.valueAt(scale.last).toFloat(),
                    steps = (scale.last - scale.first - 1).coerceAtLeast(0),
                )
                if (enabled) setProgress { jumpTo(scale.indexOf(it.toDouble())) } else disabled()
            }
            .onKeyEvent { event ->
                val ahead = if (rtl) -1 else 1
                val steps = when (event.key) {
                    Key.DirectionRight -> ahead
                    Key.DirectionLeft -> -ahead
                    Key.DirectionUp -> 1
                    Key.DirectionDown -> -1
                    Key.PageUp -> ticksPerLabel
                    Key.PageDown -> -ticksPerLabel
                    else -> 0
                }
                if (!enabled || steps == 0) return@onKeyEvent false
                if (event.type == KeyEventType.KeyDown) jumpTo(scale.nearest(position) + steps)
                true
            }
            .focusable(enabled, source)
            .draggable(
                state = drag,
                orientation = Orientation.Horizontal,
                enabled = enabled,
                // A touch on a gliding ruler stops it, as a list does.
                startDragImmediately = moving,
                onDragStarted = { settling?.cancel(); moving = true },
                onDragStopped = { pixels ->
                    val velocity = (if (rtl) pixels else -pixels) / gap
                    settle {
                        if (still) return@settle
                        AnimationState(position, velocity).animateDecay(exponentialDecay(absVelocityThreshold = 1f)) {
                            moveTo(this.value)
                            if (this.value != position) cancelAnimation()
                        }
                    }
                },
            ),
        color = Color.Transparent,
        contentColor = colors.foreground,
        shape = PixaTheme.shapes.md,
        focused = focused,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = size.width / 2
            val fade = size.width * FadeFraction
            for (tick in scale.visible(position, center / gap + 1)) {
                val away = (tick - position) * gap
                val x = center + if (rtl) -away else away
                val shown = (minOf(x, size.width - x) / fade).coerceIn(0f, 1f)
                if (shown == 0f) continue
                val labelled = tick % ticksPerLabel == 0
                val length = when {
                    labelled -> LabelledTick
                    ticksPerLabel % 2 == 0 && tick % (ticksPerLabel / 2) == 0 -> MiddleTick
                    else -> SmallTick
                }.toPx()
                val top = TickTop.toPx()
                drawLine(
                    color = if (labelled) colors.foreground else colors.mutedForeground.copy(alpha = SmallTickAlpha),
                    start = Offset(x, top),
                    end = Offset(x, top + length),
                    strokeWidth = TickWidth.toPx(),
                    cap = StrokeCap.Round,
                    alpha = shown,
                )
                if (labelled) {
                    val text = measurer.measure(label(scale.valueAt(tick)), style, maxLines = 1, softWrap = false)
                    drawText(text, colors.mutedForeground, Offset(x - text.size.width / 2f, LabelTop.toPx()), alpha = shown)
                }
            }
            val needle = NeedleWidth.toPx()
            drawRoundRect(
                color = colors.primary,
                topLeft = Offset(center - needle / 2, NeedleTop.toPx()),
                size = Size(needle, NeedleHeight.toPx()),
                cornerRadius = CornerRadius(needle / 2),
            )
        }
    }
}
