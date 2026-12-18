package com.uaybalam.worldhop.data.finder

import com.uaybalam.worldhop.core.airports.AirportCodec
import com.uaybalam.worldhop.core.airports.AirportIndex
import com.uaybalam.worldhop.core.airports.AirportsState
import com.uaybalam.worldhop.core.airports.Tier
import com.uaybalam.worldhop.core.config.FinderConfig
import com.uaybalam.worldhop.core.config.LandmarkConfig
import com.uaybalam.worldhop.core.config.ShelfConfig
import com.uaybalam.worldhop.core.finder.Company
import com.uaybalam.worldhop.core.finder.FinderAnswers
import com.uaybalam.worldhop.core.finder.FinderScorer
import com.uaybalam.worldhop.core.finder.Guide
import com.uaybalam.worldhop.core.finder.GuideCodec
import com.uaybalam.worldhop.core.finder.GuideFile
import com.uaybalam.worldhop.core.finder.Reach
import com.uaybalam.worldhop.core.finder.TripLength
import com.uaybalam.worldhop.core.finder.TripStyle
import com.uaybalam.worldhop.core.finder.WeatherWish
import com.uaybalam.worldhop.core.landmarks.LandmarkCodec
import com.uaybalam.worldhop.core.landmarks.LandmarkManifest
import com.uaybalam.worldhop.core.landmarks.ShelfCodec
import com.uaybalam.worldhop.core.landmarks.ShelfManifest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.Month

/**
 * Chupi's guide as the app ships it (D56) follows GuideCodec's rules against the airport data and the shelf: every
 * airport is in airports.tsv, and each landmark city is one place, flying into one of the city's airports.
 */
class BundledFinderGuideTest {
    private val airports: AirportIndex by lazy {
        val state = AirportCodec.load(File("src/main/assets/data/airports.tsv").readText())
        assertTrue(state.toString(), state is AirportsState.Ready)
        (state as AirportsState.Ready).index
    }

    private val guide: Guide by lazy {
        val dir = File("src/main/assets/" + LandmarkConfig.ASSET_DIR)
        val manifest = LandmarkCodec.decode(File(dir, LandmarkConfig.MANIFEST_FILE).readText())
        assertTrue(manifest.toString(), manifest is LandmarkManifest.Ok)
        val shelf = ShelfCodec.decode(File(dir, ShelfConfig.FILE).readText(), (manifest as LandmarkManifest.Ok).catalog)
        assertTrue(shelf.toString(), shelf is ShelfManifest.Ok)
        val text = File("src/main/assets/${FinderConfig.DIR}/${FinderConfig.FILE}").readText()
        val file = GuideCodec.decode(text, airports, (shelf as ShelfManifest.Ok).catalog)
        assertTrue(file.toString(), file is GuideFile.Ok)
        (file as GuideFile.Ok).guide
    }

    @Test
    fun theShippedGuide() {
        assertEquals(60, guide.places.size)
        assertEquals(22, guide.places.count { it.shelf != null })
        assertEquals("HND", guide.place("tokyo")!!.iata)
        assertEquals("YYC", guide.place("banff")!!.iata)
        for (place in guide.places) {
            assertTrue("${place.id} flies into ${place.iata}, not a main airport", airports[place.iata]!!.tier == Tier.T1)
        }
    }

    @Test
    fun picksFromTijuanaLeaveOutWhatsADrive() {
        val answers =
            FinderAnswers(
                from = "TIJ",
                company = Company.COUPLE,
                reach = Reach.ANYWHERE,
                styles = setOf(TripStyle.CITIES, TripStyle.FOOD, TripStyle.HISTORY),
                weather = WeatherWish.MILD,
                months = setOf(Month.MARCH, Month.APRIL),
                length = TripLength.WEEK,
            )
        val ranking = FinderScorer.rank(guide, airports, answers)
        assertEquals(FinderConfig.PICKS, ranking.page(0).size)
        assertTrue(ranking.places.none { it.place.id == "tijuana" || it.place.id == "los-angeles" })
        assertTrue(ranking.places.all { it.km >= FinderConfig.MIN_TRIP_KM })
    }

    @Test
    fun everyStyleHasPicksFromAFarAirport() {
        for (style in TripStyle.entries) {
            val answers = FinderAnswers(from = "TIJ", styles = setOf(style), reach = Reach.ANYWHERE, anyTime = true)
            val picks = FinderScorer.rank(guide, airports, answers).page(0)
            assertEquals("$style", FinderConfig.PICKS, picks.size)
            assertTrue("$style's best pick (${picks.first().place.id}) isn't strong in it", picks.first().place.style(style) >= 2)
        }
    }
}
