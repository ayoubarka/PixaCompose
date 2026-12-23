package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme

/** An option with its name and the form of the name that is searched and sorted on. */
internal class NamedOption<T>(val index: Int, val option: T, val name: String, val rank: Int) {
    val key: String = name.searchKey()
}

/** By rank, then by name without case or accents. */
internal fun <T> List<NamedOption<T>>.inOrder(): List<NamedOption<T>> = sortedWith(compareBy({ it.rank }, { it.key }))

/** The options whose name holds [query], plus the [pinned] ones, which stay whatever is typed. */
internal fun <T> List<NamedOption<T>>.matching(query: String, pinned: (T) -> Boolean): List<NamedOption<T>> {
    val needle = query.searchKey()
    return if (needle.isEmpty()) this else filter { needle in it.key || pinned(it.option) }
}

/** The sheet of [PixaSearchSelect] and [PixaMultiSearchSelect]: a search field over a grid of options. */
@Composable
internal fun <T> SearchSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    options: List<T>,
    label: @Composable (T) -> String,
    isSelected: (T) -> Boolean,
    onPick: (T) -> Unit,
    role: Role,
    rank: (T) -> Int,
    pinned: (T) -> Boolean,
    columns: Int,
    labels: PixaSearchSelectLabels,
    picture: (@Composable BoxScope.(T) -> Unit)?,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
) {
    PixaSheet(visible = visible, onDismissRequest = onDismissRequest) {
        // Inside the sheet, so a closed picker does not name and sort its options.
        val named = options.mapIndexed { index, option -> NamedOption(index, option, label(option), rank(option)) }.inOrder()
        var query by remember { mutableStateOf("") }
        PixaText(title, Modifier.semantics { heading() }, style = PixaTheme.typography.h3)
        PixaSearchField(query, { query = it }, Modifier.fillMaxWidth(), placeholder = labels.search, clearLabel = labels.clear)
        val shown = named.matching(query, pinned)
        if (shown.isEmpty()) {
            PixaText(labels.noResults, style = PixaTheme.typography.bodySmall, color = PixaTheme.colors.mutedForeground)
        }
        val gap = Arrangement.spacedBy(PixaTheme.spacing.sm)
        LazyVerticalGrid(
            GridCells.Fixed(columns),
            // Gives way to the footer when the keyboard leaves little room.
            Modifier.weight(1f, fill = false).heightIn(max = 420.dp),
            // The grid clips at its ends; leaves room for a focus ring and a hard shadow.
            contentPadding = PaddingValues(top = PixaTheme.spacing.xs, bottom = PixaTheme.spacing.sm),
            horizontalArrangement = gap,
            verticalArrangement = gap,
        ) {
            items(shown, key = { it.index }) { item ->
                PixaOptionTile(
                    selected = isSelected(item.option),
                    onClick = { onPick(item.option) },
                    modifier = Modifier.fillMaxWidth(),
                    role = role,
                    picture = picture?.let { draw -> { draw(item.option) } },
                ) { PixaText(item.name, maxLines = 2, overflow = TextOverflow.Ellipsis) }
            }
        }
        footer?.invoke(this)
    }
}

private val Unaccented: Map<Char, String> = buildMap {
    fun put(letters: String, plain: String) = letters.forEach { put(it, plain) }
    put("áàâäãåā", "a"); put("éèêëēę", "e"); put("íìîïī", "i"); put("óòôöõøō", "o"); put("úùûüū", "u")
    put("ñń", "n"); put("çć", "c"); put("ýÿ", "y"); put("šś", "s"); put("žźż", "z"); put("ł", "l")
    put("œ", "oe"); put("æ", "ae"); put("ß", "ss"); put("-", " "); put("'’", " ")
}

/** Lower case without accents, so "pastor aleman" finds "Pastor alemán". */
internal fun String.searchKey(): String =
    buildString { this@searchKey.lowercase().forEach { append(Unaccented[it] ?: it) } }.trim()
