package com.uaybalam.globehop.data.store

import com.uaybalam.globehop.core.itinerary.Itinerary
import com.uaybalam.globehop.core.itinerary.ItineraryDay
import com.uaybalam.globehop.core.itinerary.ItineraryStop
import com.uaybalam.globehop.core.itinerary.PlaceSnapshot
import com.uaybalam.globehop.core.itinerary.StopKind
import com.uaybalam.globehop.core.itinerary.TimeOfDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException
import java.time.LocalDate
import java.time.LocalTime

/** D38's plans on the JVM: one file per trip, DATA-06's rules, and the prune after a clean saved-trips read. */
class FileItineraryStoreTest {
    @get:Rule val folder = TemporaryFolder()

    private fun plan(tripId: String) =
        Itinerary(
            tripId = tripId,
            createdAtEpochMs = 1,
            language = "en-US",
            model = "claude-opus-5-5",
            promptVersion = 3,
            days =
                listOf(
                    ItineraryDay(
                        1,
                        LocalDate.of(2026, 12, 9),
                        listOf(
                            ItineraryStop.arrival(LocalTime.of(9, 50), "SJD", "Tijuana", listOf("Volaris")),
                            ItineraryStop(
                                StopKind.SUGGESTED,
                                TimeOfDay.AFTERNOON,
                                "Lunch at Flora Farms",
                                place = PlaceSnapshot("Flora Farms", "Farm restaurant", "ChIJ", "https://serpapi.com/x.jpg", 23.0857, -109.6532),
                            ),
                        ),
                    ),
                ),
        )

    private val dir get() = File(folder.root, "itineraries")

    private fun names() = dir.list().orEmpty().sorted()

    @Test
    fun aPlanLoadsBackPerTrip() {
        val store = FileItineraryStore { folder.root }
        assertEquals(StoreRead.Absent, store.load("a", nowEpochMs = 1))
        store.save(plan("a"))
        store.save(plan("b"))
        assertEquals(StoreRead.Ok(plan("a")), store.load("a", nowEpochMs = 1))
        assertEquals(listOf("a.json", "b.json"), names())
        store.delete("a")
        assertEquals(listOf("b.json"), names())
    }

    @Test
    fun anEditedPlanKeepsWhenItWasEdited() {
        // D39: the human's edits are saved with the plan, and a later write replaces the earlier one.
        val store = FileItineraryStore { folder.root }
        store.save(plan("a"))
        val edited = plan("a").copy(editedAtEpochMs = 1_800_000_000_000)
        store.save(edited)
        assertEquals(StoreRead.Ok(edited), store.load("a", nowEpochMs = 1))
        assertEquals(listOf("a.json"), names())
    }

    @Test
    fun aCorruptPlanIsSetAsideAndAnUnsafeIdHasNoFile() {
        val store = FileItineraryStore { folder.root }
        store.save(plan("a"))
        File(dir, "a.json").writeText("{")
        val read = store.load("a", nowEpochMs = 7)
        assertTrue(read.toString(), read is StoreRead.Corrupt && read.renamedTo == "a.json.corrupt-7")
        assertEquals(StoreRead.Absent, store.load("../saved_trips", nowEpochMs = 1))
        assertTrue(runCatching { store.save(plan("../x")) }.exceptionOrNull() is IOException)
    }

    @Test
    fun thePruneKeepsSavedTripsAndOtherFiles() {
        val store = FileItineraryStore { folder.root }
        listOf("keep", "gone", "also-gone").forEach { store.save(plan(it)) }
        File(dir, "keep.json.tmp").writeText("x")
        File(dir, "gone.json.corrupt-5").writeText("x")
        assertEquals(2, store.prune(setOf("keep")))
        assertEquals(listOf("gone.json.corrupt-5", "keep.json", "keep.json.tmp"), names())
        // Nothing to prune without the folder.
        assertEquals(0, FileItineraryStore { File(folder.root, "none") }.prune(emptySet()))
    }
}
