package com.pixamob.pixacompose.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.LocalPixaContentColor
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.ProvideContentStyle
import com.pixamob.pixacompose.theme.PixaTheme
import kotlin.math.roundToInt

/** How much quieter unselected items are than the bar's content colour. */
private const val IdleAlpha = 0.7f

/**
 * A floating capsule of [PixaPillNavItem]s: the selected item grows into a pill with its label,
 * the others show their icon only. Unlike [PixaBottomBar] it does not span the screen or
 * handle insets: place it yourself, e.g. `Modifier.align(Alignment.BottomCenter)
 * .navigationBarsPadding().padding(16.dp)`. [color] lets an app give the bar its own fill,
 * such as a dark capsule on a light screen.
 */
@Composable
public fun PixaPillNavBar(
    modifier: Modifier = Modifier,
    color: Color = PixaTheme.colors.card,
    contentColor: Color = PixaTheme.colors.cardForeground,
    content: @Composable RowScope.() -> Unit,
) {
    PixaSurface(
        modifier = modifier,
        color = color,
        contentColor = contentColor,
        shape = PixaTheme.shapes.full,
        border = containerBorder(),
        shadow = PixaTheme.decoration.containerShadow,
    ) {
        Row(
            modifier = Modifier.padding(PixaTheme.spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/**
 * One destination in a [PixaPillNavBar]. The [label] is always composed, so screen readers name
 * the item, but it only shows while [selected].
 */
@Composable
public fun RowScope.PixaPillNavItem(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: @Composable () -> Unit,
    icon: @Composable () -> Unit,
) {
    val colors = PixaTheme.colors
    val spec = PixaTheme.motion.state
    val barInk = LocalPixaContentColor.current
    val idle = barInk.copy(alpha = barInk.alpha * IdleAlpha)
    val fill by animateColorAsState(if (selected) colors.primary else colors.primary.copy(alpha = 0f), spec.spec())
    val ink by animateColorAsState(if (selected) colors.primaryForeground else idle, spec.spec())
    val reveal by animateFloatAsState(if (selected) 1f else 0f, spec.spec())
    PixaSurface(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        role = Role.Tab,
        color = fill,
        contentColor = ink,
        shape = PixaTheme.shapes.full,
        border = if (selected) filledBorder() else null,
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp).padding(horizontal = PixaTheme.spacing.lg),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            icon()
            // The label slides out from behind the icon: its width grows with the reveal.
            Box(
                Modifier
                    .clipToBounds()
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity))
                        val width = (placeable.width * reveal.coerceIn(0f, 1f)).roundToInt()
                        layout(width, placeable.height) { placeable.placeRelative(0, 0) }
                    }
                    .graphicsLayer { alpha = reveal.coerceIn(0f, 1f) },
            ) {
                Box(Modifier.padding(start = PixaTheme.spacing.sm)) {
                    ProvideContentStyle(ink, PixaTheme.typography.label) { label() }
                }
            }
        }
    }
}
