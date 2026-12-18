package com.uaybalam.worldhop.debug

import com.uaybalam.worldhop.core.keys.ApiKind
import com.uaybalam.worldhop.core.keys.KeyCheckOutcome
import com.uaybalam.worldhop.core.keys.KeyCheckResult
import com.uaybalam.worldhop.domain.KeyChecker

/**
 * Debug builds (DBG `key_check fake`, D60): answers a key's check without a request, so Settings' states show on the
 * emulator without real keys. A key containing "reject" is a wrong key, "busy" a busy service, "none" a SerpApi account
 * with no searches left; any other works, with FAKE_SEARCHES_LEFT searches for SerpApi.
 */
class FakeKeyChecker : KeyChecker {
    override suspend fun check(kind: ApiKind, key: String): KeyCheckOutcome =
        when {
            REJECT in key -> KeyCheckOutcome(KeyCheckResult.REJECTED)
            BUSY in key -> KeyCheckOutcome(KeyCheckResult.BUSY)
            NONE in key && kind == ApiKind.SERPAPI -> KeyCheckOutcome(KeyCheckResult.NO_SEARCHES_LEFT, 0)
            kind == ApiKind.SERPAPI -> KeyCheckOutcome(KeyCheckResult.VALID, FAKE_SEARCHES_LEFT)
            else -> KeyCheckOutcome(KeyCheckResult.VALID)
        }

    private companion object {
        const val REJECT = "reject"
        const val BUSY = "busy"
        const val NONE = "none"
        const val FAKE_SEARCHES_LEFT = 212
    }
}
