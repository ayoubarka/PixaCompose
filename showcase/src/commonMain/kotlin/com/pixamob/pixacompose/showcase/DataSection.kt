package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.components.PixaBentoGrid
import com.pixamob.pixacompose.components.PixaCircularProgress
import com.pixamob.pixacompose.components.PixaMiniBars
import com.pixamob.pixacompose.components.PixaRings
import com.pixamob.pixacompose.components.PixaSparkline
import com.pixamob.pixacompose.components.PixaStatTile
import com.pixamob.pixacompose.components.PixaWeekStrip
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme
import com.pixamob.pixacompose.theme.category
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/** Small data displays for dashboards: rings, a week strip and charts without axes. */
@Composable
fun DataSection() {
    val colors = PixaTheme.colors
    val gap = Arrangement.spacedBy(16.dp)

    PixaText("Ring", style = PixaTheme.typography.h3)
    Row(horizontalArrangement = gap, verticalAlignment = Alignment.CenterVertically) {
        PixaCircularProgress(0.75f, size = 84.dp, strokeWidth = 9.dp) {
            PixaText("3/4", style = PixaTheme.typography.h3)
        }
        PixaCircularProgress(0.4f, size = 84.dp, strokeWidth = 9.dp, color = colors.category(1), trackColor = colors.border, roundCaps = false) {
            PixaText("40%")
        }
        PixaRings(
            values = listOf(0.8f, 0.55f, 0.3f),
            colors = List(3) { colors.category(it) },
            size = 96.dp,
        )
    }

    PixaText("Week strip", style = PixaTheme.typography.h3)
    // A fixed week, so snapshots do not change from day to day.
    val today = LocalDate(2026, 12, 3)
    var monday by remember { mutableStateOf(LocalDate(2026, 11, 30)) }
    var picked by remember { mutableStateOf<LocalDate?>(null) }
    val week = List(7) { monday.plus(it, DateTimeUnit.DAY) }
    PixaWeekStrip(
        days = week,
        today = today,
        marked = setOf(week[0], week[1], week[4]),
        selected = picked,
        onSelect = { picked = it },
        onPrevious = { monday = monday.plus(-7, DateTimeUnit.DAY) },
        onNext = { monday = monday.plus(7, DateTimeUnit.DAY) },
    )
    PixaWeekStrip(days = week, today = today, marked = setOf(week[2]), selected = week[5])

    PixaText("Sparkline and mini bars", style = PixaTheme.typography.h3)
    PixaBentoGrid(Modifier.fillMaxWidth()) {
        tile {
            PixaStatTile(
                label = { PixaText("Volume") },
                value = { PixaText("12 450") },
                unit = { PixaText("kg") },
                caption = {
                    PixaSparkline(
                        listOf(8_200, 9_100, 8_800, 10_400, 11_000, 10_600, 12_450),
                        Modifier.fillMaxWidth().height(40.dp),
                        contentDescription = "Volume up over seven weeks",
                    )
                },
            )
        }
        tile {
            PixaStatTile(
                label = { PixaText("Minutes") },
                value = { PixaText("54") },
                caption = {
                    PixaMiniBars(
                        listOf(30, 0, 45, 60, 20, 0, 54),
                        Modifier.fillMaxWidth().height(40.dp),
                        highlightLast = true,
                        contentDescription = "54 minutes today",
                    )
                },
            )
        }
    }
    Row(horizontalArrangement = gap, verticalAlignment = Alignment.CenterVertically) {
        PixaSparkline(listOf(3, 3, 3), Modifier.height(32.dp), fill = false, highlightLast = false, color = colors.mutedForeground)
        PixaSparkline(listOf(5, 2, 6, 1, 7), Modifier.height(32.dp), color = colors.destructive)
        PixaMiniBars(listOf(1, 2, 3, 4, 5, 6, 7), Modifier.height(32.dp), color = colors.success)
    }
}
