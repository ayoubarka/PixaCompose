package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.theme.PixaTheme

/**
 * A container for a group of content, and the tile of a bento layout. With [onClick] set the
 * whole card is tappable and takes the style's press effect.
 */
@Composable
public fun PixaCard(
    modifier: Modifier = Modifier,
    /** Fill of the card. An app can pass its own color to make colored tiles. */
    color: Color = PixaTheme.colors.card,
    contentColor: Color = PixaTheme.colors.cardForeground,
    contentPadding: PaddingValues = PaddingValues(PixaTheme.spacing.lg),
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val inner: @Composable BoxScope.() -> Unit = {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(PixaTheme.spacing.sm),
            content = content,
        )
    }
    val border = containerBorder()
    val shadow = PixaTheme.decoration.containerShadow
    if (onClick != null) {
        PixaSurface(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            role = Role.Button,
            color = color,
            contentColor = contentColor,
            border = border,
            shadow = shadow,
            content = inner,
        )
    } else {
        PixaSurface(
            modifier = modifier,
            color = color,
            contentColor = contentColor,
            border = border,
            shadow = shadow,
            content = inner,
        )
    }
}
