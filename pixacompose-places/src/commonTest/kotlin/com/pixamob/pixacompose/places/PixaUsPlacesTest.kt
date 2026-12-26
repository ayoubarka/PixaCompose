package com.pixamob.pixacompose.places

import com.pixamob.pixacompose.components.PixaCity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PixaUsPlacesTest {
    private fun names(query: String, state: String? = null, limit: Int = 5) =
        PixaUsPlaces.cities("US", state, query, limit).map { "${it.name}, ${it.state}" }

    @Test
    fun everyStateIsThere() {
        assertEquals(51, PixaUsPlaces.states("US").size)
        assertTrue(PixaUsPlaces.states("CA").isEmpty())
    }

    @Test
    fun aCodeKnowsItsCityAndTheCityItsCodes() {
        val austin = PixaCity("Austin", "TX", "US")
        assertEquals(austin, PixaUsPlaces.city("US", "78701"))
        assertTrue("78701" in PixaUsPlaces.postalCodes(austin))
        // The zeros in front are kept.
        assertEquals(PixaCity("Holtsville", "NY", "US"), PixaUsPlaces.city("US", "00501"))
        assertTrue(PixaUsPlaces.postalCodes(PixaCity("Boston", "MA", "US")).all { it.length == 5 && it.startsWith("0") })
        listOf("7870", "00000", "", "7870a").forEach { assertNull(PixaUsPlaces.city("US", it), it) }
        assertTrue(PixaUsPlaces.postalCodes(PixaCity("Nowhere", "TX", "US")).isEmpty())
    }

    @Test
    fun theLargestCityComesFirst() {
        assertEquals("Houston, TX", names("hou").first())
        assertEquals("Houston, TX", names("", state = "TX").first())
        assertTrue(names("springfield", limit = 50).filter { it.startsWith("Springfield,") }.size > 15)
        assertEquals(listOf("Springfield, IL"), names("springfield", state = "IL"))
    }

    @Test
    fun namesAreFoundHoweverTheyAreWritten() {
        assertEquals("Saint Louis, MO", names("St. Louis").first())
        assertTrue("Fort Worth, TX" in names("ft worth"))
        assertTrue("O Fallon, MO" in names("O'Fallon"))
        assertTrue("Winston Salem, NC" in names("winston-salem") || "Winston-Salem, NC" in names("winston salem"))
        assertTrue(names("qqqq").isEmpty())
    }
}
