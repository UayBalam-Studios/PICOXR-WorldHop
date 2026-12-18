package com.uaybalam.worldhop.core.keys

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** One service's key as Settings shows it (D60): saves and removals bump the generation; a stale check is ignored. */
class KeySlotTest {
    private val empty = KeySlot(ApiKind.SERPAPI)

    @Test
    fun savingAndRemovingBumpTheGeneration() {
        val saved = empty.saved("1a2b", KeyCheckOutcome(KeyCheckResult.VALID, 212), nowMs = 5)
        assertEquals(1, saved.generation)
        assertTrue(saved.set)
        assertEquals("1a2b", saved.shown)
        assertEquals(KeyCheckResult.VALID, saved.check)
        assertEquals(5L, saved.checkedAtMs)
        assertEquals(212, saved.searchesLeft)
        val removed = saved.removed()
        assertEquals(2, removed.generation)
        assertFalse(removed.set)
        assertEquals(null, removed.shown)
        assertEquals(null, removed.check)
        val lost = removed.lost()
        assertEquals(3, lost.generation)
        assertTrue(lost.unreadable)
        assertFalse(lost.set)
    }

    @Test
    fun aCheckOfAnOlderKeyIsIgnored() {
        val first = empty.saved("1a2b", outcome = null, nowMs = 1)
        val second = first.saved("3c4d", outcome = null, nowMs = 2)
        assertSame(second, second.checked(first.generation, KeyCheckOutcome(KeyCheckResult.REJECTED), nowMs = 3))
        val checked = second.checked(second.generation, KeyCheckOutcome(KeyCheckResult.VALID, 7), nowMs = 3)
        assertEquals(KeyCheckResult.VALID, checked.check)
        assertEquals(7, checked.searchesLeft)
        assertEquals(second.generation, checked.generation)
        val gone = checked.removed()
        assertSame(gone, gone.checked(gone.generation, KeyCheckOutcome(KeyCheckResult.VALID), nowMs = 4))
    }

    @Test
    fun whichKeysWantACheck() {
        assertFalse(empty.needsCheck)
        assertTrue(empty.saved("1a2b", outcome = null, nowMs = 1).needsCheck)
        for (result in KeyCheckResult.entries) {
            val slot = empty.saved("1a2b", KeyCheckOutcome(result), nowMs = 1)
            assertEquals(result.code, result.retries, slot.needsCheck)
        }
    }

    @Test
    fun itsTextHasNoKeyCharacters() {
        val text = empty.saved("1a2b", KeyCheckOutcome(KeyCheckResult.VALID), nowMs = 1).toString()
        assertFalse(text, "1a2b" in text)
    }
}
