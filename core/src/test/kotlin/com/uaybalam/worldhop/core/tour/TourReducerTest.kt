package com.uaybalam.worldhop.core.tour

import com.uaybalam.worldhop.core.trip.BlockReason
import com.uaybalam.worldhop.core.trip.TripCheck
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TourReducerTest {
    private val noFrom = TripCheck.Blocked(BlockReason.NO_FROM)
    private val noTo = TripCheck.Blocked(BlockReason.NO_TO)
    private val noDates = TripCheck.Blocked(BlockReason.NO_DEPARTURE)

    private fun TourUpdate.lines() = events.map { it.format() }

    private fun TourState.then(action: TourAction, check: TripCheck = noFrom, hasTo: Boolean = true) = TourReducer.reduce(this, action, check, hasTo)

    /** The card for a trip that has a To unless [hasTo] says otherwise. */
    private fun TourState.cardOf(check: TripCheck, hasTo: Boolean = true) = card(check, hasTo)

    private val fresh = TourState(record = TourRecord.PENDING)
    private val welcome = fresh.then(TourAction.ShowWelcome(TourSource.LAUNCH, replay = false)).state
    private val steps = welcome.then(TourAction.ShowMe(nowMs = 1_000, cleared = false, recent = false)).state

    @Test
    fun withAToTheStepIsWhatBlocksTheSearch() {
        val expected =
            mapOf(
                BlockReason.NO_FROM to TourStep.FROM,
                BlockReason.NO_TO to TourStep.TO,
                BlockReason.SAME_AIRPORT to TourStep.FROM,
                BlockReason.NO_DEPARTURE to TourStep.DATES,
                BlockReason.DEPARTURE_PAST to TourStep.DATES,
                BlockReason.TOO_FAR_AHEAD to TourStep.DATES,
                BlockReason.NO_RETURN to TourStep.DATES,
                BlockReason.RETURN_BEFORE_DEPARTURE to TourStep.DATES,
            )
        assertEquals(BlockReason.entries.toSet(), expected.keys)
        for ((reason, step) in expected) assertEquals("$reason", step, TourStep.of(TripCheck.Blocked(reason), hasTo = true))
        assertEquals(TourStep.SEARCH, TourStep.of(TripCheck.Ready, hasTo = true))
    }

    @Test
    fun withoutAToItAsksWhereYoudLikeToGoFirst() {
        for (reason in BlockReason.entries) assertEquals("$reason", TourStep.TO, TourStep.of(TripCheck.Blocked(reason), hasTo = false))
        // D51: the destination comes before the airport you fly from.
        assertEquals(TourCard.Step(TourStep.TO), steps.cardOf(noFrom, hasTo = false))
        assertEquals("to", steps.then(TourAction.Skip, noFrom, hasTo = false).events.first().format().substringAfter("card=").substringBefore(' '))
    }

    @Test
    fun theStepsGroupIntoTheWelcomesThreeStages() {
        assertEquals(
            listOf(TourStage.PLACE, TourStage.FLIGHT, TourStage.FLIGHT, TourStage.FLIGHT),
            TourStep.entries.map { it.stage },
        )
        assertEquals(listOf(1, 2, 3), TourStage.entries.map { it.number })
        assertEquals(3, TourStage.COUNT)
        assertEquals(TourStage.DAYS, TourCard.Done(TourResult.READY).stage)
        assertNull(TourCard.Welcome.stage)
        assertNull(TourCard.Saved.stage)
    }

    @Test
    fun theStepsFollowTheTripInAnyOrder() {
        assertEquals(TourCard.Step(TourStep.FROM), steps.cardOf(noFrom))
        assertEquals(TourCard.Step(TourStep.TO), steps.cardOf(noTo))
        // The same airport twice asks for From again: To was the choice.
        assertEquals(TourCard.Step(TourStep.FROM), steps.cardOf(TripCheck.Blocked(BlockReason.SAME_AIRPORT)))
        assertEquals(TourCard.Step(TourStep.DATES), steps.cardOf(noDates))
        assertEquals(TourCard.Step(TourStep.SEARCH), steps.cardOf(TripCheck.Ready))
    }

    @Test
    fun aFreshTourRunsFromTheWelcomeToTheResults() {
        assertNull(fresh.cardOf(noFrom))
        assertEquals(TourCard.Welcome, welcome.cardOf(noFrom))
        assertEquals(TourSource.LAUNCH, welcome.source)

        val started = welcome.then(TourAction.ShowMe(nowMs = 1_000, cleared = false, recent = false))
        assertEquals(listOf("EVT tour_started source=launch cleared=false recent=false"), started.lines())
        assertEquals(TourPhase.STEPS, started.state.phase)

        // The search writes DONE at once, so closing the app on the last card doesn't bring the welcome back.
        val searched = steps.then(TourAction.SearchStarted(TourMode.FARES, nowMs = 61_000), TripCheck.Ready)
        assertEquals(listOf("EVT tour_done mode=fares ms=60000", "EVT tour_record value=done reason=done"), searched.lines())
        assertEquals(TourRecord.DONE, searched.state.record)
        assertEquals(TourCard.Done(TourResult.LOADING), searched.state.cardOf(TripCheck.Ready))

        val ready = searched.state.then(TourAction.Fares(TourResult.READY), TripCheck.Ready)
        assertTrue(ready.events.isEmpty())
        assertEquals(TourCard.Done(TourResult.READY), ready.state.cardOf(TripCheck.Ready))
        assertEquals(TourCard.Done(TourResult.FAILED), searched.state.then(TourAction.Fares(TourResult.FAILED)).state.cardOf(noFrom))

        val finished = ready.state.then(TourAction.Finish, TripCheck.Ready)
        assertEquals(listOf("EVT tour_closed card=done reason=done"), finished.lines())
        assertNull(finished.state.cardOf(TripCheck.Ready))
        assertEquals(TourRecord.DONE, finished.state.record)
    }

    @Test
    fun withoutFaresTheLastCardIsTheBrowsers() {
        val searched = steps.then(TourAction.SearchStarted(TourMode.BROWSER, nowMs = 5_000), TripCheck.Ready).state
        assertEquals(TourCard.Done(TourResult.BROWSER), searched.cardOf(TripCheck.Ready))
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
        assertNull(fromWelcome.state.cardOf(noFrom))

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
    fun savingAFareLeadsToTheTripSavedCard() {
        assertTrue(steps.then(TourAction.TripSaved, TripCheck.Ready).events.isEmpty())
        val done = steps.then(TourAction.SearchStarted(TourMode.FARES, nowMs = 2_000), TripCheck.Ready).state
        val saved = done.then(TourAction.TripSaved, TripCheck.Ready)
        assertEquals(listOf("EVT tour_saved source=launch"), saved.lines())
        assertEquals(TourCard.Saved, saved.state.cardOf(TripCheck.Ready))
        // The results window goes as Trips opens: that doesn't end the card.
        assertEquals(saved.state, saved.state.then(TourAction.ResultsClosed, TripCheck.Ready).state)
        assertEquals(saved.state, saved.state.then(TourAction.Skip, TripCheck.Ready).state)
        val finished = saved.state.then(TourAction.Finish, TripCheck.Ready)
        assertEquals(listOf("EVT tour_closed card=saved reason=done"), finished.lines())
        assertEquals(TourPhase.OFF, finished.state.phase)
        assertEquals(TourRecord.DONE, finished.state.record)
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
        for (step in listOf(TourStep.FROM, TourStep.TO)) assertEquals(TourPlacement.BESIDE, TourCard.Step(step).placement)
        // The calendar opens on the right (2026-11-29), so its step's card hangs under the dock.
        assertEquals(TourPlacement.UNDER_DOCK, TourCard.Step(TourStep.DATES).placement)
        assertEquals(TourPlacement.BESIDE_DOCK, TourCard.Step(TourStep.SEARCH).placement)
        // D51: what came of the search and the trip saved hang under the dock, off the globe and the windows on the right.
        for (result in TourResult.entries) assertEquals(TourPlacement.UNDER_DOCK, TourCard.Done(result).placement)
        assertEquals(TourPlacement.UNDER_DOCK, TourCard.Saved.placement)
    }

    @Test
    fun offlineAPlanSavedInTheStepsLeadsStraightToTheTripSaved() {
        val saved = steps.then(TourAction.PlanSaved(nowMs = 3_500), TripCheck.Ready)
        assertEquals(
            listOf("EVT tour_done mode=plan ms=2500", "EVT tour_record value=done reason=done", "EVT tour_saved source=launch"),
            saved.lines(),
        )
        assertEquals(TourCard.Saved, saved.state.cardOf(TripCheck.Ready))
        assertEquals(TourRecord.DONE, saved.state.record)
        // Not from the welcome, and only once.
        assertTrue(welcome.then(TourAction.PlanSaved(nowMs = 3_500)).events.isEmpty())
        assertTrue(saved.state.then(TourAction.PlanSaved(nowMs = 4_000), TripCheck.Ready).events.isEmpty())
    }
}
