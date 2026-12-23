package com.pixamob.pixacompose.components

import com.pixamob.pixacompose.theme.pixaContentOn
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.theme.PixaTheme

/**
 * @param contentDescription what the box checks, for screen readers, such as a task's title,
 * when no text next to it is read with it.
 * @param size the drawn box; the touch target stays at least 48 dp.
 * @param shape `PixaTheme.shapes.full` makes a round tick, as on task lists.
 * @param color fill of the checked box.
 */
@Composable
public fun PixaCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
    size: Dp = 20.dp,
    shape: Shape = PixaTheme.shapes.sm,
    color: Color = PixaTheme.colors.primary,
    contentColor: Color = if (color == PixaTheme.colors.primary) PixaTheme.colors.primaryForeground else color.pixaContentOn(),
) {
    val colors = PixaTheme.colors
    val mark by animateFloatAsState(if (checked) 1f else 0f, PixaTheme.motion.state.spec())
    PixaSurface(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier.size(size).then(
            if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier,
        ),
        enabled = enabled,
        role = Role.Checkbox,
        color = if (checked) color else colors.background,
        contentColor = contentColor,
        shape = shape,
        border = if (checked) filledBorder() ?: outlinedBorder(color) else outlinedBorder(colors.input),
        contentAlignment = Alignment.Center,
    ) {
        PixaIcon(
            PixaIcons.Check,
            contentDescription = null,
            size = size * MarkShare,
            modifier = Modifier.graphicsLayer {
                alpha = mark.coerceIn(0f, 1f)
                scaleX = mark
                scaleY = mark
            },
        )
    }
}

/** The tick mark as a share of the box. */
private const val MarkShare = 0.7f
