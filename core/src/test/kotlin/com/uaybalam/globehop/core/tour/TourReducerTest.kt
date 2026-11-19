package com.uaybalam.globehop.core.tour

import com.uaybalam.globehop.core.trip.BlockReason
import com.uaybalam.globehop.core.trip.TripCheck
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TourReducerTest {
    private val noFrom = TripCheck.Blocked(BlockReason.NO_FROM)
    private val noTo = TripCheck.Blocked(BlockReason.NO_TO)
    private val noDates = TripCheck.Blocked(BlockReason.NO_DEPARTURE)

    private fun TourUpdate.lines() = events.map { it.format() }

    private fun TourState.then(action: TourAction, check: TripCheck = noFrom) = TourReducer.reduce(this, action, check)

    private val fresh = TourState(record = TourRecord.PENDING)
    private val welcome = fresh.then(TourAction.ShowWelcome(TourSource.LAUNCH, replay = false)).state
    private val steps = welcome.then(TourAction.ShowMe(nowMs = 1_000, cleared = false, recent = false)).state

    @Test
    fun theStepIsWhatBlocksTheSearch() {
        val expected =
            mapOf(
                BlockReason.NO_FROM to TourStep.FROM,
                BlockReason.NO_TO to TourStep.TO,
                BlockReason.SAME_AIRPORT to TourStep.TO,
                BlockReason.NO_DEPARTURE to TourStep.DATES,
                BlockReason.DEPARTURE_PAST to TourStep.DATES,
                BlockReason.TOO_FAR_AHEAD to TourStep.DATES,
                BlockReason.NO_RETURN to TourStep.DATES,
                BlockReason.RETURN_BEFORE_DEPARTURE to TourStep.DATES,
            )
        assertEquals(BlockReason.entries.toSet(), expected.keys)
        for ((reason, step) in expected) assertEquals("$reason", step, TourStep.of(TripCheck.Blocked(reason)))
        assertEquals(TourStep.SEARCH, TourStep.of(TripCheck.Ready))
        assertEquals(listOf(1, 2, 3, 4), TourStep.entries.map { it.number })
        assertEquals(4, TourStep.COUNT)
    }

    @Test
    fun theStepsFollowTheTripInAnyOrder() {
        assertEquals(TourCard.Step(TourStep.FROM), steps.card(noFrom))
        // To picked first: the card stays on From until From is set too.
        assertEquals(TourCard.Step(TourStep.FROM), steps.card(TripCheck.Blocked(BlockReason.NO_FROM)))
        assertEquals(TourCard.Step(TourStep.TO), steps.card(noTo))
        assertEquals(TourCard.Step(TourStep.TO), steps.card(TripCheck.Blocked(BlockReason.SAME_AIRPORT)))
        assertEquals(TourCard.Step(TourStep.DATES), steps.card(noDates))
        assertEquals(TourCard.Step(TourStep.SEARCH), steps.card(TripCheck.Ready))
    }

    @Test
    fun aFreshTourRunsFromTheWelcomeToTheResults() {
        assertNull(fresh.card(noFrom))
        assertEquals(TourCard.Welcome, welcome.card(noFrom))
        assertEquals(TourSource.LAUNCH, welcome.source)

        val started = welcome.then(TourAction.ShowMe(nowMs = 1_000, cleared = false, recent = false))
        assertEquals(listOf("EVT tour_started source=launch cleared=false recent=false"), started.lines())
        assertEquals(TourPhase.STEPS, started.state.phase)

        // The search writes DONE at once, so closing the app on the last card doesn't bring the welcome back.
        val searched = steps.then(TourAction.SearchStarted(TourMode.FARES, nowMs = 61_000), TripCheck.Ready)
        assertEquals(listOf("EVT tour_done mode=fares ms=60000", "EVT tour_record value=done reason=done"), searched.lines())
        assertEquals(TourRecord.DONE, searched.state.record)
        assertEquals(TourCard.Done(TourResult.LOADING), searched.state.card(TripCheck.Ready))

        val ready = searched.state.then(TourAction.Fares(TourResult.READY), TripCheck.Ready)
        assertTrue(ready.events.isEmpty())
        assertEquals(TourCard.Done(TourResult.READY), ready.state.card(TripCheck.Ready))
        assertEquals(TourCard.Done(TourResult.FAILED), searched.state.then(TourAction.Fares(TourResult.FAILED)).state.card(noFrom))

        val finished = ready.state.then(TourAction.Finish, TripCheck.Ready)
        assertEquals(listOf("EVT tour_closed card=done reason=done"), finished.lines())
        assertNull(finished.state.card(TripCheck.Ready))
        assertEquals(TourRecord.DONE, finished.state.record)
    }

    @Test
    fun withoutFaresTheLastCardIsTheBrowsers() {
        val searched = steps.then(TourAction.SearchStarted(TourMode.BROWSER, nowMs = 5_000), TripCheck.Ready).state
        assertEquals(TourCard.Done(TourResult.BROWSER), searched.card(TripCheck.Ready))
        // Fares never arrive in browser mode; a stray update changes nothing.
        assertEquals(searched, searched.then(TourAction.Fares(TourResult.READY)).state)
    }

    @Test
    fun skipEndsTheTourFromTheWelcomeOrAnyStep() {
        val fromWelcome = welcome.then(TourAction.Skip)
        assertEquals(
            listOf("EVT tour_skipped card=welcome source=launch", "EVT tour_record value=skipped reason=skip"),
            fromWelcome.lines(),
        )
        assertEquals(TourRecord.SKIPPED, fromWelcome.state.record)
        assertNull(fromWelcome.state.card(noFrom))

        for ((check, card) in listOf(noFrom to "from", noTo to "to", noDates to "dates", TripCheck.Ready to "search")) {
            val skipped = steps.then(TourAction.Skip, check)
            assertEquals("EVT tour_skipped card=$card source=launch", skipped.lines().first())
            assertEquals(TourPhase.OFF, skipped.state.phase)
        }

        // The last card has Done, not Skip.
        val done = steps.then(TourAction.SearchStarted(TourMode.FARES, nowMs = 2_000), TripCheck.Ready).state
        assertEquals(done, done.then(TourAction.Skip, TripCheck.Ready).state)
    }

    @Test
    fun aReplayLeavesTheRecordAloneUntilTheLastCard() {
        val replay = TourState(record = TourRecord.EXISTING).then(TourAction.ShowWelcome(TourSource.SETTINGS, replay = true)).state
        assertTrue(replay.replay)
        assertEquals(TourRecord.EXISTING, replay.record)

        val started = replay.then(TourAction.ShowMe(nowMs = 0, cleared = true, recent = true))
        assertEquals(listOf("EVT tour_started source=settings cleared=true recent=true"), started.lines())

        val skipped = started.state.then(TourAction.Skip)
        assertEquals(listOf("EVT tour_skipped card=from source=settings"), skipped.lines())
        assertEquals(TourRecord.EXISTING, skipped.state.record)

        // An install that had already finished it logs no second record.
        val again = TourState(record = TourRecord.DONE).then(TourAction.ShowWelcome(TourSource.SETTINGS, replay = true)).state
        val searched = again.then(TourAction.ShowMe(0, cleared = true, recent = false)).state.then(TourAction.SearchStarted(TourMode.FARES, 9), TripCheck.Ready)
        assertEquals(listOf("EVT tour_done mode=fares ms=9"), searched.lines())
    }

    @Test
    fun theResultsClosingEndsTheLastCardOnly() {
        assertTrue(steps.then(TourAction.ResultsClosed, noTo).events.isEmpty())
        val done = steps.then(TourAction.SearchStarted(TourMode.FARES, nowMs = 2_000), TripCheck.Ready).state
        val closed = done.then(TourAction.ResultsClosed, TripCheck.Ready)
        assertEquals(listOf("EVT tour_closed card=done reason=results_closed"), closed.lines())
        assertEquals(TourPhase.OFF, closed.state.phase)
    }

    @Test
    fun closingTheGlobeLeavesAPendingTourPending() {
        val gone = steps.then(TourAction.GlobeGone, noTo)
        assertEquals(listOf("EVT tour_closed card=to reason=globe"), gone.lines())
        assertEquals(TourRecord.PENDING, gone.state.record)
        assertTrue(gone.state.then(TourAction.GlobeGone).events.isEmpty())
    }

    @Test
    fun actionsOutOfPlaceChangeNothing() {
        assertEquals(steps, steps.then(TourAction.ShowMe(5, cleared = false, recent = false)).state)
        assertEquals(welcome, welcome.then(TourAction.SearchStarted(TourMode.FARES, 5), TripCheck.Ready).state)
        assertEquals(welcome, welcome.then(TourAction.Finish).state)
        assertEquals(fresh, fresh.then(TourAction.Skip).state)
    }

    @Test
    fun theRecordIsLoggedWithItsReason() {
        val stored = TourState().then(TourAction.Record(TourRecord.EXISTING, TourReducer.REASON_STORED))
        assertEquals(listOf("EVT tour_record value=existing reason=stored"), stored.lines())
        assertEquals(TourRecord.EXISTING, stored.state.record)
    }

    @Test
    fun eachCardHasItsPlace() {
        assertEquals(TourPlacement.BESIDE, TourCard.Welcome.placement)
        for (step in listOf(TourStep.FROM, TourStep.TO, TourStep.DATES)) assertEquals(TourPlacement.BESIDE, TourCard.Step(step).placement)
        assertEquals(TourPlacement.BESIDE_DOCK, TourCard.Step(TourStep.SEARCH).placement)
        assertEquals(TourPlacement.OVER_GLOBE, TourCard.Done(TourResult.READY).placement)
        assertEquals(TourPlacement.BESIDE, TourCard.Done(TourResult.BROWSER).placement)
    }
}
