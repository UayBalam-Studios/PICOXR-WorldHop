package com.uaybalam.globehop.data.store

import com.uaybalam.globehop.core.destination.About
import com.uaybalam.globehop.core.destination.Destination
import com.uaybalam.globehop.core.destination.Place
import com.uaybalam.globehop.core.fares.FareOption
import com.uaybalam.globehop.core.fares.FareQuery
import com.uaybalam.globehop.core.fares.FareSegment
import com.uaybalam.globehop.core.links.FlightProvider
import com.uaybalam.globehop.core.links.LinkQuery
import com.uaybalam.globehop.core.saved.SavedTrip
import com.uaybalam.globehop.core.trip.Field
import com.uaybalam.globehop.core.trip.RecentSearch
import com.uaybalam.globehop.core.trip.TripCodec
import com.uaybalam.globehop.core.trip.TripDraft
import com.uaybalam.globehop.core.trip.TripType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.time.LocalDate

/** DATA-06 on the JVM: atomic writes, absent files, and corrupt files renamed aside. */
class FileStoresTest {
    @get:Rule val folder = TemporaryFolder()

    private val trip =
        TripDraft("TIJ", "CUN", TripType.ROUND_TRIP, 2, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 17), Field.TO)

    private fun names(dir: File) = dir.list().orEmpty().sorted()

    @Test
    fun aSavedTripLoadsBack() {
        val dir = folder.root
        val store = FileTripStore { dir }
        store.save(trip)
        assertEquals(StoreRead.Ok(trip), store.load(nowEpochMs = 1))
        assertEquals(TripCodec.encode(trip), File(dir, "trip.json").readText())
        // A second save replaces the file and leaves no temporary file behind.
        store.save(trip.copy(passengers = 3))
        assertEquals(StoreRead.Ok(trip.copy(passengers = 3)), store.load(nowEpochMs = 1))
        assertEquals(listOf("trip.json"), names(dir))
    }

    @Test
    fun aMissingFileIsAbsent() {
        assertEquals(StoreRead.Absent, FileTripStore { folder.root }.load(nowEpochMs = 1))
        assertEquals(StoreRead.Absent, FileRecentsStore { folder.root }.load(nowEpochMs = 1))
        assertEquals(StoreRead.Absent, FileSavedTripsStore { folder.root }.load(nowEpochMs = 1))
    }

    @Test
    fun savedTripsLoadBackAndACorruptFileIsSetAside() {
        val dir = folder.root
        val store = FileSavedTripsStore { dir }
        val link = LinkQuery("TIJ", "SJD", TripType.ROUND_TRIP, LocalDate.of(2026, 12, 9), LocalDate.of(2026, 12, 16), 1)
        val query = FareQuery(link, "USD", "en", "us")
        val fare = FareOption(142, 215, 0, listOf("Volaris"), null, null, listOf(FareSegment("TIJ", "SJD", null, "Y4", "940")))
        val trips = listOf(SavedTrip.of("a", query, fare, nowMs = 5))
        store.save(trips)
        assertEquals(StoreRead.Ok(trips), store.load(nowEpochMs = 1))
        assertEquals(listOf("saved_trips.json"), names(dir))
        File(dir, "saved_trips.json").writeText("x")
        assertEquals(StoreRead.Corrupt("saved_trips.json", "saved_trips.json.corrupt-9", "json"), store.load(nowEpochMs = 9))
    }

    @Test
    fun aCorruptFileIsRenamedAndReadsAsEmpty() {
        val dir = folder.root
        File(dir, "trip.json").writeText("{broken")
        val store = FileTripStore { dir }
        assertEquals(StoreRead.Corrupt("trip.json", "trip.json.corrupt-1234", "json"), store.load(nowEpochMs = 1234))
        assertFalse(File(dir, "trip.json").exists())
        assertEquals("{broken", File(dir, "trip.json.corrupt-1234").readText())
        assertEquals(StoreRead.Absent, store.load(nowEpochMs = 1235))
        // Saving again starts a fresh file next to the corrupt one.
        store.save(trip)
        assertEquals(listOf("trip.json", "trip.json.corrupt-1234"), names(dir))
    }

    @Test
    fun destinationsLoadBackPerAirportAndLanguage() {
        val store = FileDestinationStore { folder.root }
        val dir = File(folder.root, "destinations")
        val about = About("Los Cabos", "Two towns at the tip of Baja.", 23.0636, -109.6973, null, null)
        val place = Place("Playa Chileno", "Beach", listOf("beach"), 22.9467, -109.8064, 4.7, 6420, null, null)
        val sjd = Destination("SJD", "en", about, 5, listOf(place), 6)
        assertEquals(StoreRead.Absent, store.load("SJD", "en", nowEpochMs = 1))
        store.save(sjd)
        store.save(Destination("SJD", "es"))
        assertEquals(StoreRead.Ok(sjd), store.load("SJD", "en", nowEpochMs = 1))
        assertEquals(listOf("SJD_en.json", "SJD_es.json"), names(dir))
        File(dir, "SJD_es.json").writeText("x")
        assertEquals(StoreRead.Corrupt("SJD_es.json", "SJD_es.json.corrupt-9", "json"), store.load("SJD", "es", nowEpochMs = 9))
        // DBG `destination refresh` drops them all.
        store.clear()
        assertEquals(emptyList<String>(), names(dir))
    }

    @Test
    fun recentsLoadBackNewestFirst() {
        val store = FileRecentsStore { folder.root }
        val items =
            listOf(
                RecentSearch("MEX", "CUN", TripType.ROUND_TRIP, 2, trip.departure!!, trip.returnDate, FlightProvider.KAYAK, 3),
                RecentSearch("TIJ", "MEX", TripType.ONE_WAY, 1, trip.departure!!, null, FlightProvider.GOOGLE_FLIGHTS, 2),
            )
        store.save(items)
        assertEquals(StoreRead.Ok(items), store.load(nowEpochMs = 1))
        store.save(emptyList())
        assertEquals(StoreRead.Ok(emptyList<RecentSearch>()), store.load(nowEpochMs = 1))
        assertTrue(names(folder.root) == listOf("recents.json"))
    }
}
