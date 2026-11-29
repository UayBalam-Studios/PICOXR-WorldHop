package com.uaybalam.globehop.data.finder

import com.uaybalam.globehop.core.config.FinderConfig
import com.uaybalam.globehop.core.finder.GuideCodec
import com.uaybalam.globehop.core.finder.GuideFile
import com.uaybalam.globehop.core.finder.GuidePlanner
import com.uaybalam.globehop.core.finder.IdeasCodec
import com.uaybalam.globehop.core.finder.IdeasFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

/**
 * Chupi's ideas as the app ships them (D57) follow IdeasCodec's rules against the guide, every guide place has some, and
 * a plan made from them offline fills its days: a long weekend or a week anywhere has an idea every day, never a free day.
 */
class BundledIdeasTest {
    private val guide by lazy {
        val file = GuideCodec.decode(File("src/main/assets/${FinderConfig.DIR}/${FinderConfig.FILE}").readText())
        assertTrue(file.toString(), file is GuideFile.Ok)
        (file as GuideFile.Ok).guide
    }

    private val ideas by lazy {
        val file = IdeasCodec.decode(File("src/main/assets/${FinderConfig.DIR}/${FinderConfig.IDEAS_FILE}").readText(), guide)
        assertTrue(file.toString(), file is IdeasFile.Ok)
        (file as IdeasFile.Ok).ideas
    }

    @Test
    fun everyGuidePlaceHasIdeasInTheGuidesOrder() {
        assertEquals(guide.places.map { it.id }, ideas.keys.toList())
    }

    @Test
    fun aLongWeekendOrAWeekAnywhereHasAnIdeaEveryDay() {
        // In each season, Friday to Monday (Day 1 from midday, two full days, a morning before the flight home) and
        // Saturday to Saturday, the finder's long weekend and week.
        val weekends = listOf(LocalDate.of(2027, 1, 8), LocalDate.of(2027, 4, 9), LocalDate.of(2027, 7, 9), LocalDate.of(2027, 10, 8))
        val trips = weekends.map { it to 4 } + weekends.map { it.plusDays(1) to 8 }
        for (place in guide.places) {
            for ((start, length) in trips) {
                val days = GuidePlanner.days(place.name, ideas.getValue(place.id), start, days = length, departureDay = length, seed = 0)
                val free = GuidePlanner.FREE_DAY.format(place.name)
                assertTrue("${place.id} from $start: ${days.map { day -> day.map { it.title } }}", days.all { day -> day.isNotEmpty() && day.none { it.title == free } })
            }
        }
    }
}
