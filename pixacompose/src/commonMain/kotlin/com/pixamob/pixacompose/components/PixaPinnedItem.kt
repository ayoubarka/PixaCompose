package com.pixamob.pixacompose.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.theme.PixaTheme

/** Where a [PixaPinnedItem] is; made by [rememberPixaPinnedItemState]. */
@Stable
public class PixaPinnedItemState internal constructor(private val list: LazyListState, internal val key: Any, internal val top: Int) {
    internal var height by mutableIntStateOf(0)

    /** Its own place in the list, from the list's top edge. */
    private val place: Int
        get() {
            val info = list.layoutInfo
            val item = info.visibleItemsInfo.firstOrNull { it.key == key }
            return when {
                item != null -> item.offset - info.viewportStartOffset
                // Not reached yet, or already scrolled past.
                list.firstVisibleItemIndex == 0 -> info.viewportSize.height
                else -> Int.MIN_VALUE
            }
        }

    internal val y: Int get() = place.coerceAtLeast(top)

    /** True while the list has scrolled past its place and it stays at the top. */
    public val isPinned: Boolean by derivedStateOf { place < top }
}

/** For a [PixaPinnedItem] that stops [top] under the top edge of [list], such as under a status bar. [key] is its key in the list. */
@Composable
public fun rememberPixaPinnedItemState(list: LazyListState, key: Any, top: Dp = 0.dp): PixaPinnedItemState {
    val stop = with(LocalDensity.current) { top.roundToPx() }
    return remember(list, key, stop) { PixaPinnedItemState(list, key, stop) }
}

/** The room a [PixaPinnedItem] takes in its list. */
public fun LazyListScope.pixaPinnedItem(state: PixaPinnedItemState) {
    item(key = state.key) { Spacer(Modifier.fillMaxWidth().height(with(LocalDensity.current) { state.height.toDp() })) }
}

/**
 * A row of a list that scrolls with it and then stays at the top, on the page's [color] with a
 * thin line under it. Unlike a sticky header it is drawn over the list and never leaves the
 * composition, so a text field in it keeps its focus, text and cursor however far the list goes.
 *
 * Put it in the same box as the list and before it, so its height is known when the list is laid
 * out; raise it with `zIndex`. In the list, [pixaPinnedItem] keeps its room.
 *
 * ```
 * val search = rememberPixaPinnedItemState(list, "search")
 * Box {
 *     PixaPinnedItem(search, Modifier.zIndex(1f)) { PixaSearchField(query, onQuery) }
 *     LazyColumn(state = list) {
 *         item { Header() }
 *         pixaPinnedItem(search)
 *         items(rows) { Row(it) }
 *     }
 * }
 * ```
 */
@Composable
public fun PixaPinnedItem(state: PixaPinnedItemState, modifier: Modifier = Modifier, color: Color = PixaTheme.colors.background, content: @Composable () -> Unit) {
    Box(
        modifier
            .layout { measurable, constraints ->
                val row = measurable.measure(constraints.copy(minHeight = 0))
                state.height = row.height
                layout(row.width, row.height) { row.place(0, state.y) }
            }
            .then(if (state.isPinned) Modifier.background(color) else Modifier),
    ) {
        content()
        if (state.isPinned) PixaSeparator(Modifier.align(Alignment.BottomCenter))
    }
}
