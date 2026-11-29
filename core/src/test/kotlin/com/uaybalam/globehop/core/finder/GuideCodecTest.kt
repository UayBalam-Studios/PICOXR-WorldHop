package com.uaybalam.globehop.core.finder

import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.airports.AirportKind
import com.uaybalam.globehop.core.airports.Tier
import com.uaybalam.globehop.core.landmarks.CityAirport
import com.uaybalam.globehop.core.landmarks.Landmark
import com.uaybalam.globehop.core.landmarks.ShelfCatalog
import com.uaybalam.globehop.core.landmarks.ShelfCity
import com.uaybalam.globehop.core.landmarks.ShelfRegion
import com.uaybalam.globehop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Month
import java.time.MonthDay

class GuideCodecTest {
    private val styles = """{"beaches":0,"cities":3,"nature":1,"food":3,"history":2,"snow":0}"""
    private val who = """{"solo":3,"couple":3,"family":2,"friends":3}"""
    private val months = "[1,1,3,3,2,0,0,0,1,2,3,1]"
    private val highs = "[10,11,14,19,23,26,30,31,27,22,17,12]"

    private fun place(
        id: String = "tokyo",
        name: String = "Tokyo",
        country: String = "Japan",
        iata: String = "HND",
        shelf: String? = "tokyo",
        styles: String = this.styles,
        who: String = this.who,
        months: String = this.months,
        snowMonths: String? = null,
        highs: String = this.highs,
        peaks: String = """{"from":"03-25","to":"04-05","what":"cherry blossoms"}""",
        pitch: String = "Ramen, sushi and old temples, with cherry blossoms each spring.",
    ): String {
        val shelfField = shelf?.let { ""","shelf":"$it"""" }.orEmpty()
        val snowField = snowMonths?.let { ""","snowMonths":$it""" }.orEmpty()
        return """{"id":"$id","name":"$name","country":"$country","iata":"$iata"$shelfField,"styles":$styles,"who":$who,""" +
            """"months":$months$snowField,"highs":$highs,"peaks":[$peaks],"pitch":"$pitch"}"""
    }

    private fun guide(vararg places: String = arrayOf(place()), version: Int = 1) = """{"version":$version,"places":[${places.joinToString(",")}]}"""

    private fun errors(text: String, airports: AirportIndex? = null, shelf: ShelfCatalog? = null): List<String> =
        (GuideCodec.decode(text, airports, shelf) as GuideFile.Invalid).errors

    private fun airport(iata: String, city: String) = Airport(iata, "", Tier.T1, AirportKind.LARGE, 0.0, 0.0, city, city, "JP", "Japan", "")

    private val airports = AirportIndex(listOf(airport("HND", "Tokyo"), airport("NRT", "Narita"), airport("KIX", "Osaka")))

    private val shelf =
        ShelfCatalog(
            listOf(
                ShelfCity(
                    id = "tokyo",
                    name = "Tokyo",
                    place = "Tokyo, Japan",
                    region = ShelfRegion.ASIA,
                    airports = listOf(CityAirport("HND", ""), CityAirport("NRT", "")),
                    landmarks = listOf(Landmark("tokyo-tower", "Tokyo Tower", "models/TokyoTower.glb", 2.0, 0.01, Vec3(0.0, 0.0, -3.0), 0.0)),
                ),
            ),
            emptyMap(),
        )

    @Test
    fun aPlaceDecodesWithEveryField() {
        val tokyo = (GuideCodec.decode(guide(), airports, shelf) as GuideFile.Ok).guide.places.single()
        assertEquals("tokyo", tokyo.id)
        assertEquals("HND", tokyo.iata)
        assertEquals("tokyo", tokyo.shelf)
        assertEquals(3, tokyo.style(TripStyle.CITIES))
        assertEquals(0, tokyo.style(TripStyle.SNOW))
        assertEquals(2, tokyo.company(Company.FAMILY))
        assertEquals(3, tokyo.season(Month.APRIL))
        assertEquals(Climate.COOL, tokyo.climate(Month.MARCH))
        assertEquals(Climate.MILD, tokyo.climate(Month.APRIL))
        assertEquals(Climate.WARM, tokyo.climate(Month.JULY))
        assertNull(tokyo.snowMonths)
        assertEquals(listOf(Peak(MonthDay.of(3, 25), MonthDay.of(4, 5), "cherry blossoms")), tokyo.peaks)
        assertEquals("Ramen, sushi and old temples, with cherry blossoms each spring.", tokyo.pitch)
    }

    @Test
    fun eachRuleHasItsError() {
        val broken =
            place(
                id = "Tokyo City",
                name = " ",
                country = "A country whose name runs far too long",
                iata = "hnd",
                shelf = "Tokyo",
                styles = """{"beaches":0,"cities":4,"nature":1,"food":3,"history":2,"sun":1}""",
                who = """{"solo":3,"couple":3,"family":2}""",
                months = "[1,1,2,2,2,0,0,0,1,2,2]",
                highs = "[10,11,14,19,23,26,30,31,27,22,17,99]",
                peaks = """{"from":"3-25","to":"02-30","what":""}""",
                pitch = "",
            )
        assertEquals(
            listOf(
                "places[0].id: not a lowercase slug",
                "places[0].name: blank",
                "places[0].country: longer than 32",
                "places[0].iata: not an IATA code",
                "places[0].shelf: not a lowercase slug",
                "places[0].styles: missing snow",
                "places[0].styles: unknown sun",
                "places[0].styles: not 0–3",
                "places[0].who: missing friends",
                "places[0].months: not 12 months",
                "places[0].highs: not between -30.0 and 50.0 °C",
                "places[0].peaks[0].from: not a MM-DD date",
                "places[0].peaks[0].to: not a MM-DD date",
                "places[0].peaks[0].what: blank",
                "places[0].pitch: blank",
            ),
            errors(guide(broken)),
        )
    }

    @Test
    fun aPlaceNeedsAGreatMonth() {
        assertEquals(listOf("places[0].months: no great month"), errors(guide(place(months = "[1,1,2,2,2,0,0,0,1,2,2,1]"))))
    }

    @Test
    fun theSnowSeasonComesWithASnowScoreOfTwoOrMore() {
        val snowy = """{"beaches":0,"cities":1,"nature":3,"food":1,"history":0,"snow":3}"""
        val season = "[3,3,3,2,0,0,0,0,0,0,1,3]"
        assertEquals(
            listOf("places[0].snowMonths: needed when the snow score is 2 or more"),
            errors(guide(place(styles = snowy, shelf = null))),
        )
        assertEquals(
            listOf("places[0].snowMonths: only when the snow score is 2 or more"),
            errors(guide(place(snowMonths = season, shelf = null))),
        )
        val ok = (GuideCodec.decode(guide(place(styles = snowy, snowMonths = season, shelf = null))) as GuideFile.Ok).guide.places.single()
        assertEquals(3, ok.season(Month.JANUARY, snow = true))
        assertEquals(1, ok.season(Month.JANUARY, snow = false))
    }

    @Test
    fun idsAirportsAndCitiesAreEachUsedOnce() {
        val text = guide(place(), place(id = "tokyo-2", shelf = "tokyo"))
        assertEquals(
            listOf(
                "places[1].iata: HND is tokyo's too",
                "places[1].shelf: tokyo is tokyo's too",
            ),
            errors(text),
        )
        assertEquals(listOf("places[1].id: used twice"), errors(guide(place(), place(iata = "KIX", shelf = null))))
    }

    @Test
    fun airportsAndLandmarkCitiesAreCheckedWhenGiven() {
        assertEquals(listOf("places[0].iata: ZZQ isn't in airports.tsv"), errors(guide(place(iata = "ZZQ", shelf = null)), airports))
        assertEquals(listOf("places[0].shelf: kyoto isn't a landmark city"), errors(guide(place(shelf = "kyoto")), airports, shelf))
        assertEquals(listOf("places[0].iata: not one of tokyo's airports"), errors(guide(place(iata = "KIX")), airports, shelf))
        // Narita is one of the city's airports, though not its first.
        assertTrue(GuideCodec.decode(guide(place(iata = "NRT")), airports, shelf) is GuideFile.Ok)
    }

    @Test
    fun theVersionAndThePlacesAreChecked() {
        assertEquals(listOf("version: must be 1"), errors(guide(version = 2)))
        assertEquals(listOf("places: not 1–120 places"), errors("""{"version":1,"places":[]}"""))
    }

    @Test
    fun notJsonIsCorrupt() {
        assertEquals(listOf("json"), errors("{"))
        assertEquals(listOf("json"), errors(guide(place(months = "[1,1,3.5,3,2,0,0,0,1,2,3,1]"))))
    }

    @Test
    fun februaryTwentyNinthIsNotADayEveryYear() {
        assertNull(monthDay("02-29"))
        assertEquals(MonthDay.of(2, 28), monthDay("02-28"))
        assertNull(monthDay("13-01"))
    }

    @Test
    fun aPeakMayWrapTheYearsEnd() {
        val lights = Peak(MonthDay.of(12, 20), MonthDay.of(1, 10), "lights")
        assertTrue(lights.contains(MonthDay.of(12, 25)))
        assertTrue(lights.contains(MonthDay.of(1, 5)))
        assertFalse(lights.contains(MonthDay.of(6, 1)))
        val blossoms = Peak(MonthDay.of(3, 25), MonthDay.of(4, 5), "cherry blossoms")
        assertTrue(blossoms.contains(MonthDay.of(4, 5)))
        assertFalse(blossoms.contains(MonthDay.of(4, 6)))
    }

    @Test
    fun highsFallInThreeBands() {
        assertEquals(Climate.WARM, climateOf(25.0))
        assertEquals(Climate.MILD, climateOf(24.9))
        assertEquals(Climate.MILD, climateOf(16.0))
        assertEquals(Climate.COOL, climateOf(15.9))
    }
}
