package com.pixamob.pixacompose.components

import com.pixamob.pixacompose.theme.pixaContentOn
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.ProvideContentStyle
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.theme.PixaTheme

/** [Soft]: a faint fill of the badge's colour with the text in that colour, for a status tag. */
public enum class PixaBadgeVariant { Primary, Secondary, Outline, Destructive, Soft }

/**
 * A small, non-interactive label: a status, a count, a tag. [color] gives [PixaBadgeVariant.Primary]
 * and [PixaBadgeVariant.Soft] an accent of the app's own, such as a status or category colour;
 * the text should still say the status, so colour is never the only cue.
 */
@Composable
public fun PixaBadge(
    modifier: Modifier = Modifier,
    variant: PixaBadgeVariant = PixaBadgeVariant.Primary,
    color: Color = Color.Unspecified,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = PixaTheme.colors
    val container: Color
    val contentColor: Color
    when (variant) {
        PixaBadgeVariant.Primary -> if (color.isSpecified) {
            container = color; contentColor = color.pixaContentOn()
        } else {
            container = colors.primary; contentColor = colors.primaryForeground
        }
        PixaBadgeVariant.Soft -> color.takeOrElse { colors.primary }.let { accent ->
            container = tintFill(accent); contentColor = tintContent(accent)
        }
        PixaBadgeVariant.Secondary -> { container = colors.secondary; contentColor = colors.secondaryForeground }
        PixaBadgeVariant.Destructive -> { container = colors.destructive; contentColor = colors.destructiveForeground }
        PixaBadgeVariant.Outline -> { container = Color.Transparent; contentColor = colors.foreground }
    }
    PixaSurface(
        modifier = modifier,
        color = container,
        contentColor = contentColor,
        shape = PixaTheme.shapes.full,
        border = if (variant == PixaBadgeVariant.Outline) outlinedBorder() else filledBorder(),
    ) {
        ProvideContentStyle(contentColor, PixaTheme.typography.caption.merge(fontWeight = PixaTheme.typography.label.fontWeight)) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}
