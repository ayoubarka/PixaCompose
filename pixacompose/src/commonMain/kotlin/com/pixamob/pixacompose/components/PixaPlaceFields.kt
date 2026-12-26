package com.pixamob.pixacompose.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.pixamob.pixacompose.primitives.PixaText
import com.pixamob.pixacompose.theme.PixaTheme

/** The words of [PixaPlaceFields]. Pass your own for another language. */
@Immutable
public class PixaPlaceLabels(
    public val country: String,
    public val state: String,
    public val city: String,
    public val postalCode: String,
    /** The words of the three sheets. */
    public val select: PixaSearchSelectLabels,
    /** Under a postal code that is not in the list. */
    public val unknownPostalCode: String,
    /** Under a postal code of another city, given as "Austin, TX". */
    public val otherCity: (city: String) -> String,
    /** The button that takes that other city. */
    public val useOtherCity: String,
    /** The choice that keeps what was typed when no city has that name. */
    public val keepTyped: (typed: String) -> String,
) {
    public companion object {
        public val English: PixaPlaceLabels = PixaPlaceLabels(
            country = "Country",
            state = "State",
            city = "City",
            postalCode = "ZIP code",
            select = PixaSearchSelectLabels.English,
            unknownPostalCode = "Check this ZIP code. It is not in our list.",
            otherCity = { "This ZIP code is in $it." },
            useOtherCity = "Use it",
            keepTyped = { "Use “$it”" },
        )
    }
}

/** A message under one of the [PixaPlaceFields], usually about an empty field after a tap on the form's button. */
@Immutable
public class PixaPlaceErrors(
    public val country: String? = null,
    public val state: String? = null,
    public val city: String? = null,
    public val postalCode: String? = null,
)

/**
 * The country, state, city and postal code of an address, each filling in what it can of the
 * others: a city brings its state and country, and a postal code brings all three. A code that
 * does not fit the city is pointed out, never changed alone. A city or code that is not in
 * [places] can be kept, since every list misses some.
 *
 * With a single country in [places], start [value] with it: the field stays, already filled in.
 *
 * ```
 * var place by remember { mutableStateOf(PixaPlace(country = "US")) }
 * PixaPlaceFields(place, { place = it }, places)
 * ```
 */
@Composable
public fun PixaPlaceFields(
    value: PixaPlace,
    onValueChange: (PixaPlace) -> Unit,
    places: PixaPlaces,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    errors: PixaPlaceErrors = PixaPlaceErrors(),
    labels: PixaPlaceLabels = PixaPlaceLabels.English,
) {
    val spacing = PixaTheme.spacing
    var open by remember { mutableStateOf<PlaceSheet?>(null) }
    fun toggle(sheet: PlaceSheet): (Boolean) -> Unit = { open = if (it) sheet else null }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing.lg)) {
        FieldPair {
            PixaField(labels.country, Modifier.weight(1f), error = errors.country) {
                PixaSearchSelect(
                    options = places.countries,
                    selected = places.countries.firstOrNull { it.code == value.country },
                    onSelect = { onValueChange(value.withCountry(it.code)) },
                    expanded = open == PlaceSheet.Country,
                    onExpandedChange = toggle(PlaceSheet.Country),
                    title = labels.country,
                    label = { it.name },
                    enabled = enabled,
                    columns = 1,
                    labels = labels.select,
                )
            }
            PixaField(labels.state, Modifier.weight(1f), error = errors.state) {
                val states = remember(places, value.country) { places.states(value.country) }
                PixaSearchSelect(
                    options = states,
                    selected = states.firstOrNull { it.code == value.state },
                    onSelect = { onValueChange(value.withState(it.code)) },
                    expanded = open == PlaceSheet.State,
                    onExpandedChange = toggle(PlaceSheet.State),
                    title = labels.state,
                    label = { it.name },
                    enabled = enabled && value.country.isNotEmpty(),
                    labels = labels.select,
                )
            }
        }
        FieldPair {
            PixaField(labels.city, Modifier.weight(1f), error = errors.city) {
                CitySelect(
                    value = value,
                    places = places,
                    onSelect = { onValueChange(value.withCity(it, places)) },
                    expanded = open == PlaceSheet.City,
                    onExpandedChange = toggle(PlaceSheet.City),
                    enabled = enabled && value.country.isNotEmpty(),
                    labels = labels,
                )
            }
            PixaField(labels.postalCode, Modifier.weight(1f), error = errors.postalCode) {
                val focus = LocalFocusManager.current
                PixaInput(
                    value = value.postalCode,
                    onValueChange = { onValueChange(value.withPostalCode(it, places)) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = enabled && value.country.isNotEmpty(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
                    autofill = ContentType.PostalCode,
                )
            }
        }
        PostalCodeNote(value, places, enabled, labels) { onValueChange(value.copy(state = it.state, city = it.name)) }
    }
}

private enum class PlaceSheet { Country, State, City }

@Composable
private fun FieldPair(content: @Composable RowScope.() -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.md), content = content)
}

/** Under the fields rather than under the code: the sentence needs the whole width. */
@Composable
private fun PostalCodeNote(value: PixaPlace, places: PixaPlaces, enabled: Boolean, labels: PixaPlaceLabels, onUse: (PixaCity) -> Unit) {
    if (value.country.isEmpty() || value.postalCode.length < places.postalCodeLength(value.country)) return
    val other = value.cityToOffer(places)
    val note = when {
        other != null -> labels.otherCity("${other.name}, ${other.state}")
        places.city(value.country, value.postalCode) == null -> labels.unknownPostalCode
        else -> return
    }
    Row(horizontalArrangement = Arrangement.spacedBy(PixaTheme.spacing.sm), verticalAlignment = Alignment.CenterVertically) {
        PixaText(note, Modifier.weight(1f), style = PixaTheme.typography.caption, color = PixaTheme.colors.mutedForeground)
        if (other != null) {
            PixaButton(onClick = { onUse(other) }, variant = PixaButtonVariant.Outline, size = PixaButtonSize.Sm, enabled = enabled) {
                PixaText(labels.useOtherCity)
            }
        }
    }
}
