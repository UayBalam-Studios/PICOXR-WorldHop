package com.uaybalam.globehop.core.keys

/**
 * What Settings shows about one service's key (D60), without the key: whether one is [set], its last characters
 * ([shown], for Settings only and never logged), its last check, and the searches left for a SerpApi key. [unreadable]
 * is a stored key that couldn't be decrypted (after a restore, or Clear data), so the user enters it again.
 *
 * [generation] counts saves and removals: a check's answer applies only to the generation it was asked for, so a slow
 * check of an old key can't overwrite a new one's state, and the app rewires a service only when it changes.
 */
data class KeySlot(
    val kind: ApiKind,
    val set: Boolean = false,
    val shown: String? = null,
    val generation: Int = 0,
    val check: KeyCheckResult? = null,
    val checkedAtMs: Long? = null,
    val searchesLeft: Int? = null,
    val unreadable: Boolean = false,
) {
    /** Whether the key wants a check: set, and never checked, or last checked without an answer about it. */
    val needsCheck: Boolean get() = set && (check == null || check.retries)

    /** A new key, saved after [outcome] (null when it was saved offline, unchecked). */
    fun saved(shown: String, outcome: KeyCheckOutcome?, nowMs: Long): KeySlot =
        KeySlot(
            kind = kind,
            set = true,
            shown = shown,
            generation = generation + 1,
            check = outcome?.result,
            checkedAtMs = outcome?.let { nowMs },
            searchesLeft = outcome?.searchesLeft,
        )

    /** No key any more. */
    fun removed(): KeySlot = KeySlot(kind = kind, generation = generation + 1)

    /** A stored key that couldn't be read: none, and Settings asks for it again. */
    fun lost(): KeySlot = KeySlot(kind = kind, generation = generation + 1, unreadable = true)

    /** [outcome] of a check asked for at [askedGeneration]; ignored when the key changed since, or there's none. */
    fun checked(askedGeneration: Int, outcome: KeyCheckOutcome, nowMs: Long): KeySlot =
        if (askedGeneration != generation || !set) this else copy(check = outcome.result, checkedAtMs = nowMs, searchesLeft = outcome.searchesLeft)

    /** Without [shown], which could end up in a log line. */
    override fun toString(): String =
        "KeySlot(kind=${kind.code}, set=$set, generation=$generation, check=${check?.code}, searchesLeft=$searchesLeft, unreadable=$unreadable)"
}
