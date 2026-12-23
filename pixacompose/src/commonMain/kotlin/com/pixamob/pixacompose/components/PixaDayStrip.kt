package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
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
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.number
import kotlinx.datetime.plus

/**
 * A row of day tiles that scrolls freely over [daysBefore] days before [today] and [daysAfter]
 * after it: the weekday over the date, up to three [dots] under it. The [selected] day sits on
 * [selectedColor] (a soft fill of [color] by default) with its text and outline in [color];
 * [today], when not selected, is outlined in [color]; other days sit on [tileColor], the card
 * colour, with the container outline.
 *
 * It opens with the selected day, or today when nothing is selected, centred on screen, and a
 * tap or a new [selected] glides that day to the centre. Clearing [selected] brings today back
 * to the centre. The ends fade out, so the row reads as one that goes on.
 *
 * @param onSelect called with the tapped day. An app that clears the choice on a second tap
 * passes null to [selected] itself.
 * @param selectedContentColor text on [selectedColor]; set it with a solid [selectedColor].
 * @param description what a screen reader says for a day; the full date by default.
 */
@Composable
public fun PixaDayStrip(
    selected: LocalDate?,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = remember { currentDate() },
    daysBefore: Int = 30,
    daysAfter: Int = 60,
    color: Color = Color.Unspecified,
    tileColor: Color = PixaTheme.colors.card,
    selectedColor: Color = Color.Unspecified,
    selectedContentColor: Color = Color.Unspecified,
    labels: PixaDateLabels = PixaDateLabels.English,
    dots: (LocalDate) -> List<Color> = { emptyList() },
    description: ((LocalDate) -> String)? = null,
    state: LazyListState = rememberLazyListState(daysBefore),
) {
    val days = remember(today, daysBefore, daysAfter) { (-daysBefore..daysAfter).map { today.plus(it, DateTimeUnit.DAY) } }
    val accent = color.takeOrElse { PixaTheme.colors.primary }
    val focus = selected ?: today
    // The first centring jumps; later ones glide.
    val placed = remember { booleanArrayOf(false) }
    val glide = !PixaTheme.reducedMotion
    LaunchedEffect(focus, days) {
        val index = days.indexOf(focus)
        if (index < 0) return@LaunchedEffect
        state.centreOn(index, animate = placed[0] && glide)
        placed[0] = true
    }
    val anyDots = days.any { dots(it).isNotEmpty() }

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    Brush.horizontalGradient(0f to Color.Transparent, EdgeFade to Color.Black, 1f - EdgeFade to Color.Black, 1f to Color.Transparent),
                    blendMode = BlendMode.DstIn,
                )
            },
        state = state,
        horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.sm),
        contentPadding = PaddingValues(horizontal = PixaTheme.spacing.lg, vertical = PixaTheme.spacing.xs),
    ) {
        items(days, key = { it.toEpochDays() }) { day ->
            DayTile(
                day = day,
                isSelected = day == selected,
                isToday = day == today,
                accent = accent,
                tileColor = tileColor,
                selectedColor = selectedColor,
                selectedContentColor = selectedContentColor,
                labels = labels,
                dots = if (anyDots) dots(day).take(MaxDots) else null,
                spoken = description?.invoke(day) ?: "${day.day} ${labels.months[day.month.number - 1]} ${day.year}",
                onClick = { onSelect(day) },
            )
        }
    }
}

@Composable
private fun DayTile(
    day: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    accent: Color,
    tileColor: Color,
    selectedColor: Color,
    selectedContentColor: Color,
    labels: PixaDateLabels,
    dots: List<Color>?,
    spoken: String,
    onClick: () -> Unit,
) {
    val colors = PixaTheme.colors
    val fill = if (isSelected) selectedColor.takeOrElse { tintFill(accent) } else tileColor
    val ink = if (isSelected) selectedContentColor.takeOrElse { tintContent(accent) } else colors.cardForeground
    PixaSurface(
        selected = isSelected,
        onClick = onClick,
        modifier = Modifier.width(TileWidth).semantics { contentDescription = spoken },
        role = Role.Tab,
        color = fill,
        contentColor = ink,
        shape = PixaTheme.shapes.tile,
        border = if (isSelected || isToday) selectedBorder(accent) else containerBorder(),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = PixaTheme.spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            PixaText(
                labels.weekdays[day.dayOfWeek.isoDayNumber - 1],
                style = PixaTheme.typography.caption,
                color = if (isSelected) ink else colors.mutedForeground,
            )
            PixaText(day.day.toString(), style = PixaTheme.typography.h3.copy(fontWeight = FontWeight.Bold), color = ink)
            if (dots != null) DayDots(dots)
        }
    }
}

/** Scrolls so item [index] sits in the middle of the row. */
private suspend fun LazyListState.centreOn(index: Int, animate: Boolean) {
    // Bring it into the layout first, so its size and offset are known.
    if (layoutInfo.visibleItemsInfo.none { it.index == index }) scrollToItem(index)
    val info = layoutInfo
    val item = info.visibleItemsInfo.firstOrNull { it.index == index } ?: return
    val middle = (info.viewportStartOffset + info.viewportEndOffset) / 2f
    val delta = item.offset + item.size / 2f - middle
    if (animate) animateScrollBy(delta) else scrollBy(delta)
}

private val TileWidth: Dp = 56.dp
private const val EdgeFade = 0.06f
