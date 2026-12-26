package com.pixamob.pixacompose.components

import androidx.compose.runtime.Immutable

/** A country or a state: [code] is what an order needs, "TX"; [name] is what people read. */
@Immutable
public data class PixaRegion(public val code: String, public val name: String)

/** A city, with the codes of its state and country, since many states can have a Springfield. */
@Immutable
public data class PixaCity(public val name: String, public val state: String, public val country: String)

/**
 * The places [PixaPlaceFields] offers. The optional `pixacompose-places` module has the United
 * States; an app can bring its own list. Every function answers from memory, as people type.
 */
public interface PixaPlaces {
    public val countries: List<PixaRegion>

    public fun states(country: String): List<PixaRegion>

    /**
     * At most [limit] cities with [query] in their name, the likeliest first, in one [state] or
     * in the whole [country]. An empty query gives the largest ones.
     */
    public fun cities(country: String, state: String?, query: String, limit: Int): List<PixaCity>

    /** The postal codes of [city], in order; empty for a city that is not in the list. */
    public fun postalCodes(city: PixaCity): List<String>

    /** Null for a code that is not in the list. */
    public fun city(country: String, postalCode: String): PixaCity?

    /** How many digits a postal code of [country] has. */
    public fun postalCodeLength(country: String): Int
}

/**
 * What [PixaPlaceFields] holds: codes for [country] and [state], and the city as it is written.
 * A part that is not filled in yet is empty.
 */
@Immutable
public data class PixaPlace(
    public val country: String = "",
    public val state: String = "",
    public val city: String = "",
    public val postalCode: String = "",
) {
    /** Every part is filled in, and the postal code has all its digits. It may still be unknown to [places]. */
    public fun isComplete(places: PixaPlaces): Boolean =
        country.isNotEmpty() && state.isNotEmpty() && city.isNotBlank() && postalCode.length == places.postalCodeLength(country)
}

/** Another country starts over. */
internal fun PixaPlace.withCountry(code: String): PixaPlace = if (code == country) this else PixaPlace(country = code)

/** Another state takes the city and the postal code away. */
internal fun PixaPlace.withState(code: String): PixaPlace = if (code == state) this else PixaPlace(country = country, state = code)

/** A city brings its state and country. Its postal code comes too when it has only one, and an earlier one stays if it is the city's. */
internal fun PixaPlace.withCity(chosen: PixaCity, places: PixaPlaces): PixaPlace {
    val codes = places.postalCodes(chosen)
    val code = when {
        postalCode in codes -> postalCode
        codes.size == 1 -> codes.single()
        // A city that is not in the list: nothing says the code is wrong.
        codes.isEmpty() && chosen.state == state -> postalCode
        else -> ""
    }
    return PixaPlace(chosen.country, chosen.state, chosen.name, code)
}

/** A whole postal code fills in the city and the state, unless there is a city already: [cityToOffer] says so then. */
internal fun PixaPlace.withPostalCode(text: String, places: PixaPlaces): PixaPlace {
    val typed = copy(postalCode = text.filter { it in '0'..'9' }.take(places.postalCodeLength(country)))
    if (city.isNotEmpty()) return typed
    val found = places.city(country, typed.postalCode) ?: return typed
    return typed.copy(state = found.state, city = found.name)
}

/** The city of the postal code, when it is not the one filled in. */
internal fun PixaPlace.cityToOffer(places: PixaPlaces): PixaCity? =
    places.city(country, postalCode)?.takeIf { it.state != state || !it.name.equals(city.trim(), ignoreCase = true) }
