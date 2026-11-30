package com.uaybalam.globehop.core.airports

import com.uaybalam.globehop.core.TestData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AirportSearchTest {
    private val search = AirportSearch(TestData.index)

    private fun codes(query: String) = search.search(query).map { it.airport.iata }

    @Test
    fun iataCodeInEitherCase() {
        assertEquals("TIJ", codes("tij").first())
        assertEquals("TIJ", codes("TIJ").first())
        assertEquals(AirportSearch.SCORE_IATA, search.search("TIJ").first().score)
    }

    @Test
    fun theSearchKeyPicksAnExactCodeOrTheOnlyMatch() {
        assertEquals("TIJ", AirportSearch.keyPick(search.search("tij"))?.iata)
        assertEquals(null, AirportSearch.keyPick(search.search("new york")))
        val only = search.search("new york").take(1)
        assertEquals(only.first().airport, AirportSearch.keyPick(only))
        assertEquals(null, AirportSearch.keyPick(emptyList()))
    }

    @Test
    fun cityWithOrWithoutDiacritics() {
        assertEquals("CUN", codes("cancun").first())
        assertEquals("CUN", codes("Cancún").first())
    }

    @Test
    fun multiWordCities() {
        assertEquals(listOf("JFK", "LGA"), codes("new york").take(2))
        assertEquals(listOf("CGH", "GRU"), codes("sao paulo").take(2))
    }

    @Test
    fun aWordOfTheName() {
        assertEquals("LHR", codes("heathrow").first())
    }

    @Test
    fun twoLettersArePrefixesOfTheCode() {
        val results = codes("ti")
        assertEquals(6, results.size)
        assertTrue(results.toString(), results.all { it.startsWith("TI") })
    }

    @Test
    fun noResults() {
        assertTrue(codes("").isEmpty())
        assertTrue(codes("   ").isEmpty())
        assertTrue(codes("zzzz").isEmpty())
    }

    @Test
    fun neverMoreThanSix() {
        for (query in listOf("a", "an", "san", "international", "united", "airport")) {
            assertTrue(query, codes(query).size <= 6)
        }
    }
}
