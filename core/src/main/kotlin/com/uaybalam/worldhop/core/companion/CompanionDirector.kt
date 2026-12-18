package com.uaybalam.worldhop.core.companion

import com.uaybalam.worldhop.core.config.CompanionConfig

/** Chupi's clips in `chupi.glb` (C2; tools/companion_model/README.md). */
enum class Clip(val id: String, val loop: Boolean) {
    HOVER("hover", true),
    DART("dart", true),
    TALK("talk", true),
    LISTEN("listen", true),
    THINK("think", true),
    POINT("point", true),
    PERCH_IDLE("perch_idle", true),
    NAP("nap", true),
    GREET("greet", false),
    HAPPY("happy", false),
    EXCITED("excited", false),
    SURPRISE("surprise", false),
    NOD("nod", false),
    SHAKE("shake", false),
    DROOP("droop", false),
    PERCH_LAND("perch_land", false),
    TAKE_OFF("take_off", false),
    PREEN("preen", false),
    ;

    companion object {
        fun of(id: String): Clip? = entries.firstOrNull { it.id == id }
    }
}

/** What happened in the app that Chupi reacts to without a word (companion_lines.md, "Reactions"). */
enum class Reaction(val code: String) {
    FROM("from"),
    TO("to"),
    DESTINATION("destination"),
    ROUTE("route"),
    FARES("fares"),
    FARES_LOW("fares_low"),
    FARES_FAILED("fares_failed"),
    SAVED("saved"),
    PREVIEW("preview"),
    ;

    companion object {
        fun of(code: String): Reaction? = entries.firstOrNull { it.code == code }
    }
}

enum class Look { USER, GLOBE }

enum class Pose { HOVER, PERCHED, NAPPING }

/**
 * What Chupi does when it lands: a one-shot, a sound, how long it stays before flying home, and whether its box opens
 * (a call to the perch, C4), as the walk-through's [guide] (D51).
 */
data class Arrival(val clip: Clip? = null, val sound: String? = null, val holdMs: Long? = null, val chat: Boolean = false, val guide: Boolean = false)

data class CompanionState(
    /** The Settings switch. */
    val wanted: Boolean = false,
    /** In the room: the Stage is up and the model loaded. */
    val shown: Boolean = false,
    /** Where Chupi is, or is flying to. */
    val at: SpotKind = SpotKind.AWAY,
    val flying: Boolean = false,
    val pose: Pose = Pose.HOVER,
    /** The clip that loops when nothing else plays. */
    val loop: Clip = Clip.HOVER,
    val look: Look = Look.USER,
    /** A fare search is running. */
    val thinking: Boolean = false,
    /**
     * The first-launch walk-through runs (D51): Chupi goes to its perch and its box shows the walk-through's lines.
     * Until it's there (or when it can't be), the lines show in a card beside the globe.
     */
    val guiding: Boolean = false,
    val leaving: Boolean = false,
    val arrival: Arrival? = null,
    val returnAtMs: Long? = null,
    val idleSinceMs: Long = 0L,
    /** Its chat box is open (C4): Chupi stays on its perch, reacts there with a sound, and doesn't nap. */
    val chatting: Boolean = false,
    /** Its chat waits for Claude's first words: the thinking burble plays. */
    val chatThinking: Boolean = false,
    /**
     * The player closed its volume (the human, 2026-11-29): it's gone, and nothing brings it back but Talk to Chupi (or its
     * switch, or the next launch).
     */
    val dismissed: Boolean = false,
)

sealed interface CompanionEvent {
    data class Switch(val on: Boolean) : CompanionEvent

    /** The room Stage is up and the model loaded. */
    data class Shown(val nowMs: Long) : CompanionEvent

    data object Gone : CompanionEvent

    /** The flight to `at` landed. */
    data class Arrived(val nowMs: Long) : CompanionEvent

    /** Pinched (or called): to its perch window, where its chat box opens (C4), else near you. On the perch, it toggles the box. */
    data class Tapped(val nowMs: Long, val perchOffered: Boolean = false) : CompanionEvent

    /** The chat box closed from outside: its close button, Settings, the globe (C4). */
    data class ChatClosed(val nowMs: Long) : CompanionEvent

    /** The chat waits for Claude's first words ([on]), or they came or failed (C4). */
    data class ChatThinking(val on: Boolean) : CompanionEvent

    data class React(val reaction: Reaction, val nowMs: Long) : CompanionEvent

    data class Thinking(val on: Boolean, val nowMs: Long) : CompanionEvent

    /**
     * The walk-through starts ([on]) or ends. [boxOffered]: Chupi may go to its perch and open its box now. At its end,
     * [keepChat] (its Done) turns the box into the chat; otherwise (Skip) the box closes.
     */
    data class Guide(val on: Boolean, val nowMs: Long, val boxOffered: Boolean, val keepChat: Boolean = false) : CompanionEvent

    /**
     * Chupi's spots moved (a window took or left the globe's right side, the globe changed level). A perched Chupi stays
     * while [perchKept]: its perch is a window of its own, which none of that moves.
     */
    data class Moved(val nowMs: Long, val perchKept: Boolean = false) : CompanionEvent

    /** The perch window went (closed, the globe grew over it) or never showed: Chupi heads home instead. */
    data class PerchLost(val nowMs: Long) : CompanionEvent

    /**
     * The player closed Chupi's volume: it goes with it ([withWindow]: it sat there), or flies off from where it is in the
     * room.
     */
    data class Dismissed(val nowMs: Long, val withWindow: Boolean) : CompanionEvent

    /** Talk to Chupi: a dismissed Chupi may come again. */
    data object Recalled : CompanionEvent

    /** [boxOffered]: the walk-through's box may open on the perch now (no Settings over it). */
    data class Tick(val nowMs: Long, val perchOffered: Boolean, val boxOffered: Boolean = perchOffered) : CompanionEvent
}

sealed interface CompanionCommand {
    /** Put the model at a spot, showing. */
    data class Appear(val at: SpotKind) : CompanionCommand

    data class FlyTo(val spot: SpotKind) : CompanionCommand

    data class Loop(val clip: Clip) : CompanionCommand

    /** One-shots in turn, then [then] loops. */
    data class Once(val clips: List<Clip>, val then: Clip) : CompanionCommand

    data class Sound(val id: String, val delayMs: Long = 0L) : CompanionCommand

    /** A sound that loops until another (or null) replaces it. */
    data class SoundLoop(val id: String?) : CompanionCommand

    data class Face(val look: Look) : CompanionCommand

    /** Open or close the chat box (C4), showing the walk-through ([guide], D51) or the chat; [reason] goes in `chupi_chat`. */
    data class Chat(val open: Boolean, val reason: String, val guide: Boolean = false) : CompanionCommand

    /** Hide the model; it left. */
    data object Vanish : CompanionCommand
}

data class Step(val state: CompanionState, val commands: List<CompanionCommand> = emptyList())

/**
 * Chupi's behaviour in the room (D50, C3): it flies in when it's on, greets, waits at home, points at the globe when
 * From or To changes, thinks while fares load, reacts to what comes back, perches and preens after a minute idle and
 * naps after five, and flies off when it's switched off. A pinch calls it to its perch, where its chat box opens (C4);
 * while the box is open it stays there, awake, and reacts with a sound. On a first launch it guides you (D51): it goes to
 * its perch and its box shows the walk-through until its Done or Skip.
 * A reducer: the app runs the commands (flights, clips, sounds, the box) and reports back. Pure.
 */
object CompanionDirector {
    fun reduce(s: CompanionState, e: CompanionEvent): Step =
        when (e) {
            is CompanionEvent.Switch -> switch(s, e.on)
            is CompanionEvent.Shown -> shown(s, e.nowMs)
            CompanionEvent.Gone ->
                Step(
                    CompanionState(wanted = s.wanted, thinking = s.thinking, guiding = s.guiding, dismissed = s.dismissed),
                    if (s.chatting) listOf(CompanionCommand.Chat(false, CHAT_GONE)) else emptyList(),
                )
            is CompanionEvent.Arrived -> arrived(s, e.nowMs)
            is CompanionEvent.Tapped -> tapped(s, e.nowMs, e.perchOffered)
            is CompanionEvent.React -> react(s, e.reaction, e.nowMs)
            is CompanionEvent.Thinking -> thinking(s, e.on)
            is CompanionEvent.Guide -> guide(s, e)
            is CompanionEvent.Moved -> moved(s, e.perchKept)
            is CompanionEvent.PerchLost -> perchLost(s, e.nowMs)
            is CompanionEvent.Dismissed -> dismissed(s, e.withWindow)
            CompanionEvent.Recalled -> Step(s.copy(dismissed = false))
            is CompanionEvent.Tick -> tick(s, e.nowMs, e.perchOffered, e.boxOffered)
            is CompanionEvent.ChatClosed -> chatClosed(s, e.nowMs)
            is CompanionEvent.ChatThinking -> chatThinking(s, e.on)
        }

    private fun active(s: CompanionState) = s.shown && !s.leaving

    private fun switch(s: CompanionState, on: Boolean): Step {
        if (on == s.wanted) return Step(s)
        if (on) return Step(s.copy(wanted = true))
        if (!active(s)) return Step(s.copy(wanted = false, dismissed = false))
        val next = s.copy(
            wanted = false, dismissed = false, leaving = true, at = SpotKind.AWAY, flying = true, arrival = null, returnAtMs = null, thinking = false,
            pose = Pose.HOVER, loop = Clip.HOVER, chatting = false, chatThinking = false,
        )
        val cmds = mutableListOf<CompanionCommand>(CompanionCommand.SoundLoop(null))
        if (s.chatting) cmds += CompanionCommand.Chat(false, CHAT_OFF)
        cmds += CompanionCommand.Sound(SOUND_GOODBYE)
        if (s.pose != Pose.HOVER) cmds += CompanionCommand.Once(listOf(Clip.TAKE_OFF), Clip.HOVER)
        cmds += CompanionCommand.FlyTo(SpotKind.AWAY)
        return Step(next, cmds)
    }

    private fun shown(s: CompanionState, now: Long): Step {
        if (!s.wanted || s.dismissed) return Step(s.copy(shown = false), listOf(CompanionCommand.Vanish))
        val loop = if (s.thinking) Clip.THINK else Clip.HOVER
        val next = CompanionState(
            wanted = true, shown = true, at = SpotKind.HOME, flying = true, loop = loop, thinking = s.thinking,
            guiding = s.guiding, arrival = Arrival(Clip.GREET, SOUND_GREETING), idleSinceMs = now,
        )
        val cmds = mutableListOf(CompanionCommand.Appear(SpotKind.AWAY), CompanionCommand.Loop(loop), CompanionCommand.Face(Look.USER), CompanionCommand.FlyTo(SpotKind.HOME))
        if (s.thinking) cmds += CompanionCommand.SoundLoop(SOUND_THINKING)
        return Step(next, cmds)
    }

    private fun arrived(s: CompanionState, now: Long): Step {
        if (!s.shown || !s.flying) return Step(s)
        if (s.leaving) return Step(s.copy(shown = false, leaving = false, flying = false), listOf(CompanionCommand.SoundLoop(null), CompanionCommand.Vanish))
        if (s.at == SpotKind.PERCH) {
            val next = s.copy(flying = false, pose = Pose.PERCHED, loop = Clip.PERCH_IDLE, arrival = null)
            val called = s.arrival
            if (called != null) {
                // Called to the perch: it lands and greets, no preening, and its box opens (C4), on the walk-through
                // while that still runs (D51).
                val cmds = mutableListOf<CompanionCommand>(CompanionCommand.Once(listOf(Clip.PERCH_LAND), Clip.PERCH_IDLE), CompanionCommand.Face(Look.USER))
                called.sound?.let { cmds += CompanionCommand.Sound(it) }
                val guide = called.guide && s.guiding
                if (called.chat) cmds += CompanionCommand.Chat(true, if (guide) CHAT_GUIDE else CHAT_PINCH, guide)
                return Step(next.copy(idleSinceMs = now, chatting = called.chat), cmds)
            }
            return Step(next, listOf(
                CompanionCommand.Once(listOf(Clip.PERCH_LAND, Clip.PREEN), Clip.PERCH_IDLE),
                CompanionCommand.Sound(SOUND_LANDING),
                CompanionCommand.Sound(SOUND_PLAYFUL, PREEN_SOUND_DELAY_MS),
            ))
        }
        val a = s.arrival
        val cmds = mutableListOf<CompanionCommand>(CompanionCommand.Loop(s.loop), CompanionCommand.Face(s.look))
        if (a?.clip != null) cmds += CompanionCommand.Once(listOf(a.clip), s.loop)
        if (a?.sound != null) cmds += CompanionCommand.Sound(a.sound)
        // A re-flight after its spot moved (no arrival) keeps the hold it had: pointing still ends (seen on the headset, C3).
        // It keeps the idle clock too: on the headset every small re-flight restarted it, so Chupi never went to rest
        // (the human's feedback, 2026-11-23). What you do (a pick, a pinch, an answer) restarts it.
        val idle = if (a != null) now else s.idleSinceMs
        val next = s.copy(flying = false, pose = Pose.HOVER, arrival = null, returnAtMs = a?.holdMs?.let { now + it } ?: s.returnAtMs, idleSinceMs = idle)
        return Step(next, cmds)
    }

    private fun tapped(s: CompanionState, now: Long, perchOffered: Boolean): Step {
        if (!active(s)) return Step(s)
        // Guiding, its box stays open: a pinch gets a chirp. Not there yet, a pinch sends it to its perch to guide.
        if (s.guiding && s.chatting) return Step(s.copy(idleSinceMs = now), listOf(CompanionCommand.Sound(SOUND_GREETING)))
        if (s.guiding && perchOffered) return toGuide(s, now, offered = true)
        // On its perch with the chat box open, a pinch closes the box; Chupi stays (C4).
        if (s.chatting) {
            val cmds = mutableListOf<CompanionCommand>(CompanionCommand.Chat(false, CHAT_PERCH_TAP))
            if (s.chatThinking) cmds += CompanionCommand.SoundLoop(if (s.thinking) SOUND_THINKING else null)
            return Step(s.copy(chatting = false, chatThinking = false, idleSinceMs = now), cmds)
        }
        // Already on its perch: awake, it greets you there and opens its chat box.
        if (s.at == SpotKind.PERCH && !s.flying && s.pose != Pose.HOVER) {
            val cmds = mutableListOf<CompanionCommand>(CompanionCommand.Sound(SOUND_GREETING), CompanionCommand.Face(Look.USER))
            if (s.pose == Pose.NAPPING) cmds += CompanionCommand.Loop(Clip.PERCH_IDLE)
            cmds += CompanionCommand.Chat(true, CHAT_PERCH_TAP)
            return Step(s.copy(pose = Pose.PERCHED, loop = Clip.PERCH_IDLE, look = Look.USER, idleSinceMs = now, returnAtMs = null, chatting = true), cmds)
        }
        // Its chat box shows only on its perch (the human's choice, 2026-11-22), so a call sends it there.
        if (perchOffered) {
            val next = s.copy(at = SpotKind.PERCH, flying = true, pose = Pose.HOVER, look = Look.USER, arrival = Arrival(sound = SOUND_GREETING, chat = true), returnAtMs = null, idleSinceMs = now)
            return Step(next, wake(s) + listOf(CompanionCommand.Face(Look.USER), CompanionCommand.FlyTo(SpotKind.PERCH)))
        }
        val loop = if (s.thinking) Clip.THINK else Clip.HOVER
        val next = s.copy(at = SpotKind.NEAR, flying = true, pose = Pose.HOVER, loop = loop, look = Look.USER, arrival = Arrival(Clip.GREET, SOUND_GREETING, CompanionConfig.NEAR_HOLD_MS), returnAtMs = null, idleSinceMs = now)
        return Step(next, wake(s) + listOf(CompanionCommand.Face(Look.USER), CompanionCommand.FlyTo(SpotKind.NEAR)))
    }

    private fun react(s: CompanionState, r: Reaction, now: Long): Step {
        if (!active(s)) return Step(s)
        if (s.chatting) return reactWhileChatting(s, r, now)
        val woken = s.copy(pose = Pose.HOVER, idleSinceMs = now, returnAtMs = null)
        val wakeCmds = wake(s)
        return when (r) {
            Reaction.FROM, Reaction.TO, Reaction.DESTINATION -> {
                val arrival = if (r == Reaction.FROM) Arrival(null, SOUND_CURIOUS, CompanionConfig.POINT_HOLD_MS)
                else Arrival(Clip.HAPPY, SOUND_HAPPY, CompanionConfig.POINT_HOLD_MS)
                val loop = if (s.thinking) Clip.THINK else Clip.POINT
                Step(woken.copy(at = SpotKind.POINT, flying = true, loop = loop, look = Look.GLOBE, arrival = arrival),
                    wakeCmds + listOf(CompanionCommand.Face(Look.GLOBE), CompanionCommand.FlyTo(SpotKind.POINT)))
            }
            Reaction.ROUTE -> inPlace(woken, wakeCmds, Clip.EXCITED, SOUND_EXCITED)
            Reaction.SAVED -> inPlace(woken, wakeCmds, Clip.EXCITED, SOUND_EXCITED)
            Reaction.PREVIEW -> inPlace(woken, wakeCmds, Clip.NOD, SOUND_CURIOUS)
            Reaction.FARES, Reaction.FARES_LOW, Reaction.FARES_FAILED -> {
                val loop = if (s.at == SpotKind.POINT && s.look == Look.GLOBE) Clip.POINT else Clip.HOVER
                val clip = when (r) {
                    Reaction.FARES -> Clip.EXCITED
                    Reaction.FARES_LOW -> Clip.SURPRISE
                    else -> Clip.DROOP
                }
                val sound = when (r) {
                    Reaction.FARES -> SOUND_EXCITED
                    Reaction.FARES_LOW -> SOUND_SURPRISE
                    else -> SOUND_OOPS
                }
                val next = woken.copy(thinking = false, loop = loop, arrival = if (woken.flying) woken.arrival else null)
                val cmds = wakeCmds.toMutableList()
                if (s.thinking) cmds += CompanionCommand.SoundLoop(null)
                if (!s.flying) cmds += CompanionCommand.Loop(loop)
                cmds += CompanionCommand.Once(listOf(clip), loop)
                cmds += CompanionCommand.Sound(sound)
                Step(next, cmds)
            }
        }
    }

    private fun inPlace(s: CompanionState, wakeCmds: List<CompanionCommand>, clip: Clip, sound: String): Step {
        val loop = if (s.pose == Pose.HOVER && s.loop == Clip.PERCH_IDLE || s.loop == Clip.NAP) Clip.HOVER else s.loop
        return Step(s.copy(loop = loop), wakeCmds + listOf(CompanionCommand.Once(listOf(clip), loop), CompanionCommand.Sound(sound)))
    }

    /** Off a perch first, if Chupi sits on one. */
    private fun wake(s: CompanionState): List<CompanionCommand> =
        if (s.pose == Pose.HOVER) emptyList() else listOf(CompanionCommand.Once(listOf(Clip.TAKE_OFF), Clip.HOVER))

    private fun thinking(s: CompanionState, on: Boolean): Step {
        if (on == s.thinking) return Step(s)
        if (!active(s)) return Step(s.copy(thinking = on))
        // On its perch, chatting: it stays put; the burble plays while either waits.
        if (s.chatting) return Step(s.copy(thinking = on), listOf(CompanionCommand.SoundLoop(if (on || s.chatThinking) SOUND_THINKING else null)))
        if (on) {
            val next = s.copy(thinking = true, loop = Clip.THINK, pose = Pose.HOVER)
            val cmds = wake(s).toMutableList()
            if (!s.flying) cmds += CompanionCommand.Loop(Clip.THINK)
            cmds += CompanionCommand.SoundLoop(SOUND_THINKING)
            return Step(next, cmds)
        }
        val loop = if (s.at == SpotKind.POINT && s.look == Look.GLOBE) Clip.POINT else Clip.HOVER
        val cmds = mutableListOf<CompanionCommand>(CompanionCommand.SoundLoop(null))
        if (!s.flying) cmds += CompanionCommand.Loop(loop)
        return Step(s.copy(thinking = false, loop = loop), cmds)
    }

    /**
     * The walk-through starts or ends (D51). Starting, Chupi heads for its perch and its box shows the walk-through;
     * where the box isn't offered it waits, and [tick] tries again. Ending with Done, the box becomes the chat; with
     * Skip it closes, and Chupi stays where it is.
     */
    private fun guide(s: CompanionState, e: CompanionEvent.Guide): Step {
        if (e.on == s.guiding) return Step(s)
        if (!e.on) {
            val next = s.copy(guiding = false, idleSinceMs = e.nowMs)
            if (!s.chatting) return Step(next)
            if (e.keepChat) return Step(next, listOf(CompanionCommand.Chat(true, CHAT_GUIDE_DONE, guide = false)))
            val cmds = mutableListOf<CompanionCommand>(CompanionCommand.Chat(false, CHAT_GUIDE_SKIP))
            if (s.chatThinking) cmds += CompanionCommand.SoundLoop(if (s.thinking) SOUND_THINKING else null)
            return Step(next.copy(chatting = false, chatThinking = false), cmds)
        }
        val next = s.copy(guiding = true)
        if (!active(s)) return Step(next)
        return toGuide(next, e.nowMs, e.boxOffered)
    }

    /**
     * Guiding: the box shows the walk-through on the perch. Chupi chatting there already switches the box over; perched,
     * it opens it; heading there, it will on landing; elsewhere it flies there when [offered], else it waits.
     */
    private fun toGuide(s: CompanionState, now: Long, offered: Boolean): Step {
        if (s.chatting) return Step(s.copy(idleSinceMs = now), listOf(CompanionCommand.Chat(true, CHAT_GUIDE, guide = true)))
        if (s.at == SpotKind.PERCH && !s.flying && s.pose != Pose.HOVER) {
            if (!offered) return Step(s)
            val cmds = mutableListOf<CompanionCommand>(CompanionCommand.Sound(SOUND_GREETING), CompanionCommand.Face(Look.USER))
            if (s.pose == Pose.NAPPING) cmds += CompanionCommand.Loop(Clip.PERCH_IDLE)
            cmds += CompanionCommand.Chat(true, CHAT_GUIDE, guide = true)
            return Step(s.copy(pose = Pose.PERCHED, loop = Clip.PERCH_IDLE, look = Look.USER, idleSinceMs = now, returnAtMs = null, chatting = true), cmds)
        }
        if (s.at == SpotKind.PERCH && s.flying) return Step(s.copy(arrival = Arrival(sound = SOUND_GREETING, chat = true, guide = true)))
        if (!offered) return Step(s)
        val next = s.copy(
            at = SpotKind.PERCH, flying = true, pose = Pose.HOVER, look = Look.USER, arrival = Arrival(sound = SOUND_GREETING, chat = true, guide = true),
            returnAtMs = null, idleSinceMs = now,
        )
        return Step(next, wake(s) + listOf(CompanionCommand.Face(Look.USER), CompanionCommand.FlyTo(SpotKind.PERCH)))
    }

    private fun moved(s: CompanionState, perchKept: Boolean): Step {
        if (!active(s) || s.flying) return Step(s)
        if (s.at == SpotKind.PERCH && s.pose != Pose.HOVER && perchKept) return Step(s)
        if (s.pose != Pose.HOVER) {
            val loop = if (s.thinking) Clip.THINK else Clip.HOVER
            val chat = if (s.chatting) listOf(CompanionCommand.Chat(false, CHAT_LEFT_PERCH)) else emptyList()
            return Step(
                s.copy(at = SpotKind.HOME, flying = true, pose = Pose.HOVER, loop = loop, look = Look.USER, chatting = false, chatThinking = false),
                chat + wake(s) + listOf(CompanionCommand.FlyTo(SpotKind.HOME)),
            )
        }
        return Step(s.copy(flying = true, arrival = null), listOf(CompanionCommand.FlyTo(s.at)))
    }

    private fun perchLost(s: CompanionState, now: Long): Step {
        if (!active(s) || s.at != SpotKind.PERCH) return Step(s)
        val loop = if (s.thinking) Clip.THINK else Clip.HOVER
        val next = s.copy(
            at = SpotKind.HOME, flying = true, pose = Pose.HOVER, loop = loop, look = Look.USER, arrival = null, returnAtMs = null, idleSinceMs = now,
            chatting = false, chatThinking = false,
        )
        val chat = if (s.chatting) listOf(CompanionCommand.Chat(false, CHAT_PERCH_GONE)) else emptyList()
        return Step(next, chat + wake(s) + listOf(CompanionCommand.Face(Look.USER), CompanionCommand.FlyTo(SpotKind.HOME)))
    }

    /**
     * The player closed its volume: it goes with it, silently, or flies off with a goodbye when it was elsewhere. It keeps
     * what it was guiding or thinking about for when it's called back; nothing else brings it back.
     */
    private fun dismissed(s: CompanionState, withWindow: Boolean): Step {
        if (!s.wanted || s.dismissed) return Step(s)
        if (!active(s)) return Step(s.copy(dismissed = true))
        val cmds = mutableListOf<CompanionCommand>()
        if (s.chatting) cmds += CompanionCommand.Chat(false, CHAT_PERCH_GONE)
        cmds += CompanionCommand.SoundLoop(null)
        if (withWindow) {
            cmds += CompanionCommand.Vanish
            return Step(CompanionState(wanted = true, thinking = s.thinking, guiding = s.guiding, dismissed = true), cmds)
        }
        cmds += CompanionCommand.Sound(SOUND_GOODBYE)
        cmds += CompanionCommand.FlyTo(SpotKind.AWAY)
        return Step(
            s.copy(
                dismissed = true, leaving = true, at = SpotKind.AWAY, flying = true, arrival = null, returnAtMs = null, pose = Pose.HOVER, loop = Clip.HOVER,
                chatting = false, chatThinking = false,
            ),
            cmds,
        )
    }

    private fun tick(s: CompanionState, now: Long, perchOffered: Boolean, boxOffered: Boolean): Step {
        if (!active(s) || s.flying) return Step(s)
        // Guiding without its box (it just came, its perch went, Settings covered it): back to the perch when it can.
        if (s.guiding && !s.chatting && boxOffered) return toGuide(s, now, offered = true)
        val back = s.returnAtMs
        if (back != null && now >= back) {
            val loop = if (s.thinking) Clip.THINK else Clip.HOVER
            return Step(s.copy(at = SpotKind.HOME, flying = true, loop = loop, look = Look.USER, returnAtMs = null, idleSinceMs = now),
                listOf(CompanionCommand.Face(Look.USER), CompanionCommand.FlyTo(SpotKind.HOME)))
        }
        // Chatting, it stays awake on its perch.
        if (s.chatting) return Step(s)
        val idle = now - s.idleSinceMs
        if (s.pose == Pose.HOVER && s.at == SpotKind.HOME && !s.thinking && !s.guiding && perchOffered && idle >= CompanionConfig.IDLE_PERCH_MS) {
            return Step(s.copy(at = SpotKind.PERCH, flying = true, look = Look.USER, arrival = null), listOf(CompanionCommand.Face(Look.USER), CompanionCommand.FlyTo(SpotKind.PERCH)))
        }
        if (s.pose == Pose.PERCHED && idle >= CompanionConfig.IDLE_NAP_MS) {
            return Step(s.copy(pose = Pose.NAPPING, loop = Clip.NAP), listOf(CompanionCommand.Loop(Clip.NAP), CompanionCommand.Sound(SOUND_SLEEPY)))
        }
        return Step(s)
    }

    /** A reaction while the chat box is open: a sound on the perch, and nothing that flies (C4). */
    private fun reactWhileChatting(s: CompanionState, r: Reaction, now: Long): Step {
        val sound =
            when (r) {
                Reaction.FROM, Reaction.PREVIEW -> SOUND_CURIOUS
                Reaction.TO, Reaction.DESTINATION -> SOUND_HAPPY
                Reaction.ROUTE, Reaction.SAVED, Reaction.FARES -> SOUND_EXCITED
                Reaction.FARES_LOW -> SOUND_SURPRISE
                Reaction.FARES_FAILED -> SOUND_OOPS
            }
        val faresDone = r == Reaction.FARES || r == Reaction.FARES_LOW || r == Reaction.FARES_FAILED
        val cmds = mutableListOf<CompanionCommand>(CompanionCommand.Sound(sound))
        if (faresDone && s.thinking) cmds += CompanionCommand.SoundLoop(if (s.chatThinking) SOUND_THINKING else null)
        return Step(s.copy(idleSinceMs = now, thinking = s.thinking && !faresDone), cmds)
    }

    private fun chatClosed(s: CompanionState, now: Long): Step {
        if (!s.chatting) return Step(s)
        val cmds = if (s.chatThinking) listOf(CompanionCommand.SoundLoop(if (s.thinking) SOUND_THINKING else null)) else emptyList()
        return Step(s.copy(chatting = false, chatThinking = false, idleSinceMs = now), cmds)
    }

    private fun chatThinking(s: CompanionState, on: Boolean): Step {
        if (on == s.chatThinking) return Step(s)
        // An answer that ends while the box is closed changes nothing.
        if (on && !s.chatting) return Step(s)
        val loud = active(s)
        val next = s.copy(chatThinking = on)
        if (!loud) return Step(next)
        return Step(next, listOf(CompanionCommand.SoundLoop(if (on || s.thinking) SOUND_THINKING else null)))
    }

    /** `chupi_chat reason` for the box's opens and closes that Chupi decides (C4). */
    const val CHAT_PINCH = "pinch"
    const val CHAT_PERCH_TAP = "perch_tap"
    const val CHAT_LEFT_PERCH = "left_perch"
    const val CHAT_PERCH_GONE = "perch_gone"
    const val CHAT_GUIDE = "guide"
    const val CHAT_GUIDE_DONE = "guide_done"
    const val CHAT_GUIDE_SKIP = "guide_skip"
    const val CHAT_OFF = "chupi_off"
    const val CHAT_GONE = "gone"

    const val SOUND_GREETING = "greeting"
    const val SOUND_GOODBYE = "goodbye"
    const val SOUND_HAPPY = "happy"
    const val SOUND_EXCITED = "excited"
    const val SOUND_CURIOUS = "curious"
    const val SOUND_THINKING = "thinking"
    const val SOUND_OOPS = "oops"
    const val SOUND_SURPRISE = "surprise"
    const val SOUND_PLAYFUL = "playful"
    const val SOUND_SLEEPY = "sleepy"
    const val SOUND_LANDING = "landing"
    const val SOUND_TAKE_OFF = "take_off"
    const val SOUND_WING_HOVER = "wing_hover"
    const val SOUND_WING_DART = "wing_dart"

    /** The playful chirp comes as the preen starts, after the landing clip (0.8 s). */
    const val PREEN_SOUND_DELAY_MS = 900L
}
