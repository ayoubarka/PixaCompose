package com.pixamob.pixacompose.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.LocalPixaContentColor
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.ProvideContentStyle
import com.pixamob.pixacompose.theme.PixaTheme
import com.pixamob.pixacompose.theme.pixaContentOn
import kotlin.math.roundToInt

/** How much quieter unselected items are than the bar's content colour. */
private const val IdleAlpha = 0.7f

/** The room beside an icon in a bar that shares its width with an action. */
private val FilledPadding = 10.dp

/** True in a bar that shares its width with an action, where items sit tighter. */
private val LocalFilled = staticCompositionLocalOf { false }

/** Whether the bar's items ripple when touched. */
private val LocalRipple = staticCompositionLocalOf { true }

/**
 * A floating capsule of [PixaPillNavItem]s: the selected item grows into a pill with its label,
 * the others show their icon only. It floats over the content, so place it yourself, e.g.
 * `Modifier.align(Alignment.BottomCenter).padding(16.dp)`, and leave room for it at the end of
 * what scrolls below. [insets] are kept clear around it, none by default; pass
 * `WindowInsets.navigationBars` to sit above the system navigation area. [color] lets an app give the bar its own fill,
 * such as a dark capsule on a light screen.
 *
 * With an [action], usually a [PixaFab], the bar fills the width it is given: the capsule takes
 * the room left beside the action and spreads its items over it. [ripple] spreads a circle from
 * the touch on each item; turn it off to keep only the style's press effect.
 */
@Composable
public fun PixaPillNavBar(
    modifier: Modifier = Modifier,
    color: Color = PixaTheme.colors.card,
    contentColor: Color = PixaTheme.colors.cardForeground,
    insets: WindowInsets = WindowInsets(0),
    ripple: Boolean = true,
    action: (@Composable () -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    // It floats over a screen: touches between the items stop here instead of reaching what is behind.
    val placed = modifier.windowInsetsPadding(insets).pointerInput(Unit) {}
    if (action == null) {
        Capsule(placed, color, contentColor, fill = false, ripple, content)
    } else {
        Row(
            placed.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Capsule(Modifier.weight(1f), color, contentColor, fill = true, ripple, content)
            action()
        }
    }
}

@Composable
private fun Capsule(modifier: Modifier, color: Color, contentColor: Color, fill: Boolean, ripple: Boolean, content: @Composable RowScope.() -> Unit) {
    PixaSurface(
        modifier = modifier,
        color = color,
        contentColor = contentColor,
        shape = PixaTheme.shapes.full,
        border = containerBorder(),
        shadow = PixaTheme.decoration.containerShadow,
    ) {
        Row(
            modifier = (if (fill) Modifier.fillMaxWidth() else Modifier).padding(PixaTheme.spacing.xs),
            horizontalArrangement = if (fill) Arrangement.SpaceBetween else Arrangement.spacedBy(PixaTheme.spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalFilled provides fill, LocalRipple provides ripple) { content() }
        }
    }
}

/**
 * One destination in a [PixaPillNavBar]. The [label] is always composed, so screen readers name
 * the item, but it only shows while [selected]; when the bar runs out of room it gets what the
 * icons leave, and is left out where it would be cut, such as on a small screen or in large text. [selectedColor] fills the selected pill, the
 * primary colour by default; [selectedContentColor] is its icon and label.
 */
@Composable
public fun RowScope.PixaPillNavItem(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selectedColor: Color = PixaTheme.colors.primary,
    selectedContentColor: Color = if (selectedColor == PixaTheme.colors.primary) PixaTheme.colors.primaryForeground else selectedColor.pixaContentOn(),
    label: @Composable () -> Unit,
    icon: @Composable () -> Unit,
) {
    val barInk = LocalPixaContentColor.current
    val idle = barInk.copy(alpha = barInk.alpha * IdleAlpha)
    // The colours switch at once, so the tapped item answers in the very next frame even when the
    // app is busy building the new screen; only the label slides.
    val fill = if (selected) selectedColor else Color.Transparent
    val ink = if (selected) selectedContentColor else idle
    val reveal by animateFloatAsState(if (selected) 1f else 0f, PixaTheme.motion.press.spec())
    PixaSurface(
        selected = selected,
        onClick = onClick,
        // Measured after the idle icons, so a long label yields to them.
        modifier = if (selected) modifier.weight(1f, fill = false) else modifier,
        enabled = enabled,
        role = Role.Tab,
        color = fill,
        contentColor = ink,
        shape = PixaTheme.shapes.full,
        border = if (selected) filledBorder() else null,
        contentAlignment = Alignment.Center,
        ripple = LocalRipple.current,
    ) {
        Row(
            // Beside an action the icons give a little width to the selected label.
            Modifier.defaultMinSize(minWidth = if (LocalFilled.current) 44.dp else 48.dp, minHeight = 48.dp).padding(horizontal = if (LocalFilled.current) FilledPadding else PixaTheme.spacing.lg),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            icon()
            // The label slides out from behind the icon: its width grows with the reveal.
            Box(
                Modifier
                    .clipToBounds()
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints.copy(minWidth = 0))
                        // The icon alone says more than the first letters of a label that is cut off.
                        val fits = measurable.maxIntrinsicWidth(placeable.height) <= constraints.maxWidth
                        val width = if (fits) (placeable.width * reveal.coerceIn(0f, 1f)).roundToInt() else 0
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
