package com.uaybalam.globehop.ui.windows.trips

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaceFiltersTest {
    // SegmentControl's 4 dp gaps and 4 dp padding at each end; it gives every item the widest one's width.
    private fun fit(widths: List<Float>, available: Float) = fittingCount(widths, gap = 4f, padding = 4f, available = available)

    @Test
    fun everythingFits() {
        // 4 + 3 × 120 + 2 × 4 + 4 = 376.
        assertEquals(3, fit(listOf(56f, 100f, 120f), available = 376f))
    }

    @Test
    fun theFirstThatDoesNotFitEndsTheRow() {
        assertEquals(2, fit(listOf(56f, 100f, 120f), available = 375.9f))
        // A narrower one after it stays out too: the categories after it have fewer places.
        assertEquals(2, fit(listOf(56f, 100f, 300f, 60f), available = 300f))
    }

    @Test
    fun aWideLabelWidensEveryItem() {
        // Two items of 56 fit in 124; with a 100 second, both are 100: 4 + 200 + 4 + 4 = 212.
        assertEquals(2, fit(listOf(56f, 56f), available = 124f))
        assertEquals(1, fit(listOf(56f, 100f), available = 211f))
        assertEquals(2, fit(listOf(56f, 100f), available = 212f))
    }

    @Test
    fun noRoomOrNoItems() {
        assertEquals(0, fit(listOf(56f), available = 63f))
        assertEquals(1, fit(listOf(56f), available = 64f))
        assertEquals(0, fit(emptyList(), available = 1000f))
    }
}
