package com.uaybalam.globehop.core.tour

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TourRecordTest {
    @Test
    fun onlyAFreshInstallGetsTheTourByItself() {
        assertEquals(TourRecord.PENDING, TourRecord.firstSight(tripFile = false, recents = 0, savedTrips = 0))
        // Any one sign of earlier use makes it an existing install, which gets the tour from Settings only.
        assertEquals(TourRecord.EXISTING, TourRecord.firstSight(tripFile = true, recents = 0, savedTrips = 0))
        assertEquals(TourRecord.EXISTING, TourRecord.firstSight(tripFile = false, recents = 1, savedTrips = 0))
        assertEquals(TourRecord.EXISTING, TourRecord.firstSight(tripFile = false, recents = 0, savedTrips = 3))
    }

    @Test
    fun theStoredCodesRoundTrip() {
        for (record in TourRecord.entries) assertEquals(record, TourRecord.of(record.code))
        assertEquals(listOf("pending", "skipped", "done", "existing"), TourRecord.entries.map { it.code })
        // A missing or unknown code is decided again.
        assertNull(TourRecord.of(null))
        assertNull(TourRecord.of("finished"))
    }
}
