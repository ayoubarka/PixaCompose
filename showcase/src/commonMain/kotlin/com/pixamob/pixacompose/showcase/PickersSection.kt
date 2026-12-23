package com.pixamob.pixacompose.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.pixamob.pixacompose.components.PixaField
import com.pixamob.pixacompose.components.PixaMultiSearchSelect
import com.pixamob.pixacompose.components.PixaOptionRow
import com.pixamob.pixacompose.components.PixaOptionTile
import com.pixamob.pixacompose.components.PixaSearchSelect
import com.pixamob.pixacompose.primitives.PixaIcon
import com.pixamob.pixacompose.primitives.PixaIcons
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme

enum class PickerDemo { Single, Multi }

private val Breeds = listOf(
    "Shiba Inu", "Labrador", "Épagneul breton", "Mixed breed", "Beagle", "Pastor alemán", "Other",
    "Cavalier King Charles Spaniel", "Dalmatian", "Border Collie", "Großer Münsterländer", "Whippet",
)
private val Colors = listOf("Black", "White", "Brown", "Cream", "Grey", "Red", "Other")

/** @param initiallyOpen lets a snapshot test start with one sheet already showing. */
@Composable
fun PickersSection(initiallyOpen: PickerDemo? = null) {
    var open by remember { mutableStateOf(initiallyOpen) }

    PixaText("Option row", style = PixaTheme.typography.h3)
    var unit by remember { mutableStateOf("Kilograms") }
    PixaOptionRow(
        options = listOf("Kilograms", "Pounds", "Stones and pounds"),
        selected = unit,
        onSelect = { unit = it },
        picture = { PixaText(if (it == "Kilograms") "kg" else if (it == "Pounds") "lb" else "st") },
    ) { PixaText(it) }

    PixaText("Option tile", style = PixaTheme.typography.h3)
    var indoor by remember { mutableStateOf(true) }
    var neutered by remember { mutableStateOf(false) }
    Row(horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.sm)) {
        PixaOptionTile(indoor, { indoor = !indoor }, Modifier.weight(1f), picture = { PixaIcon(PixaIcons.Check, null) }) { PixaText("Lives indoors") }
        PixaOptionTile(neutered, { neutered = !neutered }, Modifier.weight(1f)) { PixaText("Neutered") }
    }

    PixaText("Search select", style = PixaTheme.typography.h3)
    var breed by remember { mutableStateOf<String?>("Pastor alemán") }
    PixaField(label = "Breed") {
        PixaSearchSelect(
            options = Breeds,
            selected = breed,
            onSelect = { breed = it },
            expanded = open == PickerDemo.Single,
            onExpandedChange = { open = if (it) PickerDemo.Single else null },
            title = "Breed",
            label = { it },
            rank = { if (it == "Mixed breed") -1 else if (it == "Other") 1 else 0 },
            pinned = { it == "Other" },
            picture = { PixaText(it?.take(1) ?: "?") },
        )
    }
    var colors by remember { mutableStateOf(setOf("Black", "Cream")) }
    PixaField(label = "Coat colours") {
        PixaMultiSearchSelect(
            options = Colors,
            selected = colors,
            onToggle = { colors = if (it in colors) colors - it else colors + it },
            expanded = open == PickerDemo.Multi,
            onExpandedChange = { open = if (it) PickerDemo.Multi else null },
            title = "Coat colours",
            label = { it },
            rank = { if (it == "Other") 1 else 0 },
            picture = { PixaText(it?.take(1) ?: "?") },
        )
    }
}
