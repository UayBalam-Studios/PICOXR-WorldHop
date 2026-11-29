package com.uaybalam.globehop.core.finder

import com.uaybalam.globehop.core.itinerary.TimeOfDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Month

class IdeasCodecTest {
    private val guide = Guide(listOf(testPlace("tokyo", "HND"), testPlace("lisbon", "LIS")))

    /** [count] ideas for [id], the first one seasonal and noted. */
    private fun place(id: String, count: Int = 10, idea: (Int) -> String = { "{\"title\":\"Idea $it\",\"slot\":\"morning\"}" }): String =
        "\"$id\":[" + (0 until count).joinToString(",", transform = idea) + "]"

    private fun file(vararg places: String, version: Int = 1) = "{\"version\":$version,\"ideas\":{${places.joinToString(",")}}}"

    private fun errors(text: String): List<String> = (IdeasCodec.decode(text, guide) as IdeasFile.Invalid).errors

    @Test
    fun aValidFileDecodesInItsOrder() {
        val text =
            file(
                place("lisbon"),
                place("tokyo") { index ->
                    if (index == 0) {
                        "{\"title\":\" Hanami in Shinjuku Gyoen \",\"note\":\"Late March\",\"slot\":\"midday\",\"style\":\"nature\",\"months\":[3,4],\"extra\":1}"
                    } else {
                        "{\"title\":\"Idea $index\",\"slot\":\"evening\"}"
                    }
                },
            )
        val ideas = (IdeasCodec.decode(text, guide) as IdeasFile.Ok).ideas
        assertEquals(listOf("lisbon", "tokyo"), ideas.keys.toList())
        assertEquals(Idea("Hanami in Shinjuku Gyoen", "Late March", TimeOfDay.MIDDAY, TripStyle.NATURE, setOf(Month.MARCH, Month.APRIL)), ideas.getValue("tokyo")[0])
        assertTrue(ideas.getValue("tokyo")[0].inSeason(Month.APRIL))
        assertTrue(!ideas.getValue("tokyo")[0].inSeason(Month.JULY))
        assertTrue(ideas.getValue("tokyo")[1].inSeason(Month.JULY))
    }

    @Test
    fun everyRuleIsReportedWithItsPath() {
        val long = "x".repeat(61)
        val text =
            file(
                place("paris"),
                place("tokyo", count = 9),
                place("lisbon") { index ->
                    when (index) {
                        0 -> "{\"title\":\"$long\",\"slot\":\"morning\"}"
                        1 -> "{\"title\":\"Idea 2\",\"slot\":\"brunch\"}"
                        2 -> "{\"title\":\"Idea 2\",\"note\":\"${"y".repeat(41)}\",\"slot\":\"night\",\"style\":\"golf\"}"
                        3 -> "{\"title\":\"Idea 3\",\"slot\":\"night\",\"months\":[4,3]}"
                        4 -> "{\"title\":\"Idea 4\",\"slot\":\"night\",\"months\":[]}"
                        5 -> "{\"title\":\" \",\"slot\":\"night\",\"months\":[13]}"
                        else -> "{\"title\":\"Idea $index\",\"slot\":\"morning\"}"
                    }
                },
                version = 2,
            )
        assertEquals(
            listOf(
                "version: must be 1",
                "ideas.paris: not a guide place",
                "ideas.tokyo: 9 ideas, not 10–20",
                "ideas.lisbon[0].title: over 60",
                "ideas.lisbon[1].slot: \"brunch\" isn't a time of day",
                "ideas.lisbon[2].note: over 40",
                "ideas.lisbon[2].style: \"golf\" isn't a trip style",
                "ideas.lisbon[2].title: \"Idea 2\" twice",
                "ideas.lisbon[3].months: not ascending",
                "ideas.lisbon[4].months: empty",
                "ideas.lisbon[5].title: blank",
                "ideas.lisbon[5].months: not 1–12",
            ),
            errors(text),
        )
    }

    @Test
    fun aFileThatIsntJsonIsInvalid() {
        assertEquals(listOf("json"), errors("not json"))
        assertEquals(listOf("ideas: none"), errors(file()))
    }
}
