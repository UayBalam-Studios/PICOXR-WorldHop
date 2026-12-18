package com.uaybalam.worldhop.core.keys

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Live services needs both keys (D60): SerpApi's and Anthropic's, added, whatever their checks said. */
class LiveGateTest {
    private fun slots(vararg set: ApiKind, check: KeyCheckResult? = null): Map<ApiKind, KeySlot> =
        ApiKind.entries.associateWith { kind ->
            val empty = KeySlot(kind)
            if (kind in set) empty.saved("1a2b", check?.let { KeyCheckOutcome(it) }, nowMs = 1) else empty
        }

    @Test
    fun bothKeysOpenIt() {
        assertTrue(LiveGate.ready(slots(ApiKind.SERPAPI, ApiKind.ANTHROPIC)))
    }

    @Test
    fun oneKeyOrNoneDoesNot() {
        assertFalse(LiveGate.ready(slots()))
        assertFalse(LiveGate.ready(slots(ApiKind.SERPAPI)))
        assertFalse(LiveGate.ready(slots(ApiKind.ANTHROPIC)))
        assertFalse(LiveGate.ready(emptyMap()))
    }

    @Test
    fun anAddedKeyCountsBeforeItsCheck() {
        // Keys are added while Live services is off, so their checks come later; a rejected key still counts as added.
        assertTrue(LiveGate.ready(slots(ApiKind.SERPAPI, ApiKind.ANTHROPIC, check = null)))
        assertTrue(LiveGate.ready(slots(ApiKind.SERPAPI, ApiKind.ANTHROPIC, check = KeyCheckResult.REJECTED)))
    }

    @Test
    fun anUnreadableKeyIsNotAdded() {
        val lost = slots(ApiKind.ANTHROPIC) + (ApiKind.SERPAPI to KeySlot(ApiKind.SERPAPI).lost())
        assertFalse(LiveGate.ready(lost))
    }
}
