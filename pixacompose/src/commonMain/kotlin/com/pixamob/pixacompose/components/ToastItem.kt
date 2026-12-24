package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.LocalPixaContentColor
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme

/** One toast of the stack. [contentAlpha] hides its text while it sits behind another. */
@Composable
internal fun ToastItem(toast: PixaToastData, contentAlpha: () -> Float) {
    val colors = PixaTheme.colors
    val destructive = toast.variant == PixaToastVariant.Destructive
    PixaSurface(
        color = if (destructive) colors.destructive else colors.card,
        contentColor = if (destructive) colors.destructiveForeground else colors.cardForeground,
        shape = PixaTheme.shapes.md,
        border = if (destructive) filledBorder() else outlinedBorder(),
        shadow = PixaTheme.decoration.containerShadow,
    ) {
        Column(
            modifier = Modifier
                .graphicsLayer { alpha = contentAlpha() }
                .fillMaxWidth()
                .padding(horizontal = PixaTheme.spacing.lg, vertical = PixaTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(PixaTheme.spacing.md),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (toast.variant == PixaToastVariant.Success) {
                    PixaSurface(
                        modifier = Modifier.size(24.dp),
                        color = colors.success,
                        contentColor = colors.successForeground,
                        shape = PixaTheme.shapes.full,
                        border = filledBorder(),
                        contentAlignment = Alignment.Center,
                    ) { PixaIcon(PixaIcons.Check, contentDescription = null, size = 14.dp) }
                }
                Column(verticalArrangement = Arrangement.spacedBy(PixaTheme.spacing.xs)) {
                    PixaText(toast.title, style = PixaTheme.typography.label)
                    if (toast.description != null) {
                        PixaText(
                            toast.description,
                            style = PixaTheme.typography.bodySmall,
                            color = if (destructive) colors.destructiveForeground else colors.mutedForeground,
                        )
                    }
                }
            }
            if (toast.timed) Countdown(toast)
        }
    }
}

/** The time [toast] has left, as a bar that empties toward its start. */
@Composable
private fun Countdown(toast: PixaToastData) {
    val content = LocalPixaContentColor.current
    val fill = when (toast.variant) {
        PixaToastVariant.Default -> PixaTheme.colors.primary
        PixaToastVariant.Success -> PixaTheme.colors.success
        PixaToastVariant.Destructive -> content
    }
    val shape = PixaTheme.shapes.full
    PixaSurface(
        modifier = Modifier.fillMaxWidth().height(4.dp),
        color = content.copy(alpha = 0.15f),
        shape = shape,
    ) {
        // Read while drawing, so a running countdown recomposes nothing.
        Box(
            Modifier.matchParentSize().drawBehind {
                val left = (toast.remainingMillis / toast.durationMillis.coerceAtLeast(1)).coerceIn(0f, 1f)
                val bar = Size(size.width * left, size.height)
                translate(left = if (layoutDirection == LayoutDirection.Rtl) size.width - bar.width else 0f) {
                    drawOutline(shape.createOutline(bar, layoutDirection, this), fill)
                }
            },
        )
    }
}
