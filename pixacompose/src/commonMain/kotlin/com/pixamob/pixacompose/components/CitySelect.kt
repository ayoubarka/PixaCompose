package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme

/**
 * The city of [PixaPlaceFields]. Not a [PixaSearchSelect]: a country has tens of thousands of
 * cities, so the sheet asks [places] for a few that fit what is typed.
 */
@Composable
internal fun CitySelect(
    value: PixaPlace,
    places: PixaPlaces,
    onSelect: (PixaCity) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    enabled: Boolean,
    labels: PixaPlaceLabels,
) {
    SelectField(onClick = { onExpandedChange(!expanded) }, enabled = enabled) {
        PickedValue(value.city.ifEmpty { null }, labels.select.placeholder, picture = null)
    }
    PixaSheet(visible = expanded, onDismissRequest = { onExpandedChange(false) }) {
        var query by remember { mutableStateOf("") }
        val typed = query.trim()
        val cities = remember(places, value.country, value.state, typed) {
            places.cities(value.country, value.state.ifEmpty { null }, typed, CityLimit)
        }
        PixaText(labels.city, Modifier.semantics { heading() }, style = PixaTheme.typography.h3)
        PixaSearchField(query, { query = it }, Modifier.fillMaxWidth(), placeholder = labels.select.search, clearLabel = labels.select.clear)
        fun pick(city: PixaCity) {
            onSelect(city)
            onExpandedChange(false)
        }
        LazyColumn(
            Modifier.weight(1f, fill = false).heightIn(max = 420.dp),
            contentPadding = PaddingValues(top = PixaTheme.spacing.xs, bottom = PixaTheme.spacing.sm),
            verticalArrangement = Arrangement.spacedBy(PixaTheme.spacing.sm),
        ) {
            items(cities, key = { it.name + "|" + it.state }) { city ->
                PixaOptionTile(
                    selected = city.name == value.city && city.state == value.state,
                    onClick = { pick(city) },
                    modifier = Modifier.fillMaxWidth(),
                ) { PixaText("${city.name}, ${city.state}") }
            }
            // Only with a state: a city of one's own says nothing about where it is.
            if (typed.isNotEmpty() && value.state.isNotEmpty() && cities.none { it.name.equals(typed, ignoreCase = true) }) {
                item(key = "typed") {
                    PixaOptionTile(
                        selected = false,
                        onClick = { pick(PixaCity(typed, value.state, value.country)) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { PixaText(labels.keepTyped(typed)) }
                }
            } else if (cities.isEmpty()) {
                item(key = "none") {
                    PixaText(labels.select.noResults, style = PixaTheme.typography.bodySmall, color = PixaTheme.colors.mutedForeground)
                }
            }
        }
    }
}

private const val CityLimit = 30
