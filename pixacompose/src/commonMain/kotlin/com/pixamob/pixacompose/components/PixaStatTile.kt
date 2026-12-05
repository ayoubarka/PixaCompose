package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.ProvideContentStyle
import com.pixamob.pixacompose.primitives.ProvideIconSize
import com.pixamob.pixacompose.theme.PixaTheme

public enum class PixaStatTileSize(internal val valueScale: Float) {
    /** The value in the style's h1. */
    Md(1f),

    /** A larger value, for the one number a dashboard leads with. */
    Lg(1.35f),
}

/** How much quieter the label and caption are than the tile's content color. */
private const val SecondaryAlpha = 0.7f

/**
 * A [PixaCard] showing one number: a small [label] (with an optional [icon] before it) over a
 * bold [value] with a small [unit] after it, and an optional [caption] under. Fills the height
 * it is given, so tiles in a [PixaBentoGrid] row line up; the caption stays at the bottom.
 *
 * ```
 * PixaStatTile(
 *     label = { PixaText("Volume") },
 *     value = { PixaText("12 450") },
 *     unit = { PixaText("kg") },
 * )
 * ```
 */
@Composable
public fun PixaStatTile(
    label: @Composable () -> Unit,
    value: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    unit: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    caption: (@Composable () -> Unit)? = null,
    color: Color = PixaTheme.colors.card,
    contentColor: Color = PixaTheme.colors.cardForeground,
    size: PixaStatTileSize = PixaStatTileSize.Md,
    onClick: (() -> Unit)? = null,
) {
    val type = PixaTheme.typography
    val quiet = contentColor.copy(alpha = contentColor.alpha * SecondaryAlpha)
    val h1 = type.h1
    val valueStyle: TextStyle = h1.copy(
        fontWeight = FontWeight.Bold,
        fontSize = h1.fontSize * size.valueScale,
        lineHeight = h1.lineHeight * size.valueScale,
    )
    PixaCard(modifier, color = color, contentColor = contentColor, onClick = onClick) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProvideContentStyle(quiet, type.caption) {
                if (icon != null) ProvideIconSize(16.dp) { icon() }
                label()
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.xs)) {
            // The unit stands on the number's baseline.
            Box(Modifier.alignByBaseline()) { ProvideContentStyle(contentColor, valueStyle) { value() } }
            if (unit != null) {
                Box(Modifier.alignByBaseline()) { ProvideContentStyle(quiet, type.bodySmall) { unit() } }
            }
        }
        if (caption != null) {
            Spacer(Modifier.weight(1f))
            ProvideContentStyle(quiet, type.caption) { caption() }
        }
    }
}
