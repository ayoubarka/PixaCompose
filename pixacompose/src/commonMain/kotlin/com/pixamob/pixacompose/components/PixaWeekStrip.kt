package com.pixamob.pixacompose.components

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber

/** How far a finger must travel sideways before a swipe changes the week. */
private val SwipeThreshold = 48.dp

/**
 * A week as a row of day pills, the weekday over the date. [marked] days are filled with the
 * primary colour (a workout done, a habit kept), [today] is outlined in the foreground colour,
 * and the [selected] day grows a little and is outlined in the ring colour. With [onSelect] the days can be tapped. With [onPrevious] and
 * [onNext], a swipe sideways changes the week; screen readers get them as actions.
 *
 * The caller owns which week is shown: pass its seven [days], usually Monday first.
 *
 * @param dots up to three small dots under a day's date, such as the colours of that day's
 * reminders. Every pill keeps the dot row's height once any day has a dot, so they line up.
 * @param fillSelected fills the [selected] day with the foreground colour (text in the
 * background colour) instead of growing and outlining it, a strong mark that reads in light
 * and dark themes.
 */
@Composable
public fun PixaWeekStrip(
    days: List<LocalDate>,
    today: LocalDate,
    modifier: Modifier = Modifier,
    marked: Set<LocalDate> = emptySet(),
    selected: LocalDate? = null,
    onSelect: ((LocalDate) -> Unit)? = null,
    labels: PixaDateLabels = PixaDateLabels.English,
    onPrevious: (() -> Unit)? = null,
    onNext: (() -> Unit)? = null,
    dots: (LocalDate) -> List<Color> = { emptyList() },
    fillSelected: Boolean = false,
) {
    val dotsByDay = days.associateWith { dots(it).take(MaxDots) }
    val anyDots = dotsByDay.values.any { it.isNotEmpty() }
    val colors = PixaTheme.colors
    val typography = PixaTheme.typography
    val previous by rememberUpdatedState(onPrevious)
    val next by rememberUpdatedState(onNext)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val swipe = if (onPrevious != null || onNext != null) {
        Modifier
            .pointerInput(rtl) {
                var travel = 0f
                val threshold = SwipeThreshold.toPx()
                detectHorizontalDragGestures(
                    onDragStart = { travel = 0f },
                    onDragEnd = {
                        // Swiping toward the start of the line brings the next week.
                        val forward = if (rtl) travel > threshold else travel < -threshold
                        val back = if (rtl) travel < -threshold else travel > threshold
                        if (forward) next?.invoke() else if (back) previous?.invoke()
                    },
                ) { _, amount -> travel += amount }
            }
            .semantics {
                customActions = listOfNotNull(
                    onPrevious?.let { CustomAccessibilityAction(labels.previousWeek) { it(); true } },
                    onNext?.let { CustomAccessibilityAction(labels.nextWeek) { it(); true } },
                )
            }
    } else {
        Modifier
    }

    Row(
        modifier = modifier.fillMaxWidth().then(swipe),
        horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.xs),
    ) {
        days.forEach { day ->
            val isSelected = day == selected
            val isMarked = day in marked
            val filled = fillSelected && isSelected
            val (fill, ink) = when {
                filled -> colors.foreground to colors.background
                isMarked -> colors.primary to colors.primaryForeground
                else -> colors.muted to colors.mutedForeground
            }
            val border = when {
                filled -> filledBorder()
                isSelected -> selectedBorder(colors.ring)
                day == today -> selectedBorder(colors.foreground)
                else -> filledBorder()
            }
            val scale by animateFloatAsState(if (isSelected && !filled) SelectedTileScale else 1f, PixaTheme.motion.state.spec())
            val pill: @Composable BoxScope.() -> Unit = {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = PixaTheme.spacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    PixaText(labels.weekdays[day.dayOfWeek.isoDayNumber - 1], style = typography.caption, color = ink)
                    PixaText(day.day.toString(), style = typography.label.copy(fontWeight = FontWeight.Bold), color = ink)
                    if (anyDots) DayDots(dotsByDay.getValue(day))
                }
            }
            val cell = Modifier.weight(1f).graphicsLayer { scaleX = scale; scaleY = scale }
            if (onSelect != null) {
                PixaSurface(
                    selected = isSelected,
                    onClick = { onSelect(day) },
                    modifier = cell,
                    role = Role.Tab,
                    color = fill,
                    contentColor = ink,
                    shape = PixaTheme.shapes.full,
                    border = border,
                    content = pill,
                )
            } else {
                PixaSurface(cell, color = fill, contentColor = ink, shape = PixaTheme.shapes.full, border = border, content = pill)
            }
        }
    }
}

internal const val MaxDots = 3
private val DotSize = 6.dp

@Composable
internal fun DayDots(colors: List<Color>) {
    Row(horizontalArrangement = Arrangement.spacedBy(DotSize / 2)) {
        // An empty day keeps the row's height, so its pill lines up with the others.
        if (colors.isEmpty()) Box(Modifier.size(DotSize))
        colors.forEach { Box(Modifier.size(DotSize).background(it, CircleShape)) }
    }
}
