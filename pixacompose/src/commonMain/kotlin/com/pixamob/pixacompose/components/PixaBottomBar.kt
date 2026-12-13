package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.ProvideContentStyle
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.theme.PixaTheme

/** Whether the bar's items ripple when touched. */
private val LocalRipple = staticCompositionLocalOf { true }

/**
 * The navigation bar at the bottom of a screen, holding three to five [PixaBottomBarItem]s. Its
 * background extends under the system navigation area while its items stay above it. [ripple]
 * spreads a circle from the touch on each item; turn it off to keep only the style's press effect.
 */
@Composable
public fun PixaBottomBar(
    modifier: Modifier = Modifier,
    ripple: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    PixaSurface(
        // Touches between the items stop here, for a bar laid over its screen.
        modifier = modifier.fillMaxWidth().pointerInput(Unit) {},
        color = PixaTheme.colors.background,
        contentColor = PixaTheme.colors.foreground,
        shape = RectangleShape,
    ) {
        Column(
            Modifier.windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
            ),
        ) {
            PixaSeparator()
            Row(
                modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = PixaTheme.spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CompositionLocalProvider(LocalRipple provides ripple) { content() }
            }
        }
    }
}

/** One destination in a [PixaBottomBar]. Items share the bar's width equally. */
@Composable
public fun RowScope.PixaBottomBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: (@Composable () -> Unit)? = null,
    icon: @Composable () -> Unit,
) {
    val colors = PixaTheme.colors
    val spacing = PixaTheme.spacing
    val labelColor = if (selected) colors.foreground else colors.mutedForeground
    PixaSurface(
        selected = selected,
        onClick = onClick,
        modifier = modifier.weight(1f).fillMaxHeight(),
        enabled = enabled,
        role = Role.Tab,
        color = Color.Transparent,
        contentColor = labelColor,
        shape = PixaTheme.shapes.md,
        contentAlignment = Alignment.Center,
        ripple = LocalRipple.current,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            // The selected destination is marked by a pill behind its icon.
            PixaSurface(
                color = if (selected) colors.secondary else Color.Transparent,
                contentColor = if (selected) colors.secondaryForeground else colors.mutedForeground,
                shape = PixaTheme.shapes.full,
                border = if (selected) filledBorder() else null,
            ) {
                Box(Modifier.padding(horizontal = spacing.lg, vertical = spacing.xs)) { icon() }
            }
            if (label != null) {
                ProvideContentStyle(labelColor, PixaTheme.typography.caption) { label() }
            }
        }
    }
}
