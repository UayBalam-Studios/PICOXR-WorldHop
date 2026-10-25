package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.trip.SelectSource
import org.junit.Assert.assertEquals
import org.junit.Test

class PickResolverTest {
    private val jfk = TestData.airport("JFK").latLon
    private val nearJfk = GlobePicker(TestData.index, GlobeGeometry.REFERENCE).candidates(jfk, focus = jfk)

    @Test
    fun oneCandidateIsSelectedFromTheGlobe() {
        assertEquals(PickResult.Select("JFK", SelectSource.GLOBE), PickResolver.resolve(jfk, nearJfk.take(1)))
    }

    @Test
    fun sevenCandidatesListTheFiveNearest() {
        val result = PickResolver.resolve(jfk, nearJfk.take(7)) as PickResult.ShowList
        assertEquals(nearJfk.take(5), result.list.airports)
        assertEquals(7, result.list.total)
        assertEquals(jfk, result.list.hit)
    }

    @Test
    fun noCandidatesShowTheMessageAtTheGlobeLevel() {
        assertEquals(PickResult.None, PickResolver.resolve(jfk, emptyList()))
    }
}
