package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaBorder
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.ProvideContentStyle
import com.pixamob.pixacompose.theme.PixaTheme

/** As wide on every tile, so the picture does not move when one is selected. */
private val OptionBorder = 2.dp

/**
 * One of many small pictures with a short caption, for a grid three to five across: shapes,
 * patterns, frames, layouts. Selection is the outline alone, so nothing covers the picture.
 * [PixaOptionTile] is for a few choices told by words, [PixaPictureTile] for a large question.
 *
 * ```
 * PixaPictureOption(selected, onClick, Modifier.weight(1f), picture = { Preview(option) }) {
 *     PixaText(option.name, maxLines = 1)
 * }
 * ```
 */
@Composable
public fun PixaPictureOption(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = PixaTheme.colors.card,
    contentColor: Color = PixaTheme.colors.cardForeground,
    selectedColor: Color = PixaTheme.colors.foreground,
    minHeight: Dp = 104.dp,
    picture: @Composable () -> Unit,
    label: @Composable () -> Unit,
) {
    PixaSurface(
        selected = selected,
        onClick = onClick,
        modifier = modifier.heightIn(min = minHeight),
        enabled = enabled,
        role = Role.RadioButton,
        color = color,
        contentColor = contentColor,
        shape = PixaTheme.shapes.lg,
        border = PixaBorder(OptionBorder, if (selected) selectedColor else PixaTheme.colors.border),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = PixaTheme.spacing.xs, vertical = PixaTheme.spacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(PixaTheme.spacing.xs),
        ) {
            Box { picture() }
            ProvideContentStyle(contentColor, PixaTheme.typography.caption) { label() }
        }
    }
}
