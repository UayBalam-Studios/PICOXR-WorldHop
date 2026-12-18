package com.uaybalam.worldhop.core.fares

import com.uaybalam.worldhop.core.config.FareConfig

/**
 * Fare results by [FareQuery.cacheKey] (D27): each is kept [ttlMs], and past [maxEntries] the oldest stored goes
 * first. Times come from the caller's clock. One owner; not thread-safe.
 */
class FareCache(
    private val ttlMs: Long = FareConfig.CACHE_TTL_MS,
    private val maxEntries: Int = FareConfig.CACHE_MAX_ENTRIES,
) {
    private class Entry(val result: FareResult, val storedAtMs: Long)

    private val entries = LinkedHashMap<String, Entry>()

    /** The result stored for [key] less than [ttlMs] before [nowMs], or null. */
    fun get(key: String, nowMs: Long): FareResult? {
        val entry = entries[key] ?: return null
        if (nowMs - entry.storedAtMs < ttlMs) return entry.result
        entries.remove(key)
        return null
    }

    fun put(key: String, result: FareResult, nowMs: Long) {
        entries.remove(key)
        entries[key] = Entry(result, nowMs)
        while (entries.size > maxEntries) entries.remove(entries.keys.first())
    }

    fun clear() = entries.clear()
}
