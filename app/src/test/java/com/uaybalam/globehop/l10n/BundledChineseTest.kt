package com.uaybalam.globehop.l10n

import com.uaybalam.globehop.core.airports.AirportCodec
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.airports.AirportNamesCodec
import com.uaybalam.globehop.core.airports.AirportsState
import com.uaybalam.globehop.core.airports.Tier
import com.uaybalam.globehop.core.config.AirportConfig
import com.uaybalam.globehop.core.config.FinderConfig
import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.core.config.LandmarkConfig
import com.uaybalam.globehop.core.config.ShelfConfig
import com.uaybalam.globehop.core.finder.Guide
import com.uaybalam.globehop.core.finder.GuideCodec
import com.uaybalam.globehop.core.finder.GuideFile
import com.uaybalam.globehop.core.finder.GuideLines
import com.uaybalam.globehop.core.finder.GuidePlanner
import com.uaybalam.globehop.core.finder.IdeasCodec
import com.uaybalam.globehop.core.finder.IdeasFile
import com.uaybalam.globehop.core.l10n.OverlayFile
import com.uaybalam.globehop.core.l10n.Overlays
import com.uaybalam.globehop.core.l10n.SourceHash
import com.uaybalam.globehop.core.l10n.TextColumns
import com.uaybalam.globehop.core.l10n.UiLanguage
import com.uaybalam.globehop.core.landmarks.LandmarkCodec
import com.uaybalam.globehop.core.landmarks.LandmarkManifest
import com.uaybalam.globehop.core.landmarks.ShelfCatalog
import com.uaybalam.globehop.core.landmarks.ShelfCodec
import com.uaybalam.globehop.core.landmarks.ShelfManifest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.charset.Charset
import java.time.LocalDate

/**
 * World Hop in Simplified Chinese as it ships (D59): every English string, guide text, idea and shelf text has its
 * Chinese, made from today's English (a changed English line fails here until its Chinese is updated, the human's
 * choice); the Chinese keeps the English's placeholders, numbers and plural forms and only Simplified characters
 * (GB2312 or tools/l10n/data/rare_hans.txt); the airports' Chinese names cover the big airports; and an offline plan
 * in Chinese has Chinese on every stop. tools/l10n/build_l10n.py --self-test checks the same rules.
 */
class BundledChineseTest {
    private val english = StringsXml.read(File("src/main/res/values/strings.xml"))
    private val chinese = StringsXml.read(File("src/main/res/values-b+zh+Hans/strings.xml"))
    private val hashes: Map<String, String> by lazy {
        File("../tools/l10n/data/strings.zh-Hans.src.tsv").readLines().drop(1).filter { it.isNotBlank() }.associate {
            val (key, hash) = it.split('\t')
            key to hash
        }
    }
    private val rare: Set<Int> by lazy {
        File("../tools/l10n/data/rare_hans.txt").readLines().flatMap { line -> line.substringBefore('#').codePoints().toArray().filter(TextColumns::isHan) }.toSet()
    }
    private val gb2312 = Charset.forName("GB2312").newEncoder()

    private val placeholder = Regex("%(?:\\d+\\$)?[-#+ 0,(]*\\d*(?:\\.\\d+)?[sdfxXc%]")
    private val digits = Regex("\\d+")
    private val mealWords = Regex("早餐|早饭|午餐|午饭|晚餐|晚饭|宵夜|早午餐")

    /** A Han character outside GB2312 and the reviewed list, or null. */
    private fun unusual(text: String): String? =
        text.codePoints().toArray().firstOrNull { TextColumns.isHan(it) && it !in rare && !gb2312.canEncode(String(Character.toChars(it))) }
            ?.let { String(Character.toChars(it)) }

    // ---- strings

    @Test
    fun everyStringHasItsChineseFromTodaysEnglish() {
        val wanted = english.entries.values.filter { it.translatable && it.name != "ui_language" }
        val stringNames = wanted.filter { '#' !in it.name }.map { it.name }.toSet()
        val pluralNames = wanted.filter { '#' in it.name }.map { it.name.substringBefore('#') }.toSet()
        for (name in stringNames) {
            assertTrue("$name has no Chinese", chinese[name] != null)
            val key = "string|$name"
            assertEquals("$name's Chinese is from older English", SourceHash.of(english.value(name)), hashes[key])
        }
        for (name in pluralNames) {
            assertTrue("$name has no Chinese other", chinese["$name#other"] != null)
            val items = english.entries.values.filter { it.name.startsWith("$name#") }.sortedBy { it.name.substringAfter('#') }
            val source = items.joinToString("\u0000") { it.name.substringAfter('#') + "=" + it.value }
            assertEquals("$name's Chinese is from older English", SourceHash.of(source), hashes["plural|$name"])
            // Chinese has one plural form.
            assertEquals(listOf("$name#other"), chinese.entries.keys.filter { it.startsWith("$name#") })
        }
        assertEquals("zh-Hans", chinese.value("ui_language"))
        // Nothing in Chinese the English doesn't have.
        val extra = chinese.entries.keys.map { it.substringBefore('#') }.toSet() - (stringNames + pluralNames + "ui_language")
        assertEquals(emptySet<String>(), extra)
    }

    @Test
    fun theChineseKeepsPlaceholdersNumbersAndSimplifiedCharacters() {
        for ((key, entry) in chinese.entries) {
            if (entry.name == "ui_language") continue
            val en = if ('#' in key) english.value(key.substringBefore('#') + "#other") else english.value(key)
            val zh = entry.value
            assertEquals("$key's placeholders", placeholder.findAll(en).map { it.value }.sorted().toList(), placeholder.findAll(zh).map { it.value }.sorted().toList())
            val zhDigits = digits.findAll(placeholder.replace(zh, " ")).map { it.value }.toList()
            for (run in digits.findAll(placeholder.replace(en, " ")).map { it.value }) assertTrue("$key lost the number $run", run in zhDigits)
            assertEquals("$key: $zh", null, unusual(zh))
        }
        // The planner's own lines never name a meal (its card does).
        for (name in listOf("guide_breakfast_anywhere", "guide_lunch_in", "guide_lunch_anywhere", "guide_dinner_in")) {
            assertTrue("$name names its meal", !mealWords.containsMatchIn(chinese.value(name)))
        }
    }

    @Test
    fun theLocalesConfigListsTheResourcesLanguages() {
        val config = File("src/main/res/xml/locales_config.xml").readText()
        val listed = Regex("android:name=\"([^\"]+)\"").findAll(config).map { it.groupValues[1] }.toList()
        assertEquals(listOf("en", "zh-Hans"), listed)
        val folders = File("src/main/res").list()!!.filter { it.startsWith("values-") && File("src/main/res/$it/strings.xml").exists() }
        assertEquals(listOf("values-b+zh+Hans"), folders)
    }

    // ---- content

    private val dir = File("src/main/assets/" + LandmarkConfig.ASSET_DIR)

    private val airports: AirportIndex by lazy { (AirportCodec.load(File("src/main/assets/data/airports.tsv").readText()) as AirportsState.Ready).index }

    private val shelf: ShelfCatalog by lazy {
        val manifest = LandmarkCodec.decode(File(dir, LandmarkConfig.MANIFEST_FILE).readText()) as LandmarkManifest.Ok
        (ShelfCodec.decode(File(dir, ShelfConfig.FILE).readText(), manifest.catalog) as ShelfManifest.Ok).catalog
    }

    private val guide: Guide by lazy {
        val file = GuideCodec.decode(File("src/main/assets/${FinderConfig.DIR}/${FinderConfig.FILE}").readText(), airports, shelf) as GuideFile.Ok
        val ideas = IdeasCodec.decode(File("src/main/assets/${FinderConfig.DIR}/${FinderConfig.IDEAS_FILE}").readText(), file.guide) as IdeasFile.Ok
        file.guide.withIdeas(ideas.ideas)
    }

    private fun <T> overlay(file: File, decode: (String) -> OverlayFile<T>): T {
        val decoded = decode(file.readText())
        assertTrue(decoded.toString(), decoded is OverlayFile.Ok)
        return (decoded as OverlayFile.Ok).value
    }

    private val zhGuide: Guide by lazy {
        val (places, placesReport) = Overlays.applyGuide(guide, overlay(File("src/main/assets/${FinderConfig.DIR}/${FinderConfig.ZH_FILE}"), Overlays::decodeGuide))
        assertTrue("guide: missing ${placesReport.missing}, stale ${placesReport.stale}", placesReport.complete)
        val (ideas, ideasReport) = Overlays.applyIdeas(places.ideas, overlay(File("src/main/assets/${FinderConfig.DIR}/${FinderConfig.IDEAS_ZH_FILE}"), Overlays::decodeIdeas))
        assertTrue("ideas: missing ${ideasReport.missing.take(5)}, stale ${ideasReport.stale.take(5)}", ideasReport.complete)
        places.withIdeas(ideas)
    }

    @Test
    fun theGuideAndItsIdeasHaveTheirChineseWithinTheirLimits() {
        for (place in zhGuide.places) {
            assertTrue(place.id, TextColumns.of(place.name) <= FinderConfig.MAX_NAME && TextColumns.of(place.pitch) <= FinderConfig.MAX_PITCH)
            assertEquals(place.id, null, unusual(place.name + place.country + place.pitch + place.peaks.joinToString { it.what }))
            val ideas = zhGuide.ideasFor(place)
            assertEquals("${place.id}'s Chinese titles repeat", ideas.size, ideas.map { it.title }.toSet().size)
            for (idea in ideas) {
                assertTrue("${place.id}: ${idea.title}", TextColumns.of(idea.title) <= ItineraryConfig.MAX_TITLE)
                assertTrue("${place.id}: ${idea.note}", idea.note == null || TextColumns.of(idea.note!!) <= ItineraryConfig.MAX_NOTE)
                assertTrue("${place.id}: ${idea.areaLabel}", idea.areaLabel == null || TextColumns.of(idea.areaLabel!!) <= FinderConfig.MAX_AREA)
                if (idea.meal != null) assertTrue("${place.id}: ${idea.title} names its meal", !mealWords.containsMatchIn(idea.title))
                assertEquals("${place.id}: ${idea.title}", null, unusual(idea.title + idea.note.orEmpty() + idea.areaLabel.orEmpty()))
            }
        }
    }

    @Test
    fun theShelfHasItsChineseAndAgreesWithTheGuide() {
        val (zh, report) = Overlays.applyShelf(shelf, overlay(File(dir, ShelfConfig.ZH_FILE), Overlays::decodeShelf))
        assertTrue("shelf: missing ${report.missing}, stale ${report.stale}", report.complete)
        for (city in zh.cities) {
            assertTrue(city.id, TextColumns.of(city.shownName) <= ShelfConfig.MAX_NAME && TextColumns.of(city.shownPlace) <= ShelfConfig.MAX_PLACE)
            for (landmark in city.landmarks) {
                assertTrue(landmark.id, TextColumns.hasHan(landmark.shownName))
                zh.fact(landmark.id)?.let { assertTrue(landmark.id, TextColumns.of(it) <= ShelfConfig.MAX_FACT) }
            }
        }
        for (place in zhGuide.places.filter { it.shelf != null }) {
            assertEquals(place.id, place.name, zh.city(place.shelf)!!.shownName)
        }
    }

    @Test
    fun anOfflinePlanInChineseHasChineseOnEveryStop() {
        val zh = StringsXml.read(File("src/main/res/values-b+zh+Hans/strings.xml"))
        val lines =
            GuideLines(
                freeDay = zh.value("guide_free_day"),
                checkIn = zh.value("guide_check_in"),
                checkOut = zh.value("guide_check_out"),
                checkOutNote = zh.value("guide_check_out_note"),
                breakfastAnywhere = zh.value("guide_breakfast_anywhere"),
                lunchIn = zh.value("guide_lunch_in"),
                lunchAnywhere = zh.value("guide_lunch_anywhere"),
                dinnerIn = zh.value("guide_dinner_in"),
            )
        val starts = listOf(LocalDate.of(2027, 1, 8), LocalDate.of(2027, 4, 9), LocalDate.of(2027, 7, 9), LocalDate.of(2027, 10, 8))
        for (place in zhGuide.places) {
            for (start in starts) {
                for (days in listOf(4, 8)) {
                    val plan = GuidePlanner.days(place.name, zhGuide.ideasFor(place), start, days, days, null, 0, lines)
                    for (stop in plan.flatten()) assertTrue("${place.id} from $start: ${stop.title}", TextColumns.hasHan(stop.title))
                }
            }
        }
    }

    // ---- airport names

    @Test
    fun theBigAirportsHaveChineseNames() {
        val decoded = AirportNamesCodec.decode(File("src/main/assets/" + AirportConfig.ZH_NAMES_ASSET).readText())!!
        assertEquals(0, decoded.skipped)
        val index = AirportNamesCodec.apply(airports, decoded.names)
        val large = index.tier(Tier.T1)
        val share = large.count { it.local != null }.toDouble() / large.size
        assertTrue("only ${"%.1f".format(share * 100)}% of large airports have Chinese names", share >= MIN_T1_SHARE)
        assertEquals("东京", index["HND"]!!.cityIn(UiLanguage.ZH_HANS))
        assertEquals("北京", index["PEK"]!!.cityIn(UiLanguage.ZH_HANS))
        assertEquals("Tokyo", index["HND"]!!.cityIn(UiLanguage.EN))
        for ((iata, name) in decoded.names) {
            assertEquals(iata, null, unusual(name.city + name.name + name.aliases.joinToString("")))
        }
    }

    private companion object {
        const val MIN_T1_SHARE = 0.90
    }
}
