package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pixamob.pixacompose.theme.PixaTheme

/**
 * A row of equal [PixaOptionTile]s where one is picked: a value in a form with two to four
 * choices, such as units or a pet's sex. [PixaTabs] switches what a screen shows instead, and
 * [PixaSearchSelect] suits a long list. [selected] is null while nothing is chosen.
 *
 * The tiles share the height of the tallest, so do not use [PixaFitText] as the [label].
 *
 * ```
 * PixaOptionRow(units, unit, { unit = it }, picture = { PixaText(it.symbol) }) { PixaText(it.name) }
 * ```
 */
@Composable
public fun <T> PixaOptionRow(
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    picture: (@Composable BoxScope.(T) -> Unit)? = null,
    label: @Composable (T) -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.sm),
    ) {
        options.forEach { option ->
            PixaOptionTile(
                selected = option == selected,
                onClick = { onSelect(option) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                enabled = enabled,
                stacked = true,
                picture = picture?.let { draw -> { draw(option) } },
            ) { label(option) }
        }
    }
}
