package com.uaybalam.worldhop.core.l10n

import com.uaybalam.worldhop.core.finder.Guide
import com.uaybalam.worldhop.core.finder.Idea
import com.uaybalam.worldhop.core.finder.Peak
import com.uaybalam.worldhop.core.finder.testPlace
import com.uaybalam.worldhop.core.itinerary.Meal
import com.uaybalam.worldhop.core.itinerary.TimeOfDay
import com.uaybalam.worldhop.core.landmarks.CityAirport
import com.uaybalam.worldhop.core.landmarks.Landmark
import com.uaybalam.worldhop.core.landmarks.ShelfCatalog
import com.uaybalam.worldhop.core.landmarks.ShelfCity
import com.uaybalam.worldhop.core.landmarks.ShelfRegion
import com.uaybalam.worldhop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.MonthDay

class OverlaysTest {
    private fun cell(zh: String, en: String) = "{\"zh\":\"$zh\",\"src\":\"${SourceHash.of(en)}\"}"

    private val tokyo = testPlace("tokyo", "HND", peaks = listOf(Peak(MonthDay.of(3, 25), MonthDay.of(4, 5), "cherry blossoms")), shelf = "tokyo")

    @Test
    fun theGuideTakesItsChineseAndCountsWhatsMissingOrStale() {
        val text =
            "{\"version\":1,\"language\":\"zh-Hans\",\"places\":{\"tokyo\":{\"name\":${cell("东京", tokyo.name)}," +
                "\"country\":{\"zh\":\"日本\",\"src\":\"00000000\"},\"peaks\":[${cell("樱花", "cherry blossoms")}]}}}"
        val overlay = (Overlays.decodeGuide(text) as OverlayFile.Ok).value
        val (guide, report) = Overlays.applyGuide(Guide(listOf(tokyo)), overlay)
        val place = guide.places.single()
        assertEquals("东京", place.name)
        assertEquals("日本", place.country)
        assertEquals("樱花", place.peaks.single().what)
        // The pitch has no Chinese: it stays English. The country's was made from other English.
        assertEquals(tokyo.pitch, place.pitch)
        assertEquals(3, report.applied)
        assertEquals(listOf("place|tokyo|pitch"), report.missing)
        assertEquals(listOf("place|tokyo|country"), report.stale)
        assertTrue(!report.complete)
        // The rest of the place doesn't change.
        assertEquals(tokyo.copy(name = "东京", country = "日本", peaks = listOf(tokyo.peaks.single().copy(what = "樱花"))), place)
    }

    @Test
    fun ideasKeepTheirEnglishTitleAsKeyAndAreaForThePlanner() {
        val ideas =
            mapOf(
                "tokyo" to
                    listOf(
                        Idea("Senso-ji at dawn", "Go early", TimeOfDay.EARLY_MORNING, null, null, area = "Asakusa"),
                        Idea("Standing sushi bar", null, TimeOfDay.EVENING, null, null, area = "Asakusa", meal = Meal.DINNER),
                    ),
            )
        val text =
            "{\"version\":1,\"language\":\"zh-Hans\",\"areas\":{\"tokyo\":{\"Asakusa\":${cell("浅草", "Asakusa")}}}," +
                "\"ideas\":{\"tokyo\":{\"Senso-ji at dawn\":{\"title\":${cell("清晨的浅草寺", "Senso-ji at dawn")},\"note\":${cell("早点去", "Go early")}}}}}"
        val overlay = (Overlays.decodeIdeas(text) as OverlayFile.Ok).value
        val (out, report) = Overlays.applyIdeas(ideas, overlay)
        val (sensoji, sushi) = out.getValue("tokyo")
        assertEquals("清晨的浅草寺", sensoji.title)
        assertEquals("Senso-ji at dawn", sensoji.key)
        assertEquals("早点去", sensoji.note)
        assertEquals("Asakusa", sensoji.area)
        assertEquals("浅草", sensoji.shownArea)
        assertTrue(sensoji.isTitled("Senso-ji at dawn") && sensoji.isTitled("清晨的浅草寺"))
        // The dinner pick has no Chinese title yet; its area still reads Chinese, counted once.
        assertEquals("Standing sushi bar", sushi.title)
        assertEquals("浅草", sushi.areaLabel)
        // Senso-ji's title and note, and the area once.
        assertEquals(3, report.applied)
        assertEquals(listOf("idea|tokyo|Standing sushi bar|title"), report.missing)
    }

    @Test
    fun theShelfGetsItsChineseBesideTheEnglish() {
        val needle = Landmark("space-needle", "Space Needle", "models/SpaceNeedle.glb", 2.0, 0.01, Vec3(0.9, 0.0, -3.0), 0.0)
        val seattle = ShelfCity("seattle", "Seattle", "Seattle, Washington, USA", ShelfRegion.AMERICAS, listOf(CityAirport("SEA", "Seattle–Tacoma"), CityAirport("BFI", "")), listOf(needle))
        val catalog = ShelfCatalog(listOf(seattle), mapOf("space-needle" to "Built for the 1962 World's Fair"))
        val text =
            "{\"version\":1,\"language\":\"zh-Hans\",\"cities\":{\"seattle\":{\"name\":${cell("西雅图", "Seattle")},\"place\":${cell("美国华盛顿州西雅图", seattle.place)}," +
                "\"labels\":{\"SEA\":${cell("西塔科", "Seattle–Tacoma")}}}},\"landmarks\":{\"space-needle\":${cell("太空针塔", "Space Needle")}}," +
                "\"facts\":{\"space-needle\":${cell("为 1962 年世界博览会而建", "Built for the 1962 World's Fair")}}}"
        val overlay = (Overlays.decodeShelf(text) as OverlayFile.Ok).value
        val (out, report) = Overlays.applyShelf(catalog, overlay)
        val city = out.cities.single()
        assertEquals("Seattle", city.name)
        assertEquals("西雅图", city.shownName)
        assertEquals("美国华盛顿州西雅图", city.shownPlace)
        assertEquals("西塔科", city.airports[0].shownLabel)
        // A blank label means the airport's own name: nothing to translate.
        assertNull(city.airports[1].labelZh)
        assertEquals("太空针塔", city.lead.shownName)
        assertEquals("为 1962 年世界博览会而建", out.fact("space-needle"))
        assertTrue(report.complete)
        assertEquals(5, report.applied)
    }

    @Test
    fun brokenFilesSayWhy() {
        assertEquals(listOf("json"), (Overlays.decodeGuide("not json") as OverlayFile.Invalid).errors)
        val errors =
            (Overlays.decodeShelf("{\"version\":2,\"language\":\"zh-Hant\",\"landmarks\":{\"a\":{\"zh\":\" \",\"src\":\"12345678\"},\"b\":{\"zh\":\"乙\",\"src\":\"xyz\"}}}") as OverlayFile.Invalid)
                .errors
        assertEquals(listOf("version: must be 1", "language: must be zh-Hans", "landmarks.a.zh: blank", "landmarks.b.src: not 8 hex digits"), errors)
    }
}
