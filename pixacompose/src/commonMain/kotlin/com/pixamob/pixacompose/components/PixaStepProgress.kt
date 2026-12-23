package com.pixamob.pixacompose.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.theme.PixaTheme

/** How much of its color a step not reached yet keeps. */
private const val AheadAlpha = 0.2f

/**
 * How far along a short flow is, as equal thin bars: those reached are full, the rest faint. It
 * takes one [color], so it sits on any background; [PixaStepper] is the numbered form.
 *
 * @param current zero-based index of the step on screen.
 * @param contentDescription where the reader is, such as "Step 2 of 4".
 */
@Composable
public fun PixaStepProgress(
    steps: Int,
    current: Int,
    modifier: Modifier = Modifier,
    color: Color = PixaTheme.colors.primary,
    thickness: Dp = 5.dp,
    contentDescription: String? = null,
) {
    val described = if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier
    Row(
        modifier = modifier
            .fillMaxWidth()
            .progressSemantics((current + 1).coerceIn(0, steps).toFloat(), 0f..steps.coerceAtLeast(1).toFloat(), steps = (steps - 1).coerceAtLeast(0))
            .then(described),
        horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.xs),
    ) {
        repeat(steps) { index ->
            val fill by animateColorAsState(if (index <= current) color else color.copy(alpha = color.alpha * AheadAlpha), PixaTheme.motion.state.spec())
            Box(Modifier.weight(1f).height(thickness).background(fill, PixaTheme.shapes.full))
        }
    }
}
