package com.uaybalam.globehop.core.finder

import com.uaybalam.globehop.core.itinerary.Meal
import com.uaybalam.globehop.core.itinerary.TimeOfDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Month

class IdeasCodecTest {
    private val guide = Guide(listOf(testPlace("tokyo", "HND"), testPlace("lisbon", "LIS")))

    private fun sight(title: String, slot: String, area: String?, extra: String = ""): String =
        "{\"title\":\"$title\",\"slot\":\"$slot\"" + (area?.let { ",\"area\":\"$it\"" } ?: "") + "$extra}"

    private fun meal(title: String, meal: String, area: String? = null, slot: String? = null, extra: String = ""): String {
        val at = slot ?: when (meal) {
            "breakfast" -> "morning"
            "lunch" -> "midday"
            else -> "evening"
        }
        return "{\"title\":\"$title\",\"slot\":\"$at\",\"meal\":\"$meal\"" + (area?.let { ",\"area\":\"$it\"" } ?: "") + "$extra}"
    }

    /** A place that keeps every rule: areas Old Town and Harbor, 10 sights, 4 picks of each meal (3 of them anywhere). */
    private fun valid(): MutableList<String> {
        val ideas = mutableListOf<String>()
        listOf("morning", "morning", "late_morning", "early_morning", "midday", "afternoon", "afternoon", "midday", "evening", "night")
            .forEachIndexed { i, slot -> ideas += sight("Sight $i", slot, if (i % 2 == 0) "Old Town" else "Harbor") }
        for (kind in listOf("breakfast", "lunch", "dinner")) {
            repeat(3) { ideas += meal("Pick ${kind.first()}$it", kind) }
            ideas += meal("Pick ${kind.first()}3", kind, area = "Old Town")
        }
        return ideas
    }

    private fun place(id: String, ideas: List<String>) = "\"$id\":[" + ideas.joinToString(",") + "]"

    private fun areas(id: String, vararg names: String) = "\"$id\":[" + names.joinToString(",") { "\"$it\"" } + "]"

    private fun file(areas: List<String>, places: List<String>, version: Int = 2) =
        "{\"version\":$version,\"areas\":{${areas.joinToString(",")}},\"ideas\":{${places.joinToString(",")}}}"

    private fun errors(text: String): List<String> = (IdeasCodec.decode(text, guide) as IdeasFile.Invalid).errors

    @Test
    fun aValidFileDecodesInItsOrder() {
        val tokyo =
            valid().apply {
                this[0] =
                    "{\"title\":\" Hanami in Shinjuku Gyoen \",\"note\":\"Late March\",\"slot\":\"midday\",\"style\":\"nature\"," +
                    "\"months\":[3,4],\"area\":\"Old Town\",\"extra\":1}"
                add(sight("Day trip to Kamakura", "late_morning", "Harbor", ",\"dayTrip\":true"))
            }
        val text = file(listOf(areas("lisbon", "Old Town", "Harbor"), areas("tokyo", "Old Town", "Harbor")), listOf(place("lisbon", valid()), place("tokyo", tokyo)))
        val ideas = (IdeasCodec.decode(text, guide) as IdeasFile.Ok).ideas
        assertEquals(listOf("lisbon", "tokyo"), ideas.keys.toList())
        val hanami = ideas.getValue("tokyo")[0]
        assertEquals(Idea("Hanami in Shinjuku Gyoen", "Late March", TimeOfDay.MIDDAY, TripStyle.NATURE, setOf(Month.MARCH, Month.APRIL), area = "Old Town"), hanami)
        assertTrue(hanami.inSeason(Month.APRIL))
        assertTrue(!hanami.inSeason(Month.JULY))
        assertTrue(ideas.getValue("tokyo")[1].inSeason(Month.JULY))
        assertEquals(true, ideas.getValue("tokyo").last().dayTrip)
        // A meal pick keeps its meal, and an area only when it's tied to one.
        val lunches = ideas.getValue("lisbon").filter { it.meal == Meal.LUNCH }
        assertEquals(listOf(null, null, null, "Old Town"), lunches.map { it.area })
        assertEquals(TimeOfDay.MIDDAY, lunches.first().slot)
    }

    @Test
    fun everyRuleIsReportedWithItsPath() {
        val long = "x".repeat(61)
        val longArea = "a".repeat(25)
        val tokyo =
            valid().apply {
                remove(sight("Sight 9", "night", "Harbor"))
                remove(meal("Pick b0", "breakfast"))
                this[indexOf(meal("Pick d0", "dinner"))] = meal("Pick d0", "dinner", area = "Harbor")
            }
        val lisbon =
            listOf(
                sight(long, "morning", "Old Town"),
                sight("Odd slot", "brunch", "Old Town"),
                "{\"title\":\"Odd slot\",\"note\":\"${"y".repeat(41)}\",\"slot\":\"night\",\"style\":\"golf\",\"area\":\"Harbor\"}",
                sight("Months back", "night", "Harbor", ",\"months\":[4,3]"),
                sight("No months", "night", "Harbor", ",\"months\":[]"),
                sight(" ", "night", "Harbor", ",\"months\":[13]"),
                sight("Nowhere", "morning", null),
                sight("On the moon", "morning", "Moon"),
                sight("Evening trip", "evening", "Harbor", ",\"dayTrip\":true"),
                meal("Second breakfast", "elevenses"),
                meal("Early bite", "lunch", slot = "morning"),
                meal("Trip supper", "dinner", extra = ",\"dayTrip\":true"),
                sight("Trip A", "morning", "Old Town", ",\"dayTrip\":true"),
                sight("Trip B", "morning", "Old Town", ",\"dayTrip\":true"),
                sight("Trip C", "early_morning", "Old Town", ",\"dayTrip\":true"),
            )
        val text =
            file(
                listOf(
                    areas("paris", "Old Town", "Harbor"),
                    areas("tokyo", "Old Town", "Harbor"),
                    areas("lisbon", "Old Town", "Harbor", "Old town", "", longArea),
                    areas("seoul", "Old Town", "Harbor"),
                ),
                listOf(place("paris", valid()), place("tokyo", tokyo), place("lisbon", lisbon)),
                version = 1,
            )
        assertEquals(
            listOf(
                "version: must be 2",
                "ideas.paris: not a guide place",
                "ideas.tokyo: 9 sights, not 10–20",
                "ideas.tokyo: 3 breakfast picks, not 4–8",
                "ideas.tokyo: 2 year-round breakfast picks with no area, not 3 or more",
                "ideas.tokyo: 2 year-round dinner picks with no area, not 3 or more",
                "areas.lisbon[2]: \"Old town\" twice",
                "areas.lisbon[3]: blank",
                "areas.lisbon[4]: over 24",
                "ideas.lisbon[0].title: over 60",
                "ideas.lisbon[1].slot: \"brunch\" isn't a time of day",
                "ideas.lisbon[2].note: over 40",
                "ideas.lisbon[2].style: \"golf\" isn't a trip style",
                "ideas.lisbon[2].title: \"Odd slot\" twice",
                "ideas.lisbon[3].months: not ascending",
                "ideas.lisbon[4].months: empty",
                "ideas.lisbon[5].title: blank",
                "ideas.lisbon[5].months: not 1–12",
                "ideas.lisbon[6].area: a sight needs one",
                "ideas.lisbon[7].area: \"Moon\" isn't one of the place's areas",
                "ideas.lisbon[8].dayTrip: a day trip starts in the morning",
                "ideas.lisbon[9].meal: \"elevenses\" isn't a meal",
                "ideas.lisbon[10].slot: a lunch is at midday",
                "ideas.lisbon[11].dayTrip: a meal isn't a day trip",
                "ideas.lisbon: 4 day trips, over 2",
                "ideas.lisbon: 0 breakfast picks, not 4–8",
                "ideas.lisbon: 0 year-round breakfast picks with no area, not 3 or more",
                "ideas.lisbon: 1 lunch picks, not 4–8",
                "ideas.lisbon: 1 year-round lunch picks with no area, not 3 or more",
                "ideas.lisbon: 1 dinner picks, not 4–8",
                "ideas.lisbon: 1 year-round dinner picks with no area, not 3 or more",
                "areas.lisbon: \"Old town\" has no sight",
                "areas.lisbon: \"\" has no sight",
                "areas.lisbon: \"$longArea\" has no sight",
                "areas.seoul: no ideas",
            ),
            errors(text),
        )
    }

    @Test
    fun aPlaceNeedsItsAreas() {
        val text = file(emptyList(), listOf(place("lisbon", valid())))
        val errors = errors(text)
        assertEquals("areas.lisbon: 0 areas, not 2–10", errors.first())
        assertTrue(errors.contains("ideas.lisbon[0].area: \"Old Town\" isn't one of the place's areas"))
    }

    @Test
    fun aFileThatIsntJsonIsInvalid() {
        assertEquals(listOf("json"), errors("not json"))
        assertEquals(listOf("ideas: none"), errors(file(emptyList(), emptyList())))
    }
}
