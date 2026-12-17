package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.LocalPixaMinimumTouchTarget
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import kotlinx.datetime.plus

private const val MonthsInYear = 12
private const val MonthColumns = 2
private const val YearHeightRatio = 0.85f

/**
 * What [PixaCalendar] shows in place of its days while a month is being chosen: the years in a
 * scrolling list, opened at the shown one, beside the twelve months. Months and years without a
 * single enabled day are dimmed.
 *
 * @param month the first day of the shown month.
 * @param height the height of the days it stands in for, so the calendar does not resize.
 */
@Composable
internal fun MonthYearPicker(
    month: LocalDate,
    years: IntRange,
    isEnabled: (LocalDate) -> Boolean,
    labels: PixaDateLabels,
    height: Dp,
    onYear: (Int) -> Unit,
    onMonth: (Int) -> Unit,
) {
    val gap = PixaTheme.spacing.xs
    val rows = MonthsInYear / MonthColumns
    val rowHeight = (height - gap * (rows - 1)) / rows
    // A little lower than the months, so one year is always cut off and the list reads as one that scrolls.
    val yearHeight = rowHeight * YearHeightRatio
    // Two rows above the shown year, so it sits near the middle.
    val list = rememberLazyListState((month.year - years.first - 2).coerceIn(0, (years.last - years.first).coerceAtLeast(0)))
    // The items fill their rows and have a gap between them: no extra touch room around each.
    CompositionLocalProvider(LocalPixaMinimumTouchTarget provides 0.dp) {
        Row(Modifier.fillMaxWidth().height(height), horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.sm)) {
            LazyColumn(Modifier.weight(1f).fillMaxHeight(), state = list, verticalArrangement = Arrangement.spacedBy(gap)) {
                items(years.toList(), key = { it }) { year ->
                    val enabled = remember(year, isEnabled) { anyDay(LocalDate(year, 1, 1), LocalDate(year + 1, 1, 1), isEnabled) }
                    Choice(year.toString(), year == month.year, enabled, Modifier.fillMaxWidth().height(yearHeight)) { onYear(year) }
                }
            }
            Column(Modifier.weight(MonthColumns.toFloat()), verticalArrangement = Arrangement.spacedBy(gap)) {
                repeat(rows) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        repeat(MonthColumns) { column ->
                            val number = row * MonthColumns + column + 1
                            val first = LocalDate(month.year, number, 1)
                            val enabled = remember(first, isEnabled) { anyDay(first, first.plus(1, DateTimeUnit.MONTH), isEnabled) }
                            Choice(labels.months[number - 1], number == month.month.number, enabled, Modifier.weight(1f).height(rowHeight)) { onMonth(number) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Choice(text: String, selected: Boolean, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = PixaTheme.colors
    PixaSurface(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        color = if (selected) colors.primary else Color.Transparent,
        contentColor = if (selected) colors.primaryForeground else colors.foreground,
        shape = PixaTheme.shapes.sm,
        contentAlignment = Alignment.Center,
    ) { PixaText(text, style = PixaTheme.typography.caption, maxLines = 1) }
}

/** Whether any day from [from] up to, not including, [until] is enabled. */
private fun anyDay(from: LocalDate, until: LocalDate, isEnabled: (LocalDate) -> Boolean): Boolean =
    generateSequence(from) { it.plus(1, DateTimeUnit.DAY) }.takeWhile { it < until }.any(isEnabled)
