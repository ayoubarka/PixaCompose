package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.components.PixaCard
import com.pixamob.pixacompose.components.PixaExpandableText
import com.pixamob.pixacompose.components.PixaIconTile
import com.pixamob.pixacompose.components.PixaIconTileSize
import com.pixamob.pixacompose.components.PixaTimelineRow
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme
import com.pixamob.pixacompose.theme.category

internal const val LongNote = "Ate half of breakfast and left the rest, then drank a lot of water after the walk. " +
    "Slept most of the afternoon, but was playful again by the evening and finished dinner. Call the vet if it happens again."

/** Pieces of a dated history list. */
@Composable
fun HistorySection() {
    PixaText("Expandable text", style = PixaTheme.typography.h3)
    // "More" shows only under the text that does not fit.
    PixaExpandableText(LongNote, moreLabel = "More", lessLabel = "Less")
    PixaExpandableText("A short note fits, so it has no button.", moreLabel = "More", lessLabel = "Less")

    PixaText("Timeline in a lazy list", style = PixaTheme.typography.h3)
    PixaCard(Modifier.fillMaxWidth()) {
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 480.dp)) {
            history.forEach { (month, entries) ->
                item(key = month) { PixaText(month, Modifier.padding(vertical = 8.dp), style = PixaTheme.typography.label) }
                itemsIndexed(entries, key = { _, entry -> entry.day }) { index, entry ->
                    HistoryRow(entry, first = index == 0, last = index == entries.lastIndex)
                }
            }
        }
    }
}

private class HistoryEntry(val day: String, val value: String, val note: String? = null)

/** The line breaks between months. */
private val history = listOf(
    "December" to listOf(
        HistoryEntry("12 Dec", "12.4 kg"),
        HistoryEntry("5 Dec", "12.3 kg", LongNote),
        HistoryEntry("1 Dec", "12.3 kg"),
    ),
    "November" to listOf(HistoryEntry("28 Nov", "12.1 kg", "After the walk."), HistoryEntry("14 Nov", "12.0 kg")),
)

@Composable
private fun HistoryRow(entry: HistoryEntry, first: Boolean, last: Boolean) {
    val accent = PixaTheme.colors.category(1)
    PixaTimelineRow(
        first = first,
        last = last,
        node = { PixaIconTile(color = accent, size = PixaIconTileSize.Sm) { PixaIcon(PixaIcons.Check, contentDescription = null) } },
        modifier = Modifier.heightIn(min = 64.dp),
        color = accent.copy(alpha = 0.35f),
    ) {
        Column(Modifier.padding(vertical = 8.dp)) {
            Row {
                PixaText(entry.day, Modifier.weight(1f), style = PixaTheme.typography.label)
                PixaText(entry.value)
            }
            entry.note?.let {
                PixaExpandableText(it, "More", "Less", style = PixaTheme.typography.bodySmall, color = PixaTheme.colors.mutedForeground)
            }
        }
    }
}
