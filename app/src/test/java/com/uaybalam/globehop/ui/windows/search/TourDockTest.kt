package com.uaybalam.globehop.ui.windows.search

import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.tour.TourCard
import com.uaybalam.globehop.core.tour.TourResult
import com.uaybalam.globehop.core.tour.TourStep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** D44: how the dock looks under each tour card (boards 25–28), and which hints still show. */
class TourDockTest {
    @Test
    fun eachStepHighlightsItsControlAndDimsWhatItsBoardDims() {
        val from = TourDock.of(TourCard.Step(TourStep.FROM))
        assertEquals(DockControl.FROM, from.target)
        assertEquals(1f, from.alphaOf(DockControl.FROM))
        for (control in listOf(DockControl.TO, DockControl.SWAP, DockControl.DATES, DockControl.SEARCH)) {
            assertEquals("$control", UiConfig.TOUR_DIM_ALPHA, from.alphaOf(control))
        }

        val to = TourDock.of(TourCard.Step(TourStep.TO))
        assertEquals(DockControl.TO, to.target)
        assertEquals(setOf(DockControl.DATES, DockControl.SEARCH), to.dimmed)

        val dates = TourDock.of(TourCard.Step(TourStep.DATES))
        assertEquals(DockControl.DATES, dates.target)
        assertEquals(setOf(DockControl.SEARCH), dates.dimmed)

        // Step 4 softens everything but Search (board 28 draws them at 60%).
        val search = TourDock.of(TourCard.Step(TourStep.SEARCH))
        assertEquals(DockControl.SEARCH, search.target)
        assertEquals(UiConfig.TOUR_SOFT_DIM_ALPHA, search.alphaOf(DockControl.FROM))
        assertEquals(1f, search.alphaOf(DockControl.SEARCH))

        for (dock in listOf(from, to, dates, search)) assertEquals(1f, dock.columnAlpha)
    }

    @Test
    fun theWelcomeDimsTheDockAndTheColumnAndTheLastCardNothing() {
        val welcome = TourDock.of(TourCard.Welcome)
        assertNull(welcome.target)
        for (control in DockControl.entries) assertEquals(UiConfig.TOUR_WELCOME_DIM_ALPHA, welcome.alphaOf(control))
        assertEquals(UiConfig.TOUR_WELCOME_DIM_ALPHA, welcome.columnAlpha)

        assertEquals(TourDock.NONE, TourDock.of(TourCard.Done(TourResult.READY)))
        assertEquals(TourDock.NONE, TourDock.of(null))
    }

    @Test
    fun underACardOnlyWarningsStillShowAsHints() {
        val guidance = HintLine("Choose your dates.", "blocked_no_departure", warning = false, ready = false)
        val warning = HintLine("From and To are the same airport.", "blocked_same_airport", warning = true, ready = false)
        assertTrue(guidance.shownWithTour(touring = false))
        assertFalse(guidance.shownWithTour(touring = true))
        assertTrue(warning.shownWithTour(touring = true))
    }
}
