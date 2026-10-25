package com.uaybalam.globehop.core.airports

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
    fun blankIsEmpty() {
        assertEquals("", TextNorm.normalize(""))
        assertEquals("", TextNorm.normalize("   "))
        assertEquals("", TextNorm.normalize(" -- "))
    }
}
