package com.pixamob.pixacompose.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.pixamob.pixacompose.primitives.LocalPixaMinimumTouchTarget
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/** The words a calendar shows. Pass your own for another language. */
@Immutable
public class PixaDateLabels(
    /** January first. */
    public val months: List<String>,
    /** Monday first. */
    public val weekdays: List<String>,
    public val previousMonth: String,
    public val nextMonth: String,
    /** Screen-reader actions of [PixaWeekStrip]. */
    public val previousWeek: String = "Previous week",
    public val nextWeek: String = "Next week",
    /** Screen-reader action of the title that opens the months and years. */
    public val chooseMonth: String = "Choose month and year",
) {
    public companion object {
        public val English: PixaDateLabels = PixaDateLabels(
            months = listOf(
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December",
            ),
            weekdays = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"),
            previousMonth = "Previous month",
            nextMonth = "Next month",
        )
    }
}

/** Edge of one day cell. [Lg] suits a calendar that fills a phone's width and shows content in each day. */
public enum class PixaCalendarSize(internal val cell: Dp) { Md(40.dp), Lg(48.dp) }

/** What a custom day cell of [PixaCalendar] needs to know about its day. */
public data class PixaCalendarDay(val date: LocalDate, val selected: Boolean, val today: Boolean, val enabled: Boolean)

private const val DaysInWeek = 7
private const val WeekRows = 6

@OptIn(ExperimentalTime::class)
internal fun currentDate(): LocalDate =
    Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

/**
 * One month of days with previous and next buttons. It holds which month is shown; the caller
 * owns [selected]. Days for which [isEnabled] is false are dimmed and cannot be picked.
 *
 * @param onSelect null for a calendar that only shows days, such as a month of moods.
 * @param years with a range, the title is a button that swaps the days for a list of these years
 * beside the twelve months, for dates far away such as a birthday. Null leaves a plain title.
 * @param onMonthChange called with the first day of the month that is about to show;
 * return false to stay, for example to show a paywall instead.
 * @param day draws each day cell itself (fill, content, outline), such as a face on a coloured
 * square. Null draws the date, with the selected and today fills.
 */
@Composable
public fun PixaCalendar(
    selected: LocalDate?,
    onSelect: ((LocalDate) -> Unit)?,
    modifier: Modifier = Modifier,
    today: LocalDate = remember { currentDate() },
    firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    isEnabled: (LocalDate) -> Boolean = { true },
    labels: PixaDateLabels = PixaDateLabels.English,
    size: PixaCalendarSize = PixaCalendarSize.Md,
    years: IntRange? = null,
    onMonthChange: (LocalDate) -> Boolean = { true },
    day: (@Composable BoxScope.(PixaCalendarDay) -> Unit)? = null,
) {
    val cellSize = size.cell
    val colors = PixaTheme.colors
    val typography = PixaTheme.typography
    var month by remember { mutableStateOf((selected ?: today).let { LocalDate(it.year, it.month, 1) }) }
    var choosingMonth by remember { mutableStateOf(false) }
    fun show(next: LocalDate): Boolean = onMonthChange(next).also { if (it) month = next }
    val leadingBlanks = (month.dayOfWeek.isoDayNumber - firstDayOfWeek.isoDayNumber + DaysInWeek) % DaysInWeek
    val daysInMonth = month.daysUntil(month.plus(1, DateTimeUnit.MONTH))

    Column(modifier.width(cellSize * DaysInWeek), verticalArrangement = Arrangement.spacedBy(PixaTheme.spacing.xs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixaButton(
                onClick = { show(month.minus(1, DateTimeUnit.MONTH)) },
                variant = PixaButtonVariant.Ghost,
                size = PixaButtonSize.Sm,
                shape = PixaTheme.shapes.full,
            ) { PixaIcon(PixaIcons.ChevronLeft, contentDescription = labels.previousMonth, size = 16.dp) }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                val title = "${labels.months[month.month.number - 1]} ${month.year}"
                if (years == null) {
                    PixaText(title, style = typography.label)
                } else {
                    val turn by animateFloatAsState(if (choosingMonth) 180f else 0f, PixaTheme.motion.state.spec())
                    PixaButton(onClick = { choosingMonth = !choosingMonth }, variant = PixaButtonVariant.Ghost, size = PixaButtonSize.Sm) {
                        PixaText(title, style = typography.label, maxLines = 1)
                        PixaIcon(PixaIcons.ChevronDown, contentDescription = labels.chooseMonth, modifier = Modifier.rotate(turn), size = 16.dp)
                    }
                }
            }
            PixaButton(
                onClick = { show(month.plus(1, DateTimeUnit.MONTH)) },
                variant = PixaButtonVariant.Ghost,
                size = PixaButtonSize.Sm,
                shape = PixaTheme.shapes.full,
            ) { PixaIcon(PixaIcons.ChevronRight, contentDescription = labels.nextMonth, size = 16.dp) }
        }
        if (years != null && choosingMonth) {
            MonthYearPicker(
                month = month,
                years = years,
                isEnabled = isEnabled,
                labels = labels,
                // The weekday row, the six weeks and the gaps between them.
                height = cellSize * (WeekRows + 1) + PixaTheme.spacing.xs * WeekRows,
                onYear = { show(LocalDate(it, month.month, 1)) },
                onMonth = { if (show(LocalDate(month.year, it, 1))) choosingMonth = false },
            )
            return@Column
        }
        Row {
            repeat(DaysInWeek) { column ->
                val weekday = (firstDayOfWeek.isoDayNumber - 1 + column) % DaysInWeek
                Box(Modifier.size(cellSize), contentAlignment = Alignment.Center) {
                    PixaText(labels.weekdays[weekday], style = typography.caption, color = colors.mutedForeground)
                }
            }
        }
        // Always six rows, so the calendar keeps its height from month to month. The cells
        // touch, so each cell is its own touch area and needs no extra room around it.
        CompositionLocalProvider(LocalPixaMinimumTouchTarget provides 0.dp) {
            repeat(WeekRows) { row ->
                Row {
                    repeat(DaysInWeek) { column ->
                        val number = row * DaysInWeek + column - leadingBlanks + 1
                        if (number in 1..daysInMonth) {
                            val date = LocalDate(month.year, month.month, number)
                            val info = PixaCalendarDay(date, date == selected, date == today, isEnabled(date))
                            val cell = Modifier
                                .size(cellSize)
                                .semantics { contentDescription = "$number ${labels.months[month.month.number - 1]} ${month.year}" }
                            if (day != null) {
                                CustomDay(info, cell, onSelect, day)
                            } else {
                                DefaultDay(info, cell, onSelect)
                            }
                        } else {
                            Spacer(Modifier.size(cellSize))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DefaultDay(day: PixaCalendarDay, modifier: Modifier, onSelect: ((LocalDate) -> Unit)?) {
    val colors = PixaTheme.colors
    val contentColor = when {
        day.selected -> colors.primaryForeground
        day.today -> colors.accentForeground
        else -> colors.foreground
    }
    val fill = when {
        day.selected -> colors.primary
        day.today -> colors.accent
        else -> Color.Transparent
    }
    val text: @Composable BoxScope.() -> Unit = { PixaText(day.date.day.toString(), style = PixaTheme.typography.bodySmall) }
    if (onSelect != null) {
        PixaSurface(
            selected = day.selected,
            onClick = { onSelect(day.date) },
            modifier = modifier,
            enabled = day.enabled,
            color = fill,
            contentColor = contentColor,
            shape = PixaTheme.shapes.sm,
            contentAlignment = Alignment.Center,
            content = text,
        )
    } else {
        PixaSurface(modifier, color = fill, contentColor = contentColor, shape = PixaTheme.shapes.sm, contentAlignment = Alignment.Center, content = text)
    }
}

@Composable
private fun CustomDay(
    day: PixaCalendarDay,
    modifier: Modifier,
    onSelect: ((LocalDate) -> Unit)?,
    content: @Composable BoxScope.(PixaCalendarDay) -> Unit,
) {
    // A small gap around each custom cell, so filled cells read as separate squares.
    val inner = modifier.padding(PixaTheme.spacing.xs / 2)
    if (onSelect != null) {
        PixaSurface(
            selected = day.selected,
            onClick = { onSelect(day.date) },
            modifier = inner,
            enabled = day.enabled,
            color = Color.Transparent,
            shape = PixaTheme.shapes.sm,
            contentAlignment = Alignment.Center,
        ) { content(day) }
    } else {
        Box(inner, contentAlignment = Alignment.Center) { content(day) }
    }
}
