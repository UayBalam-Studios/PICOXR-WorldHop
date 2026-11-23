package com.uaybalam.globehop.core.companion

import com.uaybalam.globehop.core.companion.CompanionCommand.Appear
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

/** D50 C3: Chupi's behaviour in the room, without AI. */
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
    fun aPinchSendsItToItsPerchToGreetYouWhereItsBubbleWillShow() {
        val tap = CompanionDirector.reduce(atHome(), CompanionEvent.Tapped(1_000L, perchOffered = true))
        assertTrue(FlyTo(SpotKind.PERCH) in tap.commands)
        val sat = CompanionDirector.reduce(tap.state, Arrived(1_600L))
        assertEquals(Pose.PERCHED, sat.state.pose)
        assertTrue(Once(listOf(Clip.PERCH_LAND), Clip.PERCH_IDLE) in sat.commands)
        assertTrue(Sound(CompanionDirector.SOUND_GREETING) in sat.commands)
        assertFalse(sat.commands.any { it is Once && Clip.PREEN in it.clips })
        // Pinched again on the perch, it stays and greets; napping, it wakes there.
        val again = CompanionDirector.reduce(sat.state, CompanionEvent.Tapped(2_000L, perchOffered = true))
        assertFalse(again.commands.any { it is FlyTo })
        assertTrue(Sound(CompanionDirector.SOUND_GREETING) in again.commands)
        val napping = sat.state.copy(pose = Pose.NAPPING, loop = Clip.NAP)
        val woken = CompanionDirector.reduce(napping, CompanionEvent.Tapped(3_000L, perchOffered = true))
        assertEquals(Pose.PERCHED, woken.state.pose)
        assertTrue(Loop(Clip.PERCH_IDLE) in woken.commands)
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
    fun aTourCardKeepsItHomeAndSilent() {
        val quiet = run(atHome(), React(Reaction.FROM, 500L), CompanionEvent.Quiet(true, 600L))
        assertTrue(quiet.state.quiet)
        assertEquals(SpotKind.HOME, quiet.state.at)
        val ignored = CompanionDirector.reduce(quiet.state, React(Reaction.TO, 700L))
        assertTrue(ignored.commands.isEmpty())
        val thinking = CompanionDirector.reduce(quiet.state, CompanionEvent.Thinking(true, 800L))
        assertFalse(thinking.commands.any { it is SoundLoop && it.id != null })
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
