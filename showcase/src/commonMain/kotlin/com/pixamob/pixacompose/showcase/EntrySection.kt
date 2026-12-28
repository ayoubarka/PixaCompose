package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.pixamob.pixacompose.components.PixaButton
import com.pixamob.pixacompose.components.PixaButtonSize
import com.pixamob.pixacompose.components.PixaButtonVariant
import com.pixamob.pixacompose.components.PixaCheckbox
import com.pixamob.pixacompose.components.PixaInput
import com.pixamob.pixacompose.components.PixaNumberPad
import com.pixamob.pixacompose.components.PixaQuantityPicker
import com.pixamob.pixacompose.components.PixaSearchField
import com.pixamob.pixacompose.components.PixaListItem
import com.pixamob.pixacompose.components.PixaSwipeAction
import com.pixamob.pixacompose.components.PixaSwipeActions
import com.pixamob.pixacompose.components.PixaSwipeRow
import com.pixamob.pixacompose.components.pixaSwipeGroup
import com.pixamob.pixacompose.components.rememberPixaSwipeGroup
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme

private class LoggedSet(val number: Int, val reps: Int, val kg: String, done: Boolean) {
    var done by mutableStateOf(done)
}

/** Fast entry: a search field, rows that swipe away, and a number pad that replaces the keyboard. */
@Composable
fun EntrySection() {
    PixaText("Search field", style = PixaTheme.typography.h3)
    var query by remember { mutableStateOf("") }
    PixaSearchField(query, { query = it }, Modifier.fillMaxWidth(), placeholder = "Search exercises")
    PixaSearchField("Bench press", {}, Modifier.fillMaxWidth())

    PixaText("Swipe row", style = PixaTheme.typography.h3)
    var nextNumber by remember { mutableIntStateOf(4) }
    val sets = remember { mutableStateListOf(LoggedSet(1, 10, "60", true), LoggedSet(2, 8, "62.5", true), LoggedSet(3, 8, "62.5", false)) }
    Column(verticalArrangement = Arrangement.spacedBy(PixaTheme.spacing.sm)) {
        sets.forEach { set ->
            PixaSwipeRow(onSwipeDelete = { sets.remove(set) }, done = set.done) {
                PixaText("${set.number}", style = PixaTheme.typography.label)
                PixaText("${set.kg} kg × ${set.reps}", Modifier.weight(1f))
                PixaCheckbox(set.done, { set.done = it }, contentDescription = "Set ${set.number} done")
            }
        }
    }
    PixaButton(onClick = { sets += LoggedSet(nextNumber++, 8, "62.5", false) }, variant = PixaButtonVariant.Outline, size = PixaButtonSize.Sm) {
        PixaText("Add set")
    }

    PixaText("Swipe actions", style = PixaTheme.typography.h3)
    PixaText("Swipe right to delete, left to edit or mark done.", style = PixaTheme.typography.caption, color = PixaTheme.colors.mutedForeground)
    val tasks = remember { mutableStateListOf("Vet check-up", "Rabies booster", "Buy food") }
    val finished = remember { mutableStateListOf<String>() }
    val swipes = rememberPixaSwipeGroup()
    Column(Modifier.pixaSwipeGroup(swipes), verticalArrangement = Arrangement.spacedBy(PixaTheme.spacing.sm)) {
        tasks.forEach { task ->
            PixaSwipeActions(
                group = swipes,
                key = task,
                start = listOf(PixaSwipeAction(PixaIcons.Close, "Delete") { tasks.remove(task) }),
                end = listOf(
                    PixaSwipeAction(PixaIcons.Plus, "Edit") {},
                    PixaSwipeAction(PixaIcons.Check, if (task in finished) "Undo" else "Done", PixaTheme.colors.success) {
                        if (!finished.remove(task)) finished += task
                    },
                ),
            ) {
                PixaListItem(trailing = { if (task in finished) PixaIcon(PixaIcons.Check, contentDescription = "Done") }) { PixaText(task) }
            }
        }
    }

    PixaText("Quantity", style = PixaTheme.typography.h3)
    var quantity by remember { mutableStateOf(1) }
    PixaQuantityPicker(quantity, { quantity = it }, max = 10)
    var inCart by remember { mutableStateOf(2) }
    PixaQuantityPicker(inCart, { inCart = it }, max = 10, onRemove = { inCart = 2 })

    PixaText("Number pad", style = PixaTheme.typography.h3)
    var weight by remember { mutableStateOf("62.5") }
    PixaInput(weight, {}, Modifier.fillMaxWidth(), readOnly = true, trailing = { PixaText("kg") })
    PixaNumberPad(
        value = weight,
        onValueChange = { weight = it },
        step = 2.5,
        onNext = {},
        customKey = { PixaText("Last") },
        onCustomKey = { weight = "60" },
    )
    // Empty: − and + count from last time's value, shown as the placeholder.
    var next by remember { mutableStateOf("") }
    PixaInput(next, {}, Modifier.fillMaxWidth(), readOnly = true, placeholder = "60", trailing = { PixaText("kg") })
    PixaNumberPad(value = next, onValueChange = { next = it }, step = 2.5, start = 60.0, onNext = {})
}
