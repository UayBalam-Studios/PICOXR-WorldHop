package com.uaybalam.worldhop.l10n

import com.uaybalam.worldhop.core.finder.GuideLines
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/** The offline planner's lines come from the strings (D59); in English they're GuidePlanner's own, so D58's plans stay. */
class GuideLinesStringsTest {
    @Test
    fun theEnglishStringsAreTheEnglishPlansLines() {
        val strings = StringsXml.read(File("src/main/res/values/strings.xml"))
        fun line(name: String) = strings.value(name).replace("%1\$s", "%s")
        val fromStrings =
            GuideLines(
                freeDay = line("guide_free_day"),
                checkIn = line("guide_check_in"),
                checkOut = line("guide_check_out"),
                checkOutNote = line("guide_check_out_note"),
                breakfastAnywhere = line("guide_breakfast_anywhere"),
                lunchIn = line("guide_lunch_in"),
                lunchAnywhere = line("guide_lunch_anywhere"),
                dinnerIn = line("guide_dinner_in"),
            )
        assertEquals(GuideLines.EN, fromStrings)
        assertEquals(", ", strings.value("list_separator"))
        assertEquals(" · ", strings.value("dot_separator"))
        assertEquals("en", strings.value("ui_language"))
    }
}
