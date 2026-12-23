package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import com.pixamob.pixacompose.theme.pixaContentOn
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.ProvideContentStyle
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.theme.PixaTheme

/**
 * A pill that is on or off: a filter, a category, a day in a date strip. The caller owns the
 * selection, so the same chip works for choosing one or several.
 *
 * @param color an accent for a category chip: selected it fills the chip, with content in
 * [pixaContentOn]; unselected the chip takes a soft fill of it. Unspecified keeps the primary
 * and secondary colours. [unselectedColor] is a plain fill for the unselected ones instead, with
 * the style's card outline, such as white chips on a grey page.
 */
@Composable
public fun PixaChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = Color.Unspecified,
    unselectedColor: Color = Color.Unspecified,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = PixaTheme.colors
    val accent = color.isSpecified
    val plain = unselectedColor.isSpecified
    val fill = when {
        !selected && plain -> unselectedColor
        !accent -> if (selected) colors.primary else colors.secondary
        selected -> color
        else -> tintFill(color)
    }
    val contentColor = when {
        !selected && plain -> unselectedColor.pixaContentOn()
        !accent -> if (selected) colors.primaryForeground else colors.secondaryForeground
        selected -> color.pixaContentOn()
        else -> colors.cardForeground
    }
    PixaSurface(
        selected = selected,
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 32.dp),
        enabled = enabled,
        color = fill,
        contentColor = contentColor,
        shape = PixaTheme.shapes.full,
        border = if (plain && !selected) containerBorder() else filledBorder(),
        contentAlignment = Alignment.Center,
    ) {
        ProvideContentStyle(contentColor, PixaTheme.typography.label) {
            Row(
                modifier = Modifier.padding(horizontal = PixaTheme.spacing.md, vertical = PixaTheme.spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}
