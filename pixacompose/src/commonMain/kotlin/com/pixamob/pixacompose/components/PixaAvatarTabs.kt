package com.pixamob.pixacompose.components

import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaBorder
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.ProvideContentStyle
import com.pixamob.pixacompose.theme.PixaTheme

/** How far the row fades at a side that has more to scroll to. */
private val AvatarTabsFade = 20.dp

/** Tabs widen with large text up to this much, so names are not cut to two letters. */
private const val MaxTabGrowth = 1.4f

/**
 * One tab per profile, workspace or channel: an avatar over its name on a tile, the current one
 * on a solid tile with an outline. The "add" tile stays at the start while the tabs scroll
 * beside it, fading at a side with more behind it; the current tab is always brought into view.
 *
 * It takes its colours as parameters, so it also sits on a coloured panel. [PixaAvatarRow] is the
 * same choice without tiles.
 *
 * ```
 * PixaAvatarTabs(
 *     items = teams, selected = team, onSelect = { team = it }, key = { it.id },
 *     onAdd = onAddTeam, addLabel = { PixaText("Add") },
 *     badges = { if (it.shared) SharedBadge(Modifier.align(Alignment.TopStart)) },
 *     label = { PixaText(it.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
 * ) { team, current -> PixaAvatar(size = PixaAvatarSize.Md) { PixaText(team.initial) } }
 * ```
 *
 * @param key identifies an item across changes of the list, as in a lazy list.
 * @param avatarSize the square every avatar, and the add button's circle, is centred in.
 * @param tabWidth width of a tab; it grows with large text.
 * @param color tile of the tabs not selected, and of the add tile.
 * @param addColor circle behind the plus.
 * @param contentPadding space around the whole row; the tabs scroll under its end.
 * @param badges small marks over the avatar's corners, placed with `Modifier.align`.
 * @param avatar draws one item's avatar; `current` is true for the selected item.
 */
@Composable
public fun <T : Any> PixaAvatarTabs(
    items: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    key: (T) -> Any = { it },
    enabled: Boolean = true,
    onAdd: (() -> Unit)? = null,
    addLabel: @Composable () -> Unit = {},
    avatarSize: Dp = 44.dp,
    tabWidth: Dp = 68.dp,
    color: Color = PixaTheme.colors.secondary,
    contentColor: Color = PixaTheme.colors.secondaryForeground,
    selectedColor: Color = PixaTheme.colors.card,
    selectedContentColor: Color = PixaTheme.colors.cardForeground,
    selectedBorderColor: Color = PixaTheme.colors.primary,
    addColor: Color = PixaTheme.colors.card,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    state: LazyListState = rememberLazyListState(),
    badges: @Composable BoxScope.(item: T) -> Unit = {},
    label: @Composable (item: T) -> Unit,
    avatar: @Composable (item: T, current: Boolean) -> Unit,
) {
    val gap = PixaTheme.spacing.xs
    val width = tabWidth * LocalDensity.current.fontScale.coerceIn(1f, MaxTabGrowth)
    val index = items.indexOfFirst { selected != null && key(it) == key(selected) }
    // The first time jumps; later ones glide.
    val placed = remember { booleanArrayOf(false) }
    val glide = !PixaTheme.reducedMotion
    LaunchedEffect(index, items.size) {
        if (index >= 0) state.bringIntoView(index, animate = placed[0] && glide)
        placed[0] = true
    }
    Row(modifier.fillMaxWidth().padding(contentPadding), horizontalArrangement = Arrangement.spacedBy(gap)) {
        if (onAdd != null) {
            PixaSurface(onClick = onAdd, enabled = enabled, role = Role.Button, color = color, contentColor = contentColor, shape = PixaTheme.shapes.tile, border = filledBorder()) {
                TabCell(width - 8.dp, avatarSize, contentColor, addLabel) {
                    PixaSurface(Modifier.size(avatarSize - 4.dp), color = addColor, contentColor = selectedContentColor, shape = PixaTheme.shapes.full, border = filledBorder(), contentAlignment = Alignment.Center) {
                        PixaIcon(PixaIcons.Plus, contentDescription = null)
                    }
                }
            }
        }
        LazyRow(
            modifier = Modifier.weight(1f).fadeWhereMore(state).selectableGroup(),
            state = state,
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            items(items, key = { key(it).toString() }) { item ->
                val current = items.getOrNull(index) == item
                PixaSurface(
                    selected = current,
                    onClick = { onSelect(item) },
                    enabled = enabled,
                    role = Role.Tab,
                    color = if (current) selectedColor else color,
                    contentColor = if (current) selectedContentColor else contentColor,
                    shape = PixaTheme.shapes.tile,
                    border = if (current) PixaBorder(2.dp, selectedBorderColor) else filledBorder(),
                ) {
                    TabCell(width, avatarSize, if (current) selectedContentColor else contentColor, { label(item) }) {
                        avatar(item, current)
                        badges(item)
                    }
                }
            }
        }
    }
}

/** One avatar over its label; the add tile has the same build, so both are equally tall. */
@Composable
private fun TabCell(width: Dp, avatarSize: Dp, ink: Color, label: @Composable () -> Unit, avatar: @Composable BoxScope.() -> Unit) {
    Column(
        Modifier.width(width).padding(horizontal = PixaTheme.spacing.xs, vertical = PixaTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PixaTheme.spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(avatarSize), contentAlignment = Alignment.Center, content = avatar)
        val caption = PixaTheme.typography.caption
        ProvideContentStyle(ink, caption.copy(fontWeight = PixaTheme.typography.label.fontWeight, textAlign = TextAlign.Center)) { label() }
    }
}

/** Scrolls just far enough to show item [index] whole, clear of the fade. */
private suspend fun LazyListState.bringIntoView(index: Int, animate: Boolean) {
    if (layoutInfo.visibleItemsInfo.none { it.index == index }) {
        if (animate) animateScrollToItem(index) else scrollToItem(index)
    }
    val info = layoutInfo
    val item = info.visibleItemsInfo.firstOrNull { it.index == index } ?: return
    val clear = item.size / 2
    val before = info.viewportStartOffset + clear - item.offset
    val after = item.offset + item.size - (info.viewportEndOffset - clear)
    val by = if (before > 0) -before else if (after > 0) after else return
    if (animate) animateScrollBy(by.toFloat()) else scrollBy(by.toFloat())
}

/** Fades the row out at each side that can still scroll. */
private fun Modifier.fadeWhereMore(state: LazyListState): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val fade = (AvatarTabsFade.toPx() / size.width).coerceAtMost(0.5f)
        val rtl = layoutDirection == LayoutDirection.Rtl
        val left = if (if (rtl) state.canScrollForward else state.canScrollBackward) Color.Transparent else Color.Black
        val right = if (if (rtl) state.canScrollBackward else state.canScrollForward) Color.Transparent else Color.Black
        drawRect(Brush.horizontalGradient(0f to left, fade to Color.Black, 1f - fade to Color.Black, 1f to right), blendMode = BlendMode.DstIn)
    }
