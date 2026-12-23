package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.primitives.ProvideContentStyle
import com.pixamob.pixacompose.theme.PixaTheme

/**
 * [PixaSearchSelect] for several values: the sheet stays open while options are ticked, until
 * its Done button, and the chosen ones show as chips under the field. A tap on a chip takes it
 * away. The caller keeps the selection; [onToggle] adds or removes one value.
 *
 * The other parameters are those of [PixaSearchSelect].
 */
@Composable
public fun <T : Any> PixaMultiSearchSelect(
    options: List<T>,
    selected: Set<T>,
    onToggle: (T) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    title: String,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    rank: (T) -> Int = { 0 },
    pinned: (T) -> Boolean = { false },
    columns: Int = 2,
    labels: PixaSearchSelectLabels = PixaSearchSelectLabels.English,
    picture: (@Composable BoxScope.(T?) -> Unit)? = null,
) {
    val spacing = PixaTheme.spacing
    Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
        SelectField(onClick = { onExpandedChange(!expanded) }, enabled = enabled) {
            PickedValue(null, labels.placeholder, picture?.let { draw -> { draw(null) } })
        }
        if (selected.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                options.filter { it in selected }.forEach { option ->
                    ValueChip(label(option), labels.remove, { onToggle(option) }, enabled, picture?.let { draw -> { draw(option) } })
                }
            }
        }
    }
    SearchSheet(
        visible = expanded,
        onDismissRequest = { onExpandedChange(false) },
        title = title,
        options = options,
        label = label,
        isSelected = { it in selected },
        onPick = onToggle,
        role = Role.Checkbox,
        rank = rank,
        pinned = pinned,
        columns = columns,
        labels = labels,
        picture = picture,
    ) {
        PixaButton(onClick = { onExpandedChange(false) }, modifier = Modifier.fillMaxWidth()) { PixaText(labels.done) }
    }
}

/** One chosen value under the field; the whole chip is the button that removes it. */
@Composable
private fun ValueChip(name: String, removeLabel: String, onRemove: () -> Unit, enabled: Boolean, picture: (@Composable BoxScope.() -> Unit)?) {
    val colors = PixaTheme.colors
    val spacing = PixaTheme.spacing
    PixaSurface(
        onClick = onRemove,
        enabled = enabled,
        role = Role.Button,
        color = colors.secondary,
        contentColor = colors.secondaryForeground,
        shape = PixaTheme.shapes.full,
        border = filledBorder(),
        contentAlignment = Alignment.Center,
    ) {
        ProvideContentStyle(colors.secondaryForeground, PixaTheme.typography.label) {
            Row(
                Modifier.heightIn(min = 36.dp).padding(start = if (picture != null) spacing.xs else spacing.md, end = spacing.md),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (picture != null) OptionPicture(selected = true, size = 28.dp, shape = PixaTheme.shapes.full, content = picture)
                PixaText(name, Modifier.weight(1f, fill = false), maxLines = 1, overflow = TextOverflow.Ellipsis)
                PixaIcon(PixaIcons.Close, contentDescription = removeLabel, size = 12.dp)
            }
        }
    }
}
