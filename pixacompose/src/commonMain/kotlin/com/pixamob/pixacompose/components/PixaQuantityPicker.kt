package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme

/** What a screen reader says for the keys of [PixaQuantityPicker]. */
public data class PixaQuantityLabels(
    val decrease: String = "Decrease quantity",
    val increase: String = "Increase quantity",
    val remove: String = "Remove",
)

/**
 * A small whole number with a key on each side to lower and raise it, such as how many of an item
 * to buy. With [onRemove], the lower key shows [removeIcon] at [min] and calls it, for a list
 * whose last one can be taken off; without it the key is off there.
 *
 * ```
 * PixaQuantityPicker(quantity, { quantity = it }, max = 10)
 * ```
 */
@Composable
public fun PixaQuantityPicker(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 1,
    max: Int = 99,
    enabled: Boolean = true,
    onRemove: (() -> Unit)? = null,
    removeIcon: ImageVector = PixaIcons.Close,
    labels: PixaQuantityLabels = PixaQuantityLabels(),
) {
    val removes = onRemove != null && value <= min
    PixaSurface(
        modifier = modifier,
        color = PixaTheme.colors.card,
        contentColor = PixaTheme.colors.cardForeground,
        shape = PixaTheme.shapes.button,
        border = outlinedBorder(),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Key(if (removes) removeIcon else PixaIcons.Minus, if (removes) labels.remove else labels.decrease, enabled && (removes || value > min)) {
                if (removes) onRemove() else onValueChange(value - 1)
            }
            PixaText(
                "$value",
                Modifier.widthIn(min = 28.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = PixaTheme.typography.label,
                textAlign = TextAlign.Center,
            )
            Key(PixaIcons.Plus, labels.increase, enabled && value < max) { onValueChange(value + 1) }
        }
    }
}

@Composable
private fun Key(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    PixaSurface(
        onClick = onClick,
        modifier = Modifier.size(KeySize).semantics { contentDescription = label },
        enabled = enabled,
        color = Color.Transparent,
        contentColor = PixaTheme.colors.cardForeground,
        shape = PixaTheme.shapes.button,
        contentAlignment = Alignment.Center,
    ) { PixaIcon(icon, contentDescription = null, size = 18.dp) }
}

private val KeySize = 40.dp
