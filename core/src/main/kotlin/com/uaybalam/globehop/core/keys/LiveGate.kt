package com.uaybalam.globehop.core.keys

import com.uaybalam.globehop.core.config.ApiKeyConfig

/**
 * Whether Live services may be on (D60, the human's choice 2026-11-30): only with every key ApiKeyConfig.LIVE_NEEDS
 * names added. "Added" means stored, checked or not: a key's check can't run while Live services is off (D57), so it
 * runs once Live services is on.
 */
object LiveGate {
    fun ready(slots: Map<ApiKind, KeySlot>): Boolean = ApiKeyConfig.LIVE_NEEDS.all { slots[it]?.set == true }
}
