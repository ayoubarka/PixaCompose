package com.pixamob.pixacompose.showcase

import androidx.compose.runtime.Composable
import com.pixamob.pixacompose.components.PixaExpandableText
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme

internal const val LongNote = "Ate half of breakfast and left the rest, then drank a lot of water after the walk. " +
    "Slept most of the afternoon, but was playful again by the evening and finished dinner. Call the vet if it happens again."

/** Pieces of a dated history list. */
@Composable
fun HistorySection() {
    PixaText("Expandable text", style = PixaTheme.typography.h3)
    // "More" shows only under the text that does not fit.
    PixaExpandableText(LongNote, moreLabel = "More", lessLabel = "Less")
    PixaExpandableText("A short note fits, so it has no button.", moreLabel = "More", lessLabel = "Less")
}
