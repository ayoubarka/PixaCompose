package com.pixamob.pixacompose.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PixaPlaceTest {
    private val austin = PixaCity("Austin", "TX", "US")
    private val akutan = PixaCity("Akutan", "AK", "US")
    private val empty = PixaPlace(country = "US")

    private val places = object : PixaPlaces {
        val codes = mapOf(austin to listOf("78701", "78702"), akutan to listOf("99553"))
        override val countries = listOf(PixaRegion("US", "United States"))
        override fun states(country: String) = listOf(PixaRegion("AK", "Alaska"), PixaRegion("TX", "Texas"))
        override fun cities(country: String, state: String?, query: String, limit: Int) = codes.keys.toList()
        override fun postalCodes(city: PixaCity) = codes[city].orEmpty()
        override fun city(country: String, postalCode: String) = codes.entries.firstOrNull { postalCode in it.value }?.key
        override fun postalCodeLength(country: String) = 5
    }

    @Test
    fun aCityBringsItsStateAndItsOnlyCode() {
        assertEquals(PixaPlace("US", "TX", "Austin"), empty.withCity(austin, places))
        assertEquals(PixaPlace("US", "AK", "Akutan", "99553"), empty.withCity(akutan, places))
    }

    @Test
    fun aCityKeepsACodeOfItsOwnAndDropsAnother() {
        assertEquals("78702", PixaPlace("US", "TX", "", "78702").withCity(austin, places).postalCode)
        assertEquals("", PixaPlace("US", "AK", "", "78703").withCity(austin, places).postalCode)
        val own = PixaCity("Tiny Town", "TX", "US")
        assertEquals("78799", PixaPlace("US", "TX", "", "78799").withCity(own, places).postalCode)
    }

    @Test
    fun aCodeBringsTheRestOnlyWhenWhole() {
        assertEquals(empty.copy(postalCode = "7870"), empty.withPostalCode("7870", places))
        assertEquals(PixaPlace("US", "TX", "Austin", "78701"), empty.withPostalCode("787-01 9", places))
        assertEquals(empty.copy(postalCode = "11111"), empty.withPostalCode("11111", places))
    }

    @Test
    fun aCodeOfAnotherCityChangesNothingAndIsPointedOut() {
        val mixed = PixaPlace("US", "TX", "Austin", "78701").withPostalCode("99553", places)
        assertEquals(PixaPlace("US", "TX", "Austin", "99553"), mixed)
        assertEquals(akutan, mixed.cityToOffer(places))
        assertNull(PixaPlace("US", "TX", "austin ", "78701").cityToOffer(places))
    }

    @Test
    fun anotherStateOrCountryStartsOver() {
        val full = PixaPlace("US", "TX", "Austin", "78701")
        assertEquals(full, full.withState("TX"))
        assertEquals(PixaPlace("US", "AK"), full.withState("AK"))
        assertEquals(PixaPlace("CA"), full.withCountry("CA"))
        assertTrue(full.isComplete(places))
        assertFalse(full.copy(postalCode = "787").isComplete(places))
    }
}
