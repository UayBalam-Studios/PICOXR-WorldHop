package com.uaybalam.worldhop.core.fares

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FareCacheTest {
    private fun result(price: Int) = FareResult(lowestPrice = price, priceLevel = null, typicalRange = null, options = emptyList())

    @Test
    fun aResultIsKeptForItsTimeToLive() {
        val cache = FareCache(ttlMs = 1000, maxEntries = 4)
        cache.put("a", result(1), nowMs = 0)
        assertEquals(1, cache.get("a", nowMs = 999)?.lowestPrice)
        assertNull(cache.get("a", nowMs = 1000))
        assertNull(cache.get("a", nowMs = 0))
    }

    @Test
    fun theOldestStoredGoesFirstPastTheLimit() {
        val cache = FareCache(ttlMs = 1000, maxEntries = 2)
        cache.put("a", result(1), nowMs = 0)
        cache.put("b", result(2), nowMs = 1)
        cache.put("a", result(3), nowMs = 2)
        cache.put("c", result(4), nowMs = 3)
        assertNull(cache.get("b", nowMs = 4))
        assertEquals(3, cache.get("a", nowMs = 4)?.lowestPrice)
        assertEquals(4, cache.get("c", nowMs = 4)?.lowestPrice)
    }

    @Test
    fun clearEmptiesIt() {
        val cache = FareCache(ttlMs = 1000, maxEntries = 2)
        cache.put("a", result(1), nowMs = 0)
        cache.clear()
        assertNull(cache.get("a", nowMs = 1))
    }
}
