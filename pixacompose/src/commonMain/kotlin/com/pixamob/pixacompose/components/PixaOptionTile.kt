package com.pixamob.pixacompose.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaBorder
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.ProvideContentStyle
import com.pixamob.pixacompose.primitives.ProvideIconSize
import com.pixamob.pixacompose.theme.PixaTheme

/**
 * One choice in a form or a picker: a card with a small [picture] beside its label, or above it
 * when [stacked]. A selected card takes the primary colour on its outline and picture, and a
 * tick in the corner. Unlike [PixaActionTile], which starts something, it holds a value.
 *
 * @param role [Role.RadioButton] for one choice of many, [Role.Checkbox] when several can be on.
 */
@Composable
public fun PixaOptionTile(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    stacked: Boolean = false,
    role: Role = Role.RadioButton,
    picture: (@Composable BoxScope.() -> Unit)? = null,
    label: @Composable () -> Unit,
) {
    val colors = PixaTheme.colors
    val spacing = PixaTheme.spacing
    PixaSurface(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        role = role,
        color = colors.card,
        contentColor = colors.cardForeground,
        shape = PixaTheme.shapes.md,
        border = if (selected) selectedBorder(colors.primary) else containerBorder(),
        shadow = PixaTheme.decoration.controlShadow,
        // From the top, so pictures line up in a row where one label wraps.
        contentAlignment = if (stacked) Alignment.TopCenter else Alignment.CenterStart,
    ) {
        val style = PixaTheme.typography.label
        if (stacked) {
            Column(
                modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (picture != null) OptionPicture(selected, content = picture)
                ProvideContentStyle(colors.cardForeground, style.copy(textAlign = TextAlign.Center)) { label() }
            }
        } else {
            Row(
                // The end keeps clear of the tick.
                modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp)
                    .padding(start = spacing.sm, top = spacing.sm, bottom = spacing.sm, end = TickSize + spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (picture != null) OptionPicture(selected, content = picture)
                Box(Modifier.weight(1f)) { ProvideContentStyle(colors.cardForeground, style) { label() } }
            }
        }
        Tick(selected, Modifier.align(Alignment.TopEnd).padding(spacing.xs))
    }
}

/** The small square an option's picture sits on: the accent colour, or a soft primary when [selected]. */
@Composable
internal fun OptionPicture(
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    shape: Shape = PixaTheme.shapes.sm,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = PixaTheme.colors
    val spec = PixaTheme.motion.state
    val fill by animateColorAsState(if (selected) tintFill(colors.primary) else colors.accent, spec.spec())
    val ink by animateColorAsState(if (selected) tintContent(colors.primary) else colors.accentForeground, spec.spec())
    PixaSurface(
        modifier = modifier.size(size),
        color = fill,
        contentColor = ink,
        shape = shape,
        border = filledBorder(),
        contentAlignment = Alignment.Center,
    ) {
        ProvideContentStyle(ink, PixaTheme.typography.label) { ProvideIconSize(size * 0.6f) { content() } }
    }
}

/** The tick of a selected option. The card's own selected state tells screen readers. */
@Composable
private fun Tick(shown: Boolean, modifier: Modifier) {
    val colors = PixaTheme.colors
    val scale by animateFloatAsState(if (shown) 1f else 0f, PixaTheme.motion.state.spec())
    PixaSurface(
        modifier = modifier.size(TickSize).graphicsLayer { scaleX = scale; scaleY = scale; alpha = scale.coerceIn(0f, 1f) },
        color = colors.primary,
        contentColor = colors.primaryForeground,
        shape = PixaTheme.shapes.full,
        border = PixaBorder(1.5.dp, colors.card),
        contentAlignment = Alignment.Center,
    ) { PixaIcon(PixaIcons.Check, contentDescription = null, size = 10.dp) }
}

private val TickSize = 18.dp
