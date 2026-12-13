package com.pixamob.pixacompose.primitives

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import com.pixamob.pixacompose.theme.PixaTheme
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.max

/** How strongly the ripple shows at its peak, in the surface's content colour. */
private const val RippleAlpha = 0.12f

/** The ripple starts at this share of its full size, so a touch shows from the first frame. */
private const val StartFraction = 0.2f

/**
 * A circle in [color] that spreads from the touch and fades once the finger lifts. It is drawn
 * over the content, inside the surface's clip. [color] is read while drawing, so a surface that
 * changes colour on the tap keeps its ripple running.
 */
@Composable
internal fun rememberPixaRipple(color: Color): IndicationNodeFactory {
    val current by rememberUpdatedState(color)
    val motion = PixaTheme.motion
    // No bounce, whatever the style: a ripple only grows, then goes.
    return remember(motion) { PixaRipple({ current }, motion.state.exitSpec(), motion.state.exitSpec()) }
}

private class PixaRipple(
    private val color: () -> Color,
    private val spread: AnimationSpec<Float>,
    private val fade: AnimationSpec<Float>,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = RippleNode(interactionSource, color, spread, fade)

    // Remembered per surface, so identity is the right comparison.
    override fun equals(other: Any?): Boolean = this === other
    override fun hashCode(): Int = color.hashCode()
}

private class Wave(val press: PressInteraction.Press) {
    val size = Animatable(StartFraction)
    val alpha = Animatable(1f)
}

private class RippleNode(
    private val source: InteractionSource,
    private val color: () -> Color,
    private val spread: AnimationSpec<Float>,
    private val fade: AnimationSpec<Float>,
) : Modifier.Node(), DrawModifierNode {
    private val waves = mutableListOf<Wave>()

    override fun onAttach() {
        coroutineScope.launch {
            source.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> start(interaction)
                    is PressInteraction.Release -> end(interaction.press)
                    is PressInteraction.Cancel -> end(interaction.press)
                }
            }
        }
    }

    override fun onDetach() = waves.clear()

    private fun start(press: PressInteraction.Press) {
        val wave = Wave(press)
        waves += wave
        invalidateDraw()
        coroutineScope.launch { wave.size.animateTo(1f, spread) }
    }

    private fun end(press: PressInteraction.Press) {
        val wave = waves.firstOrNull { it.press === press } ?: return
        coroutineScope.launch {
            // It keeps spreading while it fades, so it never hides what the tap changed.
            wave.alpha.animateTo(0f, fade)
            waves -= wave
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        for (wave in waves) {
            val at = wave.press.pressPosition.takeIf { it != Offset.Unspecified } ?: center
            // Far enough to cover the corner furthest from the touch, also if the surface grows.
            val reach = hypot(max(at.x, size.width - at.x), max(at.y, size.height - at.y))
            drawCircle(color(), radius = reach * wave.size.value, center = at, alpha = RippleAlpha * wave.alpha.value.coerceIn(0f, 1f))
        }
    }
}
