package com.uaybalam.globehop.core.companion

import com.uaybalam.globehop.core.companion.CompanionCommand.Appear
import com.uaybalam.globehop.core.companion.CompanionCommand.Chat
import com.uaybalam.globehop.core.companion.CompanionCommand.FlyTo
import com.uaybalam.globehop.core.companion.CompanionCommand.Loop
import com.uaybalam.globehop.core.companion.CompanionCommand.Once
import com.uaybalam.globehop.core.companion.CompanionCommand.Sound
import com.uaybalam.globehop.core.companion.CompanionCommand.SoundLoop
import com.uaybalam.globehop.core.companion.CompanionCommand.Vanish
import com.uaybalam.globehop.core.companion.CompanionEvent.Arrived
import com.uaybalam.globehop.core.companion.CompanionEvent.React
import com.uaybalam.globehop.core.companion.CompanionEvent.Tick
import com.uaybalam.globehop.core.config.CompanionConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** D50 C3: Chupi's behaviour in the room; C4: its chat box on the perch. */
class CompanionDirectorTest {
    private fun run(s: CompanionState, vararg events: CompanionEvent): Step =
        events.fold(Step(s)) { step, e -> CompanionDirector.reduce(step.state, e).let { Step(it.state, step.commands + it.commands) } }

    /** On, shown and landed at home after its greeting. */
    private fun atHome(now: Long = 0L): CompanionState =
        run(CompanionState(), CompanionEvent.Switch(true), CompanionEvent.Shown(now), Arrived(now)).state

    @Test
    fun itFliesInFromAwayAndGreetsOnArrival() {
        val shown = run(CompanionState(), CompanionEvent.Switch(true), CompanionEvent.Shown(0L))
        assertTrue(Appear(SpotKind.AWAY) in shown.commands)
        assertTrue(FlyTo(SpotKind.HOME) in shown.commands)
        val landed = CompanionDirector.reduce(shown.state, Arrived(500L))
        assertTrue(Once(listOf(Clip.GREET), Clip.HOVER) in landed.commands)
        assertTrue(Sound(CompanionDirector.SOUND_GREETING) in landed.commands)
        assertFalse(landed.state.flying)
        assertEquals(SpotKind.HOME, landed.state.at)
    }

    /** On its perch with its box open, guiding a walk-through or not. */
    private fun onPerch(guiding: Boolean = false): CompanionState =
        run(
            atHome(),
            if (guiding) CompanionEvent.Guide(true, 0L, boxOffered = true) else CompanionEvent.Tapped(0L, perchOffered = true),
            Arrived(1_000L),
        ).state

    @Test
    fun thePlayerClosingItsVolumeTakesItAwaySilentlyAndClosesItsBox() {
        val s = onPerch()
        assertTrue(s.chatting)
        val gone = CompanionDirector.reduce(s, CompanionEvent.Dismissed(2_000L, withWindow = true))
        assertTrue(gone.state.dismissed)
        assertTrue(gone.state.wanted)
        assertFalse(gone.state.shown)
        assertTrue(Vanish in gone.commands)
        assertTrue(Chat(false, CompanionDirector.CHAT_PERCH_GONE) in gone.commands)
        assertFalse(gone.commands.any { it is Sound || it is FlyTo })
    }

    @Test
    fun elsewhereInTheRoomItFliesOffWithAGoodbye() {
        val off = CompanionDirector.reduce(atHome(), CompanionEvent.Dismissed(2_000L, withWindow = false))
        assertTrue(off.state.leaving)
        assertTrue(Sound(CompanionDirector.SOUND_GOODBYE) in off.commands)
        assertTrue(FlyTo(SpotKind.AWAY) in off.commands)
        val gone = CompanionDirector.reduce(off.state, Arrived(3_000L))
        assertTrue(Vanish in gone.commands)
        assertTrue(gone.state.dismissed)
        assertFalse(gone.state.shown)
    }

    @Test
    fun sentOffNothingBringsItBackButACall() {
        // The human, 2026-11-29: in the walk-through's third stage it came back by itself, a second after its volume closed.
        for (guiding in listOf(false, true)) {
            val s = CompanionDirector.reduce(onPerch(guiding), CompanionEvent.Dismissed(2_000L, withWindow = true)).state
            assertEquals(guiding, s.guiding)
            val after = run(
                s,
                Tick(400_000L, perchOffered = true, boxOffered = true),
                React(Reaction.SAVED, 400_000L),
                CompanionEvent.Thinking(true, 400_000L),
                CompanionEvent.Guide(!guiding, 400_000L, boxOffered = true),
                CompanionEvent.Moved(400_000L),
                CompanionEvent.Tapped(400_000L, perchOffered = true),
                CompanionEvent.Gone,
                CompanionEvent.Shown(400_000L),
            )
            assertTrue("guiding=$guiding", after.state.dismissed)
            assertFalse("guiding=$guiding", after.state.shown)
            assertFalse("guiding=$guiding", after.commands.any { it is Appear || it is FlyTo || it is Chat })
        }
    }

    @Test
    fun calledBackInTheWalkThroughItComesInAndGuidesAgain() {
        val s = CompanionDirector.reduce(onPerch(guiding = true), CompanionEvent.Dismissed(2_000L, withWindow = true)).state
        val back = run(s, CompanionEvent.Recalled, CompanionEvent.Shown(3_000L), CompanionEvent.Tapped(3_000L, perchOffered = true))
        assertFalse(back.state.dismissed)
        assertTrue(Appear(SpotKind.AWAY) in back.commands)
        assertEquals(SpotKind.PERCH, back.state.at)
        val landed = CompanionDirector.reduce(back.state, Arrived(5_000L))
        assertTrue(Chat(true, CompanionDirector.CHAT_GUIDE, guide = true) in landed.commands)
    }

    @Test
    fun itsSwitchClearsThatThePlayerSentItOff() {
        val s = CompanionDirector.reduce(onPerch(), CompanionEvent.Dismissed(2_000L, withWindow = true)).state
        val on = run(s, CompanionEvent.Switch(false), CompanionEvent.Switch(true), CompanionEvent.Shown(3_000L))
        assertTrue(on.state.shown)
        assertFalse(on.state.dismissed)
    }

    @Test
    fun shownWhileOffVanishes() {
        assertEquals(listOf(Vanish), CompanionDirector.reduce(CompanionState(), CompanionEvent.Shown(0L)).commands)
    }

    @Test
    fun switchedOffItSaysGoodbyeFliesAwayAndVanishes() {
        val off = CompanionDirector.reduce(atHome(), CompanionEvent.Switch(false))
        assertTrue(off.state.leaving)
        assertTrue(Sound(CompanionDirector.SOUND_GOODBYE) in off.commands)
        assertTrue(FlyTo(SpotKind.AWAY) in off.commands)
        val gone = CompanionDirector.reduce(off.state, Arrived(1_000L))
        assertTrue(Vanish in gone.commands)
        assertFalse(gone.state.shown)
    }

    @Test
    fun fromPointsAtTheGlobeWithACuriousChirpThenGoesHome() {
        val s = atHome()
        val react = CompanionDirector.reduce(s, React(Reaction.FROM, 1_000L))
        assertTrue(FlyTo(SpotKind.POINT) in react.commands)
        assertEquals(Look.GLOBE, react.state.look)
        val landed = CompanionDirector.reduce(react.state, Arrived(1_500L))
        assertTrue(Loop(Clip.POINT) in landed.commands)
        assertTrue(Sound(CompanionDirector.SOUND_CURIOUS) in landed.commands)
        assertEquals(1_500L + CompanionConfig.POINT_HOLD_MS, landed.state.returnAtMs)
        val early = CompanionDirector.reduce(landed.state, Tick(2_000L, perchOffered = false))
        assertTrue(early.commands.isEmpty())
        val back = CompanionDirector.reduce(landed.state, Tick(1_500L + CompanionConfig.POINT_HOLD_MS, perchOffered = false))
        assertTrue(FlyTo(SpotKind.HOME) in back.commands)
        assertEquals(Look.USER, back.state.look)
    }

    @Test
    fun toIsHappy() {
        val landed = run(atHome(), React(Reaction.TO, 1_000L), Arrived(1_400L))
        assertTrue(Once(listOf(Clip.HAPPY), Clip.POINT) in landed.commands)
        assertTrue(Sound(CompanionDirector.SOUND_HAPPY) in landed.commands)
    }

    @Test
    fun aSearchThinksUntilTheFaresAnswer() {
        val thinking = CompanionDirector.reduce(atHome(), CompanionEvent.Thinking(true, 1_000L))
        assertTrue(Loop(Clip.THINK) in thinking.commands)
        assertTrue(SoundLoop(CompanionDirector.SOUND_THINKING) in thinking.commands)
        val low = CompanionDirector.reduce(thinking.state, React(Reaction.FARES_LOW, 4_000L))
        assertFalse(low.state.thinking)
        assertTrue(SoundLoop(null) in low.commands)
        assertTrue(Once(listOf(Clip.SURPRISE), Clip.HOVER) in low.commands)
        val failed = CompanionDirector.reduce(thinking.state, React(Reaction.FARES_FAILED, 4_000L))
        assertTrue(Once(listOf(Clip.DROOP), Clip.HOVER) in failed.commands)
        assertTrue(Sound(CompanionDirector.SOUND_OOPS) in failed.commands)
        val cancelled = CompanionDirector.reduce(thinking.state, CompanionEvent.Thinking(false, 2_000L))
        assertTrue(Loop(Clip.HOVER) in cancelled.commands)
    }

    @Test
    fun aPinchSendsItToItsPerchWhereItsChatBoxOpens() {
        val tap = CompanionDirector.reduce(atHome(), CompanionEvent.Tapped(1_000L, perchOffered = true))
        assertTrue(FlyTo(SpotKind.PERCH) in tap.commands)
        // Not until it lands.
        assertFalse(tap.state.chatting)
        val sat = CompanionDirector.reduce(tap.state, Arrived(1_600L))
        assertEquals(Pose.PERCHED, sat.state.pose)
        assertTrue(Once(listOf(Clip.PERCH_LAND), Clip.PERCH_IDLE) in sat.commands)
        assertTrue(Sound(CompanionDirector.SOUND_GREETING) in sat.commands)
        assertTrue(Chat(true, CompanionDirector.CHAT_PINCH) in sat.commands)
        assertTrue(sat.state.chatting)
        assertFalse(sat.commands.any { it is Once && Clip.PREEN in it.clips })
        // Pinched on the perch, the box closes and Chupi stays; pinched again, it greets and the box opens.
        val closed = CompanionDirector.reduce(sat.state, CompanionEvent.Tapped(2_000L, perchOffered = true))
        assertEquals(listOf(Chat(false, CompanionDirector.CHAT_PERCH_TAP)), closed.commands)
        assertFalse(closed.state.chatting)
        assertEquals(SpotKind.PERCH, closed.state.at)
        val reopened = CompanionDirector.reduce(closed.state, CompanionEvent.Tapped(2_500L, perchOffered = true))
        assertFalse(reopened.commands.any { it is FlyTo })
        assertTrue(Sound(CompanionDirector.SOUND_GREETING) in reopened.commands)
        assertTrue(Chat(true, CompanionDirector.CHAT_PERCH_TAP) in reopened.commands)
        // Napping, it wakes there and opens the box.
        val napping = closed.state.copy(pose = Pose.NAPPING, loop = Clip.NAP)
        val woken = CompanionDirector.reduce(napping, CompanionEvent.Tapped(3_000L, perchOffered = true))
        assertEquals(Pose.PERCHED, woken.state.pose)
        assertTrue(Loop(Clip.PERCH_IDLE) in woken.commands)
        assertTrue(woken.state.chatting)
    }

    /** Called to its perch, its chat box open. */
    private fun chatting(): CompanionState =
        run(atHome(), CompanionEvent.Tapped(1_000L, perchOffered = true), Arrived(1_600L)).state

    @Test
    fun whileChattingItStaysAwakeOnItsPerch() {
        val s = chatting()
        // No nap however long the box stays open.
        val later = CompanionDirector.reduce(s, Tick(1_600L + 3 * CompanionConfig.IDLE_NAP_MS, perchOffered = true))
        assertTrue(later.commands.isEmpty())
        assertEquals(Pose.PERCHED, later.state.pose)
        // Every reaction is a sound on the perch: nothing flies, takes off or changes clip.
        for (r in Reaction.entries) {
            val step = CompanionDirector.reduce(s, React(r, 5_000L))
            assertFalse(r.code, step.commands.any { it is FlyTo || it is Once || it is Loop })
            assertTrue(r.code, step.commands.any { it is Sound })
            assertTrue(step.state.chatting)
        }
        // A fare search burbles while it waits, with no take-off.
        val search = CompanionDirector.reduce(s, CompanionEvent.Thinking(true, 6_000L))
        assertEquals(listOf(SoundLoop(CompanionDirector.SOUND_THINKING)), search.commands)
        val fares = CompanionDirector.reduce(search.state, React(Reaction.FARES, 7_000L))
        assertTrue(SoundLoop(null) in fares.commands)
        assertFalse(fares.state.thinking)
    }

    @Test
    fun theChatThinksWithTheBurble() {
        val s = chatting()
        val asked = CompanionDirector.reduce(s, CompanionEvent.ChatThinking(true))
        assertEquals(listOf(SoundLoop(CompanionDirector.SOUND_THINKING)), asked.commands)
        assertEquals(listOf(SoundLoop(null)), CompanionDirector.reduce(asked.state, CompanionEvent.ChatThinking(false)).commands)
        // Closed while it waits: the burble stops, and the answer ending later changes nothing.
        val closed = CompanionDirector.reduce(asked.state, CompanionEvent.ChatClosed(8_000L))
        assertEquals(listOf(SoundLoop(null)), closed.commands)
        assertFalse(closed.state.chatting)
        assertTrue(CompanionDirector.reduce(closed.state, CompanionEvent.ChatThinking(false)).commands.isEmpty())
        assertTrue(CompanionDirector.reduce(closed.state, CompanionEvent.ChatThinking(true)).commands.isEmpty())
    }

    @Test
    fun whatSendsItOffThePerchClosesTheBox() {
        val s = chatting()
        val covered = CompanionDirector.reduce(s, CompanionEvent.Moved(9_000L, perchKept = false))
        assertEquals(Chat(false, CompanionDirector.CHAT_LEFT_PERCH), covered.commands.first())
        assertFalse(covered.state.chatting)
        assertTrue(CompanionDirector.reduce(s, CompanionEvent.Moved(9_000L, perchKept = true)).commands.isEmpty())
        assertEquals(Chat(false, CompanionDirector.CHAT_PERCH_GONE), CompanionDirector.reduce(s, CompanionEvent.PerchLost(9_000L)).commands.first())
        assertTrue(Chat(false, CompanionDirector.CHAT_OFF) in CompanionDirector.reduce(s, CompanionEvent.Switch(false)).commands)
        assertTrue(Chat(false, CompanionDirector.CHAT_GONE) in CompanionDirector.reduce(s, CompanionEvent.Gone).commands)
    }

    @Test
    fun aPinchWithNoUsablePerchOpensNoBox() {
        val near = run(atHome(), CompanionEvent.Tapped(1_000L), Arrived(1_800L))
        assertFalse(near.commands.any { it is Chat })
        assertFalse(near.state.chatting)
    }

    @Test
    fun aPinchBringsItNearThenHome() {
        val tap = CompanionDirector.reduce(atHome(), CompanionEvent.Tapped(1_000L))
        assertTrue(FlyTo(SpotKind.NEAR) in tap.commands)
        val near = CompanionDirector.reduce(tap.state, Arrived(1_800L))
        assertTrue(Sound(CompanionDirector.SOUND_GREETING) in near.commands)
        assertEquals(1_800L + CompanionConfig.NEAR_HOLD_MS, near.state.returnAtMs)
    }

    @Test
    fun idleItPerchesAndPreensThenNaps() {
        val s = atHome(0L)
        assertTrue(CompanionDirector.reduce(s, Tick(CompanionConfig.IDLE_PERCH_MS, perchOffered = false)).commands.isEmpty())
        val perch = CompanionDirector.reduce(s, Tick(CompanionConfig.IDLE_PERCH_MS, perchOffered = true))
        assertTrue(FlyTo(SpotKind.PERCH) in perch.commands)
        val sat = CompanionDirector.reduce(perch.state, Arrived(CompanionConfig.IDLE_PERCH_MS + 900L))
        assertEquals(Pose.PERCHED, sat.state.pose)
        assertTrue(Once(listOf(Clip.PERCH_LAND, Clip.PREEN), Clip.PERCH_IDLE) in sat.commands)
        val nap = CompanionDirector.reduce(sat.state, Tick(CompanionConfig.IDLE_NAP_MS, perchOffered = true))
        assertEquals(Pose.NAPPING, nap.state.pose)
        assertTrue(Loop(Clip.NAP) in nap.commands)
        assertTrue(Sound(CompanionDirector.SOUND_SLEEPY) in nap.commands)
        // Anything that happens wakes it: off the perch first.
        val woken = CompanionDirector.reduce(nap.state, React(Reaction.SAVED, CompanionConfig.IDLE_NAP_MS + 1L))
        assertEquals(Once(listOf(Clip.TAKE_OFF), Clip.HOVER), woken.commands.first())
        assertEquals(Pose.HOVER, woken.state.pose)
    }

    @Test
    fun theWalkThroughSendsItToItsPerchWhereTheBoxGuides() {
        val start = CompanionDirector.reduce(atHome(), CompanionEvent.Guide(true, 600L, boxOffered = true))
        assertTrue(start.state.guiding)
        assertTrue(FlyTo(SpotKind.PERCH) in start.commands)
        val landed = CompanionDirector.reduce(start.state, Arrived(1_400L))
        assertTrue(Chat(true, CompanionDirector.CHAT_GUIDE, guide = true) in landed.commands)
        assertTrue(landed.state.chatting)
        // While it guides, a pinch is a chirp and the box stays; reactions are sounds on the perch.
        val pinched = CompanionDirector.reduce(landed.state, CompanionEvent.Tapped(2_000L, perchOffered = true))
        assertEquals(listOf(Sound(CompanionDirector.SOUND_GREETING)), pinched.commands)
        assertTrue(pinched.state.chatting)
        assertEquals(listOf(Sound(CompanionDirector.SOUND_HAPPY)), CompanionDirector.reduce(landed.state, React(Reaction.TO, 2_100L)).commands)
        // It stays awake on its perch.
        assertTrue(CompanionDirector.reduce(landed.state, Tick(1_400L + CompanionConfig.IDLE_NAP_MS, perchOffered = true)).commands.isEmpty())
    }

    @Test
    fun theWalkThroughsDoneKeepsTheBoxAsTheChatAndSkipClosesIt() {
        val guiding = run(atHome(), CompanionEvent.Guide(true, 600L, boxOffered = true), Arrived(1_400L)).state
        val done = CompanionDirector.reduce(guiding, CompanionEvent.Guide(false, 9_000L, boxOffered = true, keepChat = true))
        assertEquals(listOf(Chat(true, CompanionDirector.CHAT_GUIDE_DONE, guide = false)), done.commands)
        assertTrue(done.state.chatting)
        assertFalse(done.state.guiding)
        val skipped = CompanionDirector.reduce(guiding, CompanionEvent.Guide(false, 9_000L, boxOffered = true))
        assertEquals(listOf(Chat(false, CompanionDirector.CHAT_GUIDE_SKIP)), skipped.commands)
        assertFalse(skipped.state.chatting)
        assertEquals(SpotKind.PERCH, skipped.state.at)
    }

    @Test
    fun withoutItsBoxOfferedItWaitsThenGoesWhenItCan() {
        val waiting = CompanionDirector.reduce(atHome(), CompanionEvent.Guide(true, 600L, boxOffered = false))
        assertTrue(waiting.state.guiding)
        assertTrue(waiting.commands.isEmpty())
        assertTrue(CompanionDirector.reduce(waiting.state, Tick(700L, perchOffered = true, boxOffered = false)).commands.isEmpty())
        assertTrue(FlyTo(SpotKind.PERCH) in CompanionDirector.reduce(waiting.state, Tick(800L, perchOffered = true)).commands)
        // Chatting already: the box turns to the walk-through where it is.
        val chat = CompanionDirector.reduce(chatting(), CompanionEvent.Guide(true, 9_000L, boxOffered = false))
        assertEquals(listOf(Chat(true, CompanionDirector.CHAT_GUIDE, guide = true)), chat.commands)
        // Started before Chupi shows: it greets at home first, then the tick sends it to its perch.
        val early = run(CompanionState(), CompanionEvent.Switch(true), CompanionEvent.Guide(true, 0L, boxOffered = true), CompanionEvent.Shown(10L), Arrived(900L)).state
        assertTrue(early.guiding)
        assertEquals(SpotKind.HOME, early.at)
        assertTrue(FlyTo(SpotKind.PERCH) in CompanionDirector.reduce(early, Tick(1_000L, perchOffered = true)).commands)
    }

    @Test
    fun itDoesntGoToRestWhileItGuides() {
        val guiding = CompanionDirector.reduce(atHome(0L), CompanionEvent.Guide(true, 0L, boxOffered = false)).state
        assertTrue(CompanionDirector.reduce(guiding, Tick(CompanionConfig.IDLE_PERCH_MS, perchOffered = false, boxOffered = false)).commands.isEmpty())
    }

    @Test
    fun aSpotThatMovesWhilePointingStillGoesHomeOnTime() {
        val pointing = run(atHome(), React(Reaction.FROM, 1_000L), Arrived(1_500L)).state
        val hold = pointing.returnAtMs!!
        val moved = run(pointing, CompanionEvent.Moved(2_000L), Arrived(2_300L)).state
        assertEquals(hold, moved.returnAtMs)
        assertTrue(FlyTo(SpotKind.HOME) in CompanionDirector.reduce(moved, Tick(hold, perchOffered = false)).commands)
    }

    @Test
    fun aReFlightKeepsTheIdleClockSoItStillGoesToRest() {
        // Its spot moved twice while it waited at home: it still perches IDLE_PERCH_MS after it got there.
        val moved = run(atHome(0L), CompanionEvent.Moved(20_000L), Arrived(20_600L), CompanionEvent.Moved(50_000L), Arrived(50_600L)).state
        assertEquals(0L, moved.idleSinceMs)
        assertTrue(FlyTo(SpotKind.PERCH) in CompanionDirector.reduce(moved, Tick(CompanionConfig.IDLE_PERCH_MS, perchOffered = true)).commands)
        // Something you did restarts it.
        val reacted = run(moved, React(Reaction.FROM, 55_000L), Arrived(55_500L)).state
        assertEquals(55_500L, reacted.idleSinceMs)
    }

    @Test
    fun movedSpotsFlyItAgainUnlessItIsFlying() {
        val s = atHome()
        assertTrue(FlyTo(SpotKind.HOME) in CompanionDirector.reduce(s, CompanionEvent.Moved(10L)).commands)
        val flying = CompanionDirector.reduce(s, React(Reaction.FROM, 20L)).state
        assertTrue(CompanionDirector.reduce(flying, CompanionEvent.Moved(30L)).commands.isEmpty())
    }

    /** Perched in its window after two idle minutes. */
    private fun perched(): CompanionState =
        run(atHome(0L), Tick(CompanionConfig.IDLE_PERCH_MS, perchOffered = true), Arrived(CompanionConfig.IDLE_PERCH_MS + 900L)).state

    @Test
    fun itStaysOnItsPerchWhenTheGlobeMovesUnlessThePerchIsHidden() {
        val sat = perched()
        assertEquals(Pose.PERCHED, sat.pose)
        // Its perch is a window of its own: a zoom or a window on the right moves nothing there.
        val kept = CompanionDirector.reduce(sat, CompanionEvent.Moved(200_000L, perchKept = true))
        assertTrue(kept.commands.isEmpty())
        assertEquals(sat, kept.state)
        // A globe grown over the perch window would draw over Chupi: it takes off and heads home.
        val covered = CompanionDirector.reduce(sat, CompanionEvent.Moved(200_000L, perchKept = false))
        assertEquals(Once(listOf(Clip.TAKE_OFF), Clip.HOVER), covered.commands.first())
        assertTrue(FlyTo(SpotKind.HOME) in covered.commands)
    }

    @Test
    fun aPerchWindowThatGoesSendsItHome() {
        // Closed while Chupi sits in it: off the branch, then home.
        val sat = perched()
        val lost = CompanionDirector.reduce(sat, CompanionEvent.PerchLost(200_000L))
        assertEquals(Once(listOf(Clip.TAKE_OFF), Clip.HOVER), lost.commands.first())
        assertTrue(FlyTo(SpotKind.HOME) in lost.commands)
        assertEquals(SpotKind.HOME, lost.state.at)
        assertEquals(Pose.HOVER, lost.state.pose)
        // Never shown while Chupi headed for it: home, no take-off.
        val heading = CompanionDirector.reduce(atHome(), CompanionEvent.Tapped(1_000L, perchOffered = true)).state
        val never = CompanionDirector.reduce(heading, CompanionEvent.PerchLost(9_000L))
        assertFalse(never.commands.any { it is Once })
        assertTrue(FlyTo(SpotKind.HOME) in never.commands)
        // Anywhere else, it changes nothing.
        assertTrue(CompanionDirector.reduce(atHome(), CompanionEvent.PerchLost(1_000L)).commands.isEmpty())
    }

    @Test
    fun goneForgetsTheRoomButKeepsTheSwitch() {
        val gone = CompanionDirector.reduce(atHome(), CompanionEvent.Gone).state
        assertTrue(gone.wanted)
        assertFalse(gone.shown)
    }
}
