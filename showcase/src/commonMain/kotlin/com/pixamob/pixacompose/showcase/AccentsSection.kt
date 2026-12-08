package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.components.PixaActionTile
import com.pixamob.pixacompose.components.PixaBadge
import com.pixamob.pixacompose.components.PixaBadgeVariant
import com.pixamob.pixacompose.components.PixaCalendar
import com.pixamob.pixacompose.components.PixaCalendarSize
import com.pixamob.pixacompose.components.PixaCard
import com.pixamob.pixacompose.components.PixaChip
import com.pixamob.pixacompose.components.PixaDayStrip
import com.pixamob.pixacompose.components.PixaFitText
import com.pixamob.pixacompose.components.PixaProgress
import com.pixamob.pixacompose.components.PixaRatingFace
import com.pixamob.pixacompose.components.PixaRatingPicker
import com.pixamob.pixacompose.components.PixaWeekStrip
import com.pixamob.pixacompose.primitives.PixaBorder
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaSurface
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme
import com.pixamob.pixacompose.theme.category
import com.pixamob.pixacompose.theme.pixaContentOn
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/**
 * An app's own accent colours on components: content picked by contrast, a one-hue gradient,
 * coloured chips and tags, a rating with a colour per value, tile labels that never split a
 * word, progress with a caption, a calendar drawing its own days and a week strip with dots.
 */
@Composable
fun AccentsSection() {
    val colors = PixaTheme.colors
    val gap = Arrangement.spacedBy(PixaTheme.spacing.sm)

    PixaText("Content on colour", style = PixaTheme.typography.h3)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = gap) {
        repeat(3) { index ->
            val accent = colors.category(index)
            PixaCard(Modifier.weight(1f), color = accent, contentColor = accent.pixaContentOn()) {
                PixaText("Tile ${index + 1}", style = PixaTheme.typography.label)
            }
        }
        val accent = colors.category(3)
        PixaCard(
            Modifier.weight(1f),
            color = accent,
            contentColor = accent.pixaContentOn(),
            brush = Brush.linearGradient(listOf(lerp(accent, colors.background, 0.3f), accent)),
        ) { PixaText("Blend", style = PixaTheme.typography.label) }
    }

    PixaText("Coloured chips and tags", style = PixaTheme.typography.h3)
    var chip by remember { mutableStateOf(1) }
    Row(horizontalArrangement = gap) {
        listOf("7 days", "30 days", "90 days").forEachIndexed { index, label ->
            PixaChip(selected = chip == index, onClick = { chip = index }, color = colors.category(2)) { PixaText(label) }
        }
    }
    Row(horizontalArrangement = gap, verticalAlignment = Alignment.CenterVertically) {
        PixaBadge(variant = PixaBadgeVariant.Soft, color = colors.destructive) { PixaText("Overdue · 2 days") }
        PixaBadge(variant = PixaBadgeVariant.Soft, color = colors.category(4)) { PixaText("Due soon") }
        PixaBadge(color = colors.category(1)) { PixaText("Done") }
    }

    PixaText("Rating, a colour per value", style = PixaTheme.typography.h3)
    var mood by remember { mutableStateOf(4) }
    PixaRatingPicker(mood, { mood = it }, Modifier.fillMaxWidth(), selectedColor = { colors.category(it) }) { PixaRatingFace(it) }

    PixaText("Tile labels that fit", style = PixaTheme.typography.h3)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = gap) {
        listOf("Weight", "Temperature", "Toilettage", "Vet visit").forEachIndexed { index, label ->
            PixaActionTile(
                onClick = { },
                modifier = Modifier.weight(1f),
                color = colors.category(index),
                iconSize = 28.dp,
                label = { PixaFitText(label, minLines = 2) },
            ) { PixaIcon(PixaIcons.Check, contentDescription = null) }
        }
    }

    PixaText("Progress in words", style = PixaTheme.typography.h3)
    PixaProgress(0.6f, caption = { PixaText("120 g left") })
    PixaProgress(1.2f, color = colors.category(4), overColor = colors.destructive, caption = { PixaText("320 over") })
    PixaProgress(3 / 7f, color = colors.category(5), segments = 7, caption = { PixaText("Day 3 of 7") })

    PixaText("Calendar with its own days", style = PixaTheme.typography.h3)
    // A fixed month, so snapshots do not change from day to day.
    val today = LocalDate(2026, 12, 8)
    val moods = mapOf(2 to 3, 3 to 5, 4 to 2, 6 to 4, 7 to 4, 8 to 5)
    PixaCalendar(selected = null, onSelect = null, today = today, size = PixaCalendarSize.Lg) { day ->
        val value = if (day.date.month == today.month) moods[day.date.day] else null
        PixaSurface(
            Modifier.fillMaxSize(),
            color = value?.let { colors.category(it).copy(alpha = 0.2f) } ?: colors.muted,
            shape = PixaTheme.shapes.sm,
            border = if (day.today) PixaBorder(2.dp, colors.foreground) else null,
            contentAlignment = Alignment.Center,
        ) {
            if (value != null) PixaRatingFace(value, size = 24.dp, color = colors.category(value))
            else PixaText(day.date.day.toString(), style = PixaTheme.typography.caption, color = colors.mutedForeground)
        }
    }

    PixaText("Week strip with dots", style = PixaTheme.typography.h3)
    val monday = LocalDate(2026, 12, 7)
    val week = List(7) { monday.plus(it, DateTimeUnit.DAY) }
    var picked by remember { mutableStateOf<LocalDate?>(week[3]) }
    PixaWeekStrip(
        days = week,
        today = today,
        selected = picked,
        onSelect = { picked = it },
        fillSelected = true,
        dots = { day ->
            when (day.day) {
                7 -> listOf(colors.destructive)
                10 -> listOf(colors.category(0), colors.category(2))
                14 -> listOf(colors.category(1), colors.category(3), colors.category(4))
                else -> emptyList()
            }
        },
    )

    PixaText("Day strip, today in the middle", style = PixaTheme.typography.h3)
    var day by remember { mutableStateOf<LocalDate?>(null) }
    PixaDayStrip(
        selected = day,
        // A second tap on the chosen day clears it, and today glides back to the middle.
        onSelect = { day = if (it == day) null else it },
        today = today,
        color = colors.category(1),
        dots = { date ->
            when (date.day) {
                8 -> listOf(colors.destructive)
                10 -> listOf(colors.category(0), colors.category(2))
                else -> emptyList()
            }
        },
    )
}
