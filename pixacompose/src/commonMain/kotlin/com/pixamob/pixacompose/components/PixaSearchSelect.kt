package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme

/** The words a [PixaSearchSelect] or [PixaMultiSearchSelect] shows or speaks. Pass your own for another language. */
@Immutable
public class PixaSearchSelectLabels(
    /** In the field while nothing is chosen. */
    public val placeholder: String,
    public val search: String,
    /** Spoken name of the search field's clear button. */
    public val clear: String,
    public val noResults: String,
    /** The button that closes a [PixaMultiSearchSelect]. */
    public val done: String,
    /** Spoken after a chosen value's name, on the chip that takes it away. */
    public val remove: String,
) {
    public companion object {
        public val English: PixaSearchSelectLabels =
            PixaSearchSelectLabels("Choose", "Search", "Clear search", "No results", "Done", "Remove")
    }
}

/**
 * A field that opens a sheet with a search field over a grid of [PixaOptionTile]s, for one
 * choice from a long list such as breeds or equipment. A tap chooses and closes. For a few
 * choices use [PixaOptionRow] or [PixaSelect]; for several values, [PixaMultiSearchSelect].
 *
 * Search ignores case and accents and matches any part of a name. Options are listed
 * alphabetically by [label], as the user reads it.
 *
 * @param title heading of the sheet.
 * @param rank options with a lower rank come first, alphabetical within a rank: -1 for "Mixed
 * breed" on top, 1 for "Other" at the end. Give each its position to keep the list's own order.
 * @param pinned options that stay in the results whatever is typed, such as "Other".
 * @param columns 1 suits long names.
 * @param picture a small picture for an option, usually a [PixaIcon][com.pixamob.pixacompose.primitives.PixaIcon];
 * called with null for the empty field.
 */
@Composable
public fun <T : Any> PixaSearchSelect(
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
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
    SelectField(onClick = { onExpandedChange(!expanded) }, modifier = modifier, enabled = enabled) {
        PickedValue(selected?.let { label(it) }, labels.placeholder, picture?.let { draw -> { draw(selected) } })
    }
    SearchSheet(
        visible = expanded,
        onDismissRequest = { onExpandedChange(false) },
        title = title,
        options = options,
        label = label,
        isSelected = { it == selected },
        onPick = { onSelect(it); onExpandedChange(false) },
        role = Role.RadioButton,
        rank = rank,
        pinned = pinned,
        columns = columns,
        labels = labels,
        picture = picture,
    )
}

/** What a search select's field shows: the picture and the [value], or the [placeholder]. */
@Composable
internal fun RowScope.PickedValue(value: String?, placeholder: String, picture: (@Composable BoxScope.() -> Unit)?) {
    if (picture != null) OptionPicture(selected = value != null, content = picture)
    PixaText(
        value ?: placeholder,
        Modifier.weight(1f),
        color = if (value != null) PixaTheme.colors.foreground else PixaTheme.colors.mutedForeground,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}
