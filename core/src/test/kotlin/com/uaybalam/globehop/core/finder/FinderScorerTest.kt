package com.uaybalam.globehop.core.finder

import com.uaybalam.globehop.core.TestData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Month

class FinderScorerTest {
    private val airports = TestData.index

    private fun rank(vararg places: GuidePlace, answers: FinderAnswers) = FinderScorer.rank(Guide(places.toList()), airports, answers)

    private fun ids(ranking: Ranking) = ranking.places.map { it.place.id }

    // From Tijuana: San Diego 30 km and Los Angeles 205 km away (drives), San Francisco 1.4 h, Seattle 2.6 h,
    // Mexico City 3.4 h, Cancún 4.5 h, New York 5.4 h, Honolulu 5.8 h, Tokyo 11.8 h.
    private val sanDiego = testPlace("san-diego", "SAN")
    private val losAngeles = testPlace("los-angeles", "LAX")
    private val sanFrancisco = testPlace("san-francisco", "SFO")
    private val seattle = testPlace("seattle", "SEA")
    private val mexicoCity = testPlace("mexico-city", "MEX")
    private val cancun = testPlace("cancun", "CUN")
    private val newYork = testPlace("new-york", "JFK")
    private val honolulu = testPlace("honolulu", "HNL")
    private val tokyo = testPlace("tokyo", "HND")

    private val all = arrayOf(sanDiego, losAngeles, sanFrancisco, seattle, mexicoCity, cancun, newYork, honolulu, tokyo)

    @Test
    fun withoutFromThereAreNoPicks() {
        assertEquals(Ranking.EMPTY, rank(*all, answers = FinderAnswers()))
    }

    @Test
    fun placesADriveAwayAreLeftOut() {
        val ranking = rank(*all, answers = FinderAnswers(from = "TIJ"))
        assertFalse("san-diego" in ids(ranking))
        assertFalse("los-angeles" in ids(ranking))
        assertEquals(7, ranking.places.size)
        assertNull(ranking.limitH)
        assertFalse(ranking.relaxed)
    }

    @Test
    fun underFourHoursKeepsTheNearOnes() {
        val ranking = rank(*all, answers = FinderAnswers(from = "TIJ", reach = Reach.SHORT))
        assertEquals(setOf("san-francisco", "seattle", "mexico-city"), ids(ranking).toSet())
        assertEquals(4.0, ranking.limitH)
        assertFalse(ranking.relaxed)
    }

    @Test
    fun underFourHoursLooksFartherWhenTooFewAreInside() {
        val ranking = rank(sanFrancisco, cancun, newYork, honolulu, tokyo, answers = FinderAnswers(from = "TIJ", reach = Reach.SHORT))
        // One place under 4 h, so 6 h: San Francisco, Cancún, New York and Honolulu.
        assertEquals(setOf("san-francisco", "cancun", "new-york", "honolulu"), ids(ranking).toSet())
        assertEquals(6.0, ranking.limitH)
        assertTrue(ranking.relaxed)
    }

    @Test
    fun fourToEightHoursIsABandFirst() {
        val ranking = rank(*all, answers = FinderAnswers(from = "TIJ", reach = Reach.MID))
        assertEquals(setOf("cancun", "new-york", "honolulu"), ids(ranking).toSet())
        assertEquals(8.0, ranking.limitH)
        assertFalse(ranking.relaxed)
        // With fewer than three in the band, its lower bound goes.
        val relaxed = rank(sanFrancisco, seattle, cancun, tokyo, answers = FinderAnswers(from = "TIJ", reach = Reach.MID))
        assertEquals(setOf("san-francisco", "seattle", "cancun"), ids(relaxed).toSet())
        assertTrue(relaxed.relaxed)
    }

    @Test
    fun stylesAndMonthsDecideTheOrder() {
        val beach = testPlace("beach", "CUN", styles = mapOf(TripStyle.BEACHES to 3, TripStyle.CITIES to 0), great = setOf(1))
        val city = testPlace("city", "JFK", styles = mapOf(TripStyle.BEACHES to 0, TripStyle.CITIES to 3), great = setOf(4))
        val beachInJanuary = FinderAnswers(from = "TIJ", styles = setOf(TripStyle.BEACHES), months = setOf(Month.JANUARY))
        assertEquals(listOf("beach", "city"), ids(rank(beach, city, answers = beachInJanuary)))
        val cityInApril = FinderAnswers(from = "TIJ", styles = setOf(TripStyle.CITIES), months = setOf(Month.APRIL))
        assertEquals(listOf("city", "beach"), ids(rank(beach, city, answers = cityInApril)))
    }

    @Test
    fun eachPlaceKeepsItsBestChosenMonth() {
        val place = testPlace("tokyo", "HND", great = setOf(4))
        val ranking = rank(place, answers = FinderAnswers(from = "TIJ", months = setOf(Month.MARCH, Month.APRIL)))
        assertEquals(Month.APRIL, ranking.places.single().bestMonth)
    }

    @Test
    fun snowCountsOnlyInItsSeason() {
        val season = listOf(3, 3, 3, 1, 0, 0, 0, 0, 0, 0, 1, 3)
        val mountains = testPlace("mountains", "SEA", styles = mapOf(TripStyle.SNOW to 3), snowMonths = season, great = setOf(7))
        val city = testPlace("city", "SFO", styles = mapOf(TripStyle.SNOW to 0), great = setOf(1, 7))
        val inJanuary = FinderAnswers(from = "TIJ", styles = setOf(TripStyle.SNOW), months = setOf(Month.JANUARY))
        assertEquals(listOf("mountains", "city"), ids(rank(mountains, city, answers = inJanuary)))
        val inJuly = FinderAnswers(from = "TIJ", styles = setOf(TripStyle.SNOW), months = setOf(Month.JULY))
        val july = rank(mountains, city, answers = inJuly).places.associateBy { it.place.id }
        assertTrue(july.getValue("mountains").score < rank(mountains, city, answers = inJanuary).places.first().score)
    }

    @Test
    fun theNextWeatherBandCountsALittle() {
        val mild = testPlace("mild", "SEA", highs = List(12) { 20.0 })
        val warm = testPlace("warm", "MEX", highs = List(12) { 28.0 })
        val cool = testPlace("cool", "SFO", highs = List(12) { 10.0 })
        val answers = FinderAnswers(from = "TIJ", weather = WeatherWish.WARM)
        assertEquals(listOf("warm", "mild", "cool"), ids(rank(mild, warm, cool, answers = answers)))
    }

    @Test
    fun aLongWeekendPrefersAShortFlight() {
        val near = testPlace("near", "SEA")
        val far = testPlace("far", "HND", company = mapOf(Company.COUPLE to 3))
        val answers = FinderAnswers(from = "TIJ", company = Company.COUPLE, length = TripLength.LONG_WEEKEND)
        assertEquals(listOf("near", "far"), ids(rank(near, far, answers = answers)))
        assertEquals(listOf("far", "near"), ids(rank(near, far, answers = answers.copy(length = TripLength.TWO_WEEKS))))
    }

    @Test
    fun aTieGoesToTheNearerPlace() {
        assertEquals(listOf("seattle", "mexico-city"), ids(rank(mexicoCity, seattle, answers = FinderAnswers(from = "TIJ"))))
    }

    @Test
    fun somewhereCloserSkipsWhatsShownAndStaysNearer() {
        val ranking = rank(*all, answers = FinderAnswers(from = "TIJ"))
        val shown = ranking.places.filter { it.place.id in setOf("tokyo", "honolulu", "new-york") }
        assertEquals(listOf("san-francisco", "seattle", "mexico-city"), FinderScorer.closer(ranking, shown).map { it.place.id })
        val nearest = ranking.places.filter { it.place.id == "san-francisco" }
        assertTrue(FinderScorer.closer(ranking, nearest).isEmpty())
    }

    @Test
    fun picksComeThreeAtATime() {
        val ranking = rank(*all, answers = FinderAnswers(from = "TIJ"))
        assertEquals(3, ranking.pages)
        assertEquals(3, ranking.page(0).size)
        assertEquals(ranking.places.drop(3).take(3), ranking.page(1))
        assertEquals(1, ranking.page(2).size)
    }
}
