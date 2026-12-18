package com.uaybalam.worldhop.domain

import com.uaybalam.worldhop.core.airports.AirportIndex
import com.uaybalam.worldhop.core.airports.AirportsFailure
import com.uaybalam.worldhop.core.airports.AirportsState
import com.uaybalam.worldhop.core.trip.BlockReason
import com.uaybalam.worldhop.core.trip.TripCheck
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchStatusTest {
    private val ready = AirportsState.Ready(AirportIndex(emptyList()), skipped = 0)
    private val noFrom = TripCheck.Blocked(BlockReason.NO_FROM)

    @Test
    fun theShelfPromptNeedsAnEmptyTripAndTheShelf() {
        // Board 21: neither airport, and the shelf (not its preview) shows.
        assertEquals(SearchStatus.ShelfPrompt, SearchStatus.of(ready, noFrom, shelfShowing = true))
        assertEquals(SearchStatus.Blocked(BlockReason.NO_FROM), SearchStatus.of(ready, noFrom))
        // From chosen: the trip's own sentence, shelf or not.
        assertEquals(
            SearchStatus.Blocked(BlockReason.NO_TO),
            SearchStatus.of(ready, TripCheck.Blocked(BlockReason.NO_TO), shelfShowing = true),
        )
        assertEquals(SearchStatus.Ready, SearchStatus.of(ready, TripCheck.Ready, to = "SEA", shelfShowing = true))
        assertEquals("SHELF_PROMPT", SearchStatus.ShelfPrompt.code)
    }

    @Test
    fun aDestinationWithoutFromNamesIt() {
        // Board 24, however To was chosen.
        assertEquals(SearchStatus.DestinationSet("SEA"), SearchStatus.of(ready, noFrom, to = "SEA"))
        // It wins over the shelf's prompt.
        assertEquals(SearchStatus.DestinationSet("SEA"), SearchStatus.of(ready, noFrom, to = "SEA", shelfShowing = true))
        assertEquals("DESTINATION_SET", SearchStatus.DestinationSet("SEA").code)
    }

    @Test
    fun loadingAndFailuresComeFirst() {
        assertEquals(SearchStatus.Loading, SearchStatus.of(AirportsState.Loading, noFrom, to = "SEA", shelfShowing = true))
        assertEquals(
            SearchStatus.DataFailed,
            SearchStatus.of(AirportsState.Failed(AirportsFailure.MISSING_FILE), noFrom, shelfShowing = true),
        )
        assertEquals(
            SearchStatus.DatesPassed,
            SearchStatus.of(ready, TripCheck.Blocked(BlockReason.NO_DEPARTURE), datesPassed = true, to = "SEA"),
        )
    }
}
