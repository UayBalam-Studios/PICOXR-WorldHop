package com.uaybalam.globehop.core.l10n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TextColumnsTest {
    @Test
    fun hanAndFullWidthAreTwoColumns() {
        assertEquals(11, TextColumns.of("Tokyo Tower"))
        assertEquals(6, TextColumns.of("东京塔"))
        assertEquals(10, TextColumns.of("东京塔 SEA"))
        // Chinese punctuation and full-width forms are wide; an em dash and the middle dot aren't.
        assertEquals(4, TextColumns.of("，。"))
        assertEquals(4, TextColumns.of("ＳＥ"))
        assertEquals(3, TextColumns.of("a·—"))
        // A code point outside the BMP counts once.
        assertEquals(2, TextColumns.of("𠀋"))
        assertEquals(0, TextColumns.of(""))
    }

    @Test
    fun cuttingNeverSplitsACharacter() {
        assertEquals("东京", TextColumns.cut("东京塔", 5))
        assertEquals("东京塔", TextColumns.cut("东京塔", 6))
        assertEquals("ab东", TextColumns.cut("ab东京", 5))
        assertEquals("", TextColumns.cut("𠀋", 1))
    }

    @Test
    fun hanIsFound() {
        assertTrue(TextColumns.hasHan("Tokyo 东京"))
        assertFalse(TextColumns.hasHan("Tokyo"))
        assertFalse(TextColumns.hasHan("トウキョウ"))
        assertFalse(TextColumns.hasHan("，"))
    }

    @Test
    fun sourceHashesAreTheToolsOwn() {
        // hashlib.sha256("Check in and settle".encode()).hexdigest()[:8], and the empty string's.
        assertEquals("e3b0c442", SourceHash.of(""))
        assertEquals(8, SourceHash.of("Check in and settle").length)
        assertTrue(SourceHash.isHash(SourceHash.of("东京")))
        assertFalse(SourceHash.isHash("E3B0C442"))
        assertFalse(SourceHash.isHash("e3b0c44"))
    }
}
