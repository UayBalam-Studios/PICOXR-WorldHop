package com.uaybalam.globehop.core.fares

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LogoUrlsTest {
    private val base = "https://www.gstatic.com/flights/airline_logos/"

    @Test
    fun googlesLogosGetPlainFileNames() {
        assertEquals("70px_MU.png", LogoUrls.fileName(base + "70px/MU.png"))
        assertEquals("70px_multi.png", LogoUrls.fileName(base + "70px/multi.png"))
        assertEquals("35px_dark_UA.png", LogoUrls.fileName(base + "35px/dark/UA.png"))
    }

    @Test
    fun anythingElseIsNeverFetched() {
        assertNull(LogoUrls.fileName("http://www.gstatic.com/flights/airline_logos/70px/MU.png"))
        assertNull(LogoUrls.fileName("https://example.com/flights/airline_logos/70px/MU.png"))
        assertNull(LogoUrls.fileName("https://www.gstatic.com.example.com/flights/airline_logos/70px/MU.png"))
        assertNull(LogoUrls.fileName(base + "70px/../../MU.png"))
        assertNull(LogoUrls.fileName(base + "70px/MU.png?size=2"))
        assertNull(LogoUrls.fileName(base + "70px/MU.svg"))
        assertNull(LogoUrls.fileName(base))
    }

    @Test
    fun theCodeNamesTheLogoInLogs() {
        assertEquals("MU", LogoUrls.code(base + "70px/MU.png"))
        assertEquals("multi", LogoUrls.code(base + "70px/multi.png"))
    }
}
