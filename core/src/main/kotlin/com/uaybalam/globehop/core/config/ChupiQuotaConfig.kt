package com.uaybalam.globehop.core.config

/**
 * Chupi's daily questions (D53, 2026-11-26; answered through the gate since D54, 2026-11-27). The human's choices: at
 * most 3 questions to Chupi in any 24 hours per headset, counted only by World Hop's gate (server/chupi-gate) on its
 * own clock, never the headset's; nothing without the internet; Chupi's AI keys only on the gate, which asks Claude
 * itself; only Chupi's questions count (Plan my trip doesn't).
 *
 * The gate holds the real limit and window; LIMIT and WINDOW_MS here only fill in the box's copy before the gate has
 * answered (and in a build without a gate).
 */
object ChupiQuotaConfig {
    /** Questions in any WINDOW_MS (the human's choice: 3 a day, in any 24 hours). The gate's HEADSET_LIMIT. */
    const val LIMIT = 3
    const val WINDOW_MS = 24 * 60 * 60_000L

    /** The gate's answers this app reads (contract version 1, server/chupi-gate/contract/). */
    const val CONTRACT_VERSION = 1
    const val QUOTA_PATH = "/v1/chupi/quota"
    const val ASK_PATH = "/v1/chupi/ask"

    /** The header that names this headset to the gate: HeadsetId's 64 hex characters, never the raw ANDROID_ID. */
    const val HEADSET_HEADER = "X-WorldHop-Headset"

    /** Mixed into the ANDROID_ID before it's hashed, so the gate's ID is World Hop's alone (HeadsetId). */
    const val HEADSET_ID_SALT = "worldhop-chupi:v1:"

    /** The answers QuotaCodec accepts: a limit and a window in these bounds. */
    const val MAX_LIMIT = 100
    const val MIN_WINDOW_MS = 60 * 60_000L
    const val MAX_WINDOW_MS = 7 * 24 * 60 * 60_000L

    /**
     * An answer older than this is checked again before it counts: when the box opens, and while it's open (TICK_MS).
     * Its age runs on elapsed realtime, so changing the headset's date or time can't make it fresh.
     */
    const val FRESH_MS = 60_000L

    /** While the box is open, its countdown and freshness are looked at this often. */
    const val TICK_MS = 30_000L

    /** The gate's requests: no redirects, and these timeouts. */
    const val CONNECT_TIMEOUT_MS = 10_000
    const val READ_TIMEOUT_MS = 15_000

    /** An error answer's body is read up to this many characters (the gate's are a line of JSON). */
    const val MAX_ERROR_CHARS = 2_048

    /**
     * The longest of Chupi's earlier answers the gate takes back in a conversation (its LIMITS.MAX_REPLY_CHARS, code
     * points): longer than any answer MAX_MAX_TOKENS allows, so only a forged one is ever cut.
     */
    const val MAX_REPLY_SENT_CHARS = 8_000
}
