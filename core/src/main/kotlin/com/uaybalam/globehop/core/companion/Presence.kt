package com.uaybalam.globehop.core.companion

import com.uaybalam.globehop.core.config.CompanionConfig

/** Whether Chupi is on the scene, as far as the app can tell from what's drawn (2026-11-29). */
enum class Presence(val code: String) {
    /** Switched off: nothing to look for. */
    OFF("off"),

    /** The globe is in the background, or not built yet: Chupi isn't expected. */
    WAITING("waiting"),

    /** On its way: a first arrival, or a call answered. */
    COMING("coming"),
    ON_SCENE("on_scene"),

    /** The player closed its volume: it's gone until it's called. */
    DISMISSED("dismissed"),

    /** It should be here and isn't, for longer than its grace. */
    MISSING("missing"),
}

/** Why Chupi isn't on the scene. */
enum class Absence(val code: String) {
    /** The room Stage, where Chupi lives, isn't open, or its content never came. */
    NO_ROOM("no_room"),

    /** The room is open but its frames have stopped. */
    NO_FRAMES("no_frames"),

    /** The model isn't loaded. */
    NO_MODEL("no_model"),

    /** Loaded, and hidden: nothing made it appear. */
    HIDDEN("hidden"),

    /** It sits in its perch window, and that window isn't up. */
    PERCH_WINDOW("perch_window"),

    /** It should show, and its model draws nothing. */
    EMPTY("empty"),

    /** It's somewhere that can't be right. */
    ASTRAY("astray"),
}

/**
 * What a look at the scene found: whether Chupi is [expected] at all, whether the player sent it off ([dismissed]), and why
 * it isn't there ([absence], null when it is).
 */
data class PresenceFacts(val wanted: Boolean, val expected: Boolean, val absence: Absence?, val dismissed: Boolean = false)

/** [presence] now, why Chupi isn't there ([absence]), and since when, with how long that may last before it's missing. */
data class PresenceState(
    val presence: Presence = Presence.OFF,
    val absence: Absence? = null,
    val absentSinceMs: Long? = null,
    val graceMs: Long = 0L,
) {
    val missing: Boolean get() = presence == Presence.MISSING
}

/**
 * Keeps track of whether Chupi is on the scene (the human, 2026-11-29: "there was a bug that made Chupi disappear … keep
 * track of when Chupi is and isn't on the scene"). It goes by what's drawn, not by what [CompanionDirector] believes:
 * a Chupi the director thinks is here may have lost its room, its window or its model. A first arrival gets
 * COMING_GRACE_MS, one that was here LOST_GRACE_MS (a copy handed between the room and the perch never takes that long).
 * Pure.
 */
object PresenceTracker {
    fun next(s: PresenceState, facts: PresenceFacts, nowMs: Long): PresenceState {
        if (!facts.wanted) return PresenceState(Presence.OFF)
        if (facts.dismissed) return PresenceState(Presence.DISMISSED)
        if (!facts.expected) return PresenceState(Presence.WAITING)
        val absence = facts.absence ?: return PresenceState(Presence.ON_SCENE)
        if (s.missing) return s.copy(absence = absence)
        val since = s.absentSinceMs
        if (since == null) {
            val here = s.presence == Presence.ON_SCENE
            return PresenceState(
                presence = if (here) Presence.ON_SCENE else Presence.COMING,
                absence = absence,
                absentSinceMs = nowMs,
                graceMs = if (here) CompanionConfig.LOST_GRACE_MS else CompanionConfig.COMING_GRACE_MS,
            )
        }
        val presence = if (nowMs - since >= s.graceMs) Presence.MISSING else s.presence
        return s.copy(presence = presence, absence = absence)
    }

    /** Chupi was called back: it gets a first arrival's time again. */
    fun called(nowMs: Long): PresenceState = PresenceState(Presence.COMING, absentSinceMs = nowMs, graceMs = CompanionConfig.COMING_GRACE_MS)
}

/**
 * The controls column's Talk to Chupi: whether a pinch does anything ([usable]), and whether the note that Chupi went
 * for a walk points at it ([tip]). While the first-launch walk-through runs it can't be used, unless Chupi is gone (the
 * human's rules, 2026-11-29): missing, or dismissed by the player closing its volume. Then it can at any time, even with
 * the date panel open. The note is for a missing Chupi only: a player who sent it off knows. Otherwise the button waits
 * only while the date panel is open, as the column's other buttons do. Pure.
 */
data class ChupiButton(val usable: Boolean, val tip: Boolean) {
    companion object {
        fun of(presence: Presence, walkthrough: Boolean, panelOpen: Boolean): ChupiButton {
            val gone = presence == Presence.MISSING || presence == Presence.DISMISSED
            return ChupiButton(usable = gone || (!walkthrough && !panelOpen), tip = presence == Presence.MISSING)
        }
    }
}
