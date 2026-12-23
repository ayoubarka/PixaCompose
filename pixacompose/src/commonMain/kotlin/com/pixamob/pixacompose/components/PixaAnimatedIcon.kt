package com.pixamob.pixacompose.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.LocalPixaContentColor
import com.pixamob.pixacompose.theme.PixaTheme

/**
 * An icon whose parts move once, when it appears and whenever [playKey] changes: a bell that
 * rings, a tick that writes itself. The app draws it; this keeps the time. With reduced motion
 * it is drawn once at its end.
 *
 * ```
 * PixaAnimatedIcon(playKey = done) { progress, color ->
 *     rotate(sin(progress * 6 * PI).toFloat() * 16f * (1 - progress)) { drawPath(bell, color) }
 * }
 * ```
 *
 * @param durationMillis the length of one play. The clock runs evenly; ease inside [draw].
 * @param delayMillis how long it rests at its first frame before playing.
 * @param contentDescription what the icon means; null when text beside it says so.
 * @param draw draws the icon at `progress`, 0 to 1. It must look finished at 1.
 */
@Composable
public fun PixaAnimatedIcon(
    modifier: Modifier = Modifier,
    playKey: Any? = Unit,
    size: Dp = 24.dp,
    color: Color = LocalPixaContentColor.current,
    durationMillis: Int = 1_000,
    delayMillis: Int = 0,
    contentDescription: String? = null,
    draw: DrawScope.(progress: Float, color: Color) -> Unit,
) {
    val still = PixaTheme.reducedMotion
    val clock = remember(playKey) { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(clock, still) {
        if (still) clock.snapTo(1f) else clock.animateTo(1f, tween(durationMillis, delayMillis, LinearEasing))
    }
    val described = if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier
    Canvas(modifier.size(size).then(described)) { draw(clock.value, color) }
}
