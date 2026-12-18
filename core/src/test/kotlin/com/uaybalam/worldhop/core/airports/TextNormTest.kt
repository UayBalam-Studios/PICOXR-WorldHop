package com.uaybalam.worldhop.core.airports

import org.junit.Assert.assertEquals
import org.junit.Test

class TextNormTest {
    @Test
    fun theFr02Examples() {
        assertEquals("sao paulo", TextNorm.normalize("São Paulo"))
        assertEquals("cancun", TextNorm.normalize("Cancún"))
        assertEquals("zurich", TextNorm.normalize("Zürich"))
        assertEquals("ba a rote island", TextNorm.normalize("Ba'a - Rote Island"))
    }

    @Test
    fun lettersNfkdKeepsWholeFoldToAscii() {
        assertEquals("tromso", TextNorm.normalize("Tromsø"))
        assertEquals("lodz", TextNorm.normalize("Łódź"))
        assertEquals("strasse", TextNorm.normalize("Straße"))
        assertEquals("egilsstadir", TextNorm.normalize("Egilsstaðir"))
        assertEquals("thorshofn", TextNorm.normalize("Þórshöfn"))
        assertEquals("diyarbakir", TextNorm.normalize("Diyarbakır"))
        assertEquals("laeso", TextNorm.normalize("Læsø"))
        // A spacing modifier letter goes without leaving a space: Lānaʻi is "lanai".
        assertEquals("lanai city", TextNorm.normalize("Lānaʻi City"))
    }

    @Test
    fun fullWidthFormsReadAsTheirAsciiOnes() {
        assertEquals("sea", TextNorm.normalize("ＳＥＡ"))
        assertEquals("tokyo 2", TextNorm.normalize("Ｔｏｋｙｏ　２"))
    }

    @Test
    fun hanTextIsKept() {
        assertEquals("东京", TextNorm.normalize("东京"))
        assertEquals("东京 羽田机场", TextNorm.normalize(" 东京，羽田机场。"))
        assertEquals("约翰 肯尼迪国际机场", TextNorm.normalize("约翰·肯尼迪国际机场"))
        assertEquals("约翰肯尼迪国际机场", TextNorm.compact("约翰·肯尼迪国际机场"))
        assertEquals("东京sea", TextNorm.compact("东京 SEA"))
    }

    @Test
    fun blankIsEmpty() {
        assertEquals("", TextNorm.normalize(""))
        assertEquals("", TextNorm.normalize("   "))
        assertEquals("", TextNorm.normalize(" -- "))
    }
}
