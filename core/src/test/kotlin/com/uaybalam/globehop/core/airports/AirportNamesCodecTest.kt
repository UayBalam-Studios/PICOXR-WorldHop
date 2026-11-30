package com.uaybalam.globehop.core.airports

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.l10n.UiLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AirportNamesCodecTest {
    private val header = AirportNamesCodec.HEADER.joinToString("\t")

    @Test
    fun rowsDecodeWithTheirAliases() {
        val text = "$header\nHND\t东京\t东京羽田国际机场\t\nNRT\t成田\t成田国际机场\t东京| 千叶 \n"
        val decoded = checkNotNull(AirportNamesCodec.decode(text))
        assertEquals(0, decoded.skipped)
        assertEquals(LocalName("东京", "东京羽田国际机场"), decoded.names["HND"])
        assertEquals(listOf("东京", "千叶"), decoded.names.getValue("NRT").aliases)
    }

    @Test
    fun badRowsAreSkippedAndABadHeaderRefusesTheFile() {
        val text = "$header\nhnd\t东京\t羽田\t\nHND\t东京\t\t\nPEK\t北京\t北京首都国际机场\nPEK\t北京\t北京首都国际机场\t\nPEK\t北京\t又一个\t\n"
        val decoded = checkNotNull(AirportNamesCodec.decode(text))
        assertEquals(listOf("PEK"), decoded.names.keys.toList())
        assertEquals(4, decoded.skipped)
        assertNull(AirportNamesCodec.decode("iata\tname\nHND\t羽田\n"))
    }

    @Test
    fun theUiShowsChineseNamesOnlyInChinese() {
        val names = mapOf("HND" to LocalName("东京", "东京羽田国际机场"), "XYZ" to LocalName("", "某机场"))
        val index = AirportNamesCodec.apply(TestData.index, names)
        val haneda = checkNotNull(index["HND"])
        assertEquals("Tokyo", haneda.cityIn(UiLanguage.EN))
        assertEquals("东京", haneda.cityIn(UiLanguage.ZH_HANS))
        assertEquals("东京羽田国际机场", haneda.nameIn(UiLanguage.ZH_HANS))
        assertEquals("Japan", haneda.countryIn(UiLanguage.EN))
        assertEquals("日本", haneda.countryIn(UiLanguage.ZH_HANS))
        // Without Chinese names, Chinese shows the English ones but the country.
        val seattle = checkNotNull(index["SEA"])
        assertEquals("Seattle", seattle.cityIn(UiLanguage.ZH_HANS))
        assertEquals("美国", seattle.countryIn(UiLanguage.ZH_HANS))
        assertEquals(TestData.index.size, index.size)
    }
}
