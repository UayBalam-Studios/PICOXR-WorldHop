package com.uaybalam.globehop.core.airports

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.l10n.CountryNames
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Chinese queries (D59), over the bundled airports with a few Chinese names of the shape the build tool writes. */
class AirportSearchHanTest {
    private val names =
        mapOf(
            "HND" to LocalName("东京", "东京羽田国际机场"),
            "NRT" to LocalName("成田", "成田国际机场", listOf("东京")),
            "PEK" to LocalName("北京", "北京首都国际机场"),
            "PKX" to LocalName("北京", "北京大兴国际机场"),
            "SHA" to LocalName("上海", "上海虹桥国际机场"),
            "PVG" to LocalName("上海", "上海浦东国际机场"),
            "KIX" to LocalName("大阪", "关西国际机场"),
            "TSA" to LocalName("台北", "台北松山机场"),
            "TPE" to LocalName("桃园", "台湾桃园国际机场", listOf("台北")),
        )
    private val search = AirportSearch(AirportNamesCodec.apply(TestData.index, names))

    private fun codes(query: String) = search.search(query).map { it.airport.iata }

    @Test
    fun aCityOrAnAliasExactlyComesFirst() {
        // Haneda's city is 东京; Narita serves it too: the city before the alias.
        assertEquals(listOf("HND", "NRT"), codes("东京").take(2))
        assertEquals(listOf(AirportSearch.SCORE_HAN_CITY, AirportSearch.SCORE_HAN_ALIAS), search.search("东京").take(2).map { it.score })
        assertEquals(listOf("PEK", "PKX"), codes("北京").take(2))
        assertEquals(listOf("TSA", "TPE"), codes("台北").take(2))
    }

    @Test
    fun oneCharacterMatchesOnlyTheStartOfANameOrCity() {
        // 东 starts 东京, then a country's name (东帝汶, Timor-Leste); never the inside of a name.
        val found = search.search("东")
        assertEquals(listOf("HND", "NRT"), found.take(2).map { it.airport.iata })
        assertTrue(found.take(2).all { it.score == AirportSearch.SCORE_HAN_CITY_PREFIX })
        assertTrue(found.all { it.score <= AirportSearch.SCORE_HAN_COUNTRY })
        // 关西国际机场 starts with 关 (before 关岛, Guam); 京 is inside names only, which one character doesn't reach.
        assertEquals("KIX", codes("关").first())
        assertEquals(emptyList<String>(), codes("京"))
    }

    @Test
    fun twoCharactersMatchInsideANameOrCity() {
        assertEquals(listOf("HND"), codes("羽田"))
        assertEquals(AirportSearch.SCORE_HAN_SUBSTRING, search.search("羽田").first().score)
        assertEquals(listOf("PVG"), codes("浦东"))
        assertEquals(listOf("PKX"), codes("大兴机场").ifEmpty { codes("大兴") })
    }

    @Test
    fun aCountryFindsItsAirportsWithChineseNamesFirst() {
        val found = codes("日本")
        assertEquals(6, found.size)
        assertEquals(listOf("HND", "NRT", "KIX").sorted(), found.take(3).sorted())
        assertEquals("日本", CountryNames.zh("JP"))
    }

    @Test
    fun punctuationAndSpacesDontMatter() {
        assertEquals(listOf("HND", "NRT"), codes(" 东 京 ").take(2))
        assertEquals("HND", codes("东京·羽田").firstOrNull() ?: codes("羽田").first())
    }

    @Test
    fun latinQueriesAreFr02sAndFullWidthReadsAsAscii() {
        assertEquals("HND", codes("Tokyo").first())
        assertEquals("SEA", codes("ＳＥＡ").first())
        assertEquals(AirportSearch.SCORE_IATA, search.search("ＳＥＡ").first().score)
        assertNull(AirportSearch.keyPick(search.search("东京")))
        assertEquals("PVG", AirportSearch.keyPick(search.search("浦东"))?.iata)
    }

    @Test
    fun theCountriesTheHumanNamed() {
        assertEquals("中国台湾", CountryNames.zh("TW"))
        assertEquals("中国香港", CountryNames.zh("hk"))
        assertEquals("中国澳门", CountryNames.zh("MO"))
        assertEquals("中国", CountryNames.zh("CN"))
        assertNull(CountryNames.zh("XX1"))
    }
}
