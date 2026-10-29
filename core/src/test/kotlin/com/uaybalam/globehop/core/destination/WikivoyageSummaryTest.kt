package com.uaybalam.globehop.core.destination

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WikivoyageSummaryTest {
    private fun fixture(): String = checkNotNull(javaClass.getResource("/wikivoyage/summary_san_jose_del_cabo.json")).readText()

    @Test
    fun theLiveSummary() {
        // en.wikivoyage.org's page summary for San José del Cabo (2026-10-28).
        val about = WikivoyageSummary.parse(fixture())!!
        assertEquals("San José del Cabo", about.title)
        assertEquals(true, about.extract.startsWith("San Jose del Cabo is a city of 136,000 people"))
        assertEquals(23.0614, about.lat!!, 0.0)
        assertEquals(-109.7081, about.lon!!, 0.0)
        assertEquals("https://en.wikivoyage.org/wiki/San_Jos%C3%A9_del_Cabo", about.pageUrl)
        assertNull(about.attribution)
    }

    @Test
    fun aDisambiguationPageOrABlankExtractIsNone() {
        assertNull(WikivoyageSummary.parse("""{"type":"disambiguation","title":"San José","extract":"San José may refer to:"}"""))
        assertNull(WikivoyageSummary.parse("""{"type":"standard","title":"San José","extract":"  "}"""))
        assertNull(WikivoyageSummary.parse("""{"type":"standard","title":"San José"}"""))
    }

    @Test
    fun noCoordinatesReadAsAbsent() {
        val about = WikivoyageSummary.parse("""{"type":"standard","title":"Somewhere","extract":"A place."}""")!!
        assertNull(about.lat)
        assertNull(about.pageUrl)
    }

    @Test
    fun theUrlAndTheLanguage() {
        assertEquals(
            "https://en.wikivoyage.org/api/rest_v1/page/summary/San_Jos%C3%A9_del_Cabo",
            WikivoyageSummary.url("en", "San José del Cabo"),
        )
        assertEquals("es", WikivoyageSummary.language("es"))
        assertEquals("en", WikivoyageSummary.language("ko"))
        assertEquals("es.wikivoyage.org", WikivoyageSummary.host("es"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun anUnreadableBodyThrows() {
        WikivoyageSummary.parse("<!DOCTYPE html>")
    }
}
