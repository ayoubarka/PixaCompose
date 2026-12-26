package com.pixamob.pixacompose.places

import com.pixamob.pixacompose.components.PixaCity
import com.pixamob.pixacompose.components.PixaPlaces
import com.pixamob.pixacompose.components.PixaRegion

/** One country, from lines of `code|name|city=codes;city=codes` as tools/us.py writes them. */
internal class PlaceList(private val country: PixaRegion, private val postalCodeLength: Int, lines: List<String>) : PixaPlaces {
    private class Entry(val city: PixaCity, val codes: IntArray) {
        val key = city.name.placeKey()
    }

    private val states: List<PixaRegion>
    private val cities: List<Entry>
    private val byCode = HashMap<Int, PixaCity>()

    init {
        val regions = mutableListOf<PixaRegion>()
        val entries = mutableListOf<Entry>()
        for (line in lines) {
            val (code, name, list) = line.split('|')
            regions += PixaRegion(code, name)
            list.split(';').mapTo(entries) { text ->
                val (city, steps) = text.split('=')
                var last = 0
                val codes = steps.split(' ').map { step -> (last + step.toInt(36)).also { last = it } }
                Entry(PixaCity(city, code, country.code), codes.toIntArray())
            }
        }
        states = regions
        // The number of codes stands for the size of a city, which the list does not have.
        cities = entries.sortedByDescending { it.codes.size }
        // Two codes belong to two cities each; the larger one has it.
        cities.asReversed().forEach { entry -> entry.codes.forEach { byCode[it] = entry.city } }
    }

    override val countries: List<PixaRegion> = listOf(country)

    override fun states(country: String): List<PixaRegion> = if (country == this.country.code) states else emptyList()

    override fun cities(country: String, state: String?, query: String, limit: Int): List<PixaCity> {
        if (country != this.country.code) return emptyList()
        val key = query.placeKey()
        val here = cities.asSequence().filter { state == null || it.city.state == state }
        // Names that start with it, then names with a word that does. Each keeps the largest first.
        val starts = here.filter { it.key.startsWith(key) }
        val inside = if (key.isEmpty()) emptySequence() else here.filter { !it.key.startsWith(key) && " $key" in it.key }
        return (starts + inside).take(limit).map { it.city }.toList()
    }

    override fun postalCodes(city: PixaCity): List<String> =
        cities.firstOrNull { it.city == city }?.codes?.map { it.toString().padStart(postalCodeLength, '0') }.orEmpty()

    override fun city(country: String, postalCode: String): PixaCity? =
        if (country == this.country.code && postalCode.length == postalCodeLength) postalCode.toIntOrNull()?.let(byCode::get) else null

    override fun postalCodeLength(country: String): Int = postalCodeLength
}

/** How a name is compared: "St. Louis" finds "Saint Louis", and "O'Fallon" finds "O Fallon", as the list has it. */
private fun String.placeKey(): String =
    lowercase().replace(".", "").replace("'", "").replace("’", "").replace('-', ' ').trim()
        .replace(ShortSaint, "saint ").replace(ShortFort, "fort ").replace(LoneO, "o")

private val ShortSaint = Regex("^st ")
private val LoneO = Regex("^o ")
private val ShortFort = Regex("^ft ")
