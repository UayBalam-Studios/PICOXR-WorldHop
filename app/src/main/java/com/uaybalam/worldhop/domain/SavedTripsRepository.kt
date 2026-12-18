package com.uaybalam.worldhop.domain

import com.uaybalam.worldhop.core.config.SavedTripsConfig
import com.uaybalam.worldhop.core.fares.FareDestination
import com.uaybalam.worldhop.core.fares.FareOption
import com.uaybalam.worldhop.core.fares.FareQuery
import com.uaybalam.worldhop.core.saved.PriceCheck
import com.uaybalam.worldhop.core.saved.SavedTrip
import com.uaybalam.worldhop.core.saved.SavedTrips
import com.uaybalam.worldhop.data.store.FileSavedTripsStore
import com.uaybalam.worldhop.data.store.StoreRead
import com.uaybalam.worldhop.log.GhLog
import com.uaybalam.worldhop.platform.Clock
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

/**
 * The saved trips (D30, FR-30 to FR-38), app-scoped: newest first, at most MAX_SAVED_TRIPS. saved_trips.json is read on
 * Dispatchers.IO at startup (`saved_trips_loaded`), and each change is written there at once, one write at a time.
 * Changes wait for the first read, so nothing saved early is lost under it. The last delete can be undone within
 * UNDO_MS, and a second delete makes the first final (FR-37). Main thread.
 */
class SavedTripsRepository(
    private val store: FileSavedTripsStore,
    private val scope: CoroutineScope,
    private val clock: Clock,
) {
    private val _items = MutableStateFlow<List<SavedTrip>>(emptyList())
    val items: StateFlow<List<SavedTrip>> = _items.asStateFlow()

    private val _loaded = MutableStateFlow(false)

    /** True once saved_trips.json has been read (or found missing or corrupt). */
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    private val writes = Mutex()
    private var readCorrupt = false
    private var lastRemoval: SavedTrips.Removal? = null
    private var removedAtMs = 0L

    private val load =
        scope.async {
            val startMs = clock.uptimeMs()
            when (val read = withContext(Dispatchers.IO) { store.load(clock.nowEpochMs()) }) {
                is StoreRead.Ok -> _items.value = read.value
                is StoreRead.Corrupt -> {
                    readCorrupt = true
                    GhLog.evt("store_corrupt", "file" to read.file, "renamed" to read.renamedTo, "reason" to read.reason)
                }
                StoreRead.Absent -> Unit
            }
            _loaded.value = true
            GhLog.evt("saved_trips_loaded", "count" to _items.value.size, "ms" to clock.uptimeMs() - startMs)
        }

    fun find(id: String?): SavedTrip? = id?.let { wanted -> _items.value.firstOrNull { it.id == wanted } }

    /**
     * True once saved_trips.json has read cleanly or was missing; false when it was corrupt. Files kept per trip (the
     * plans, D38) are pruned only after a clean read, so a corrupt file can't take them with it.
     */
    suspend fun readCleanly(): Boolean {
        load.await()
        return !readCorrupt
    }

    /**
     * Save (FR-32): [fare] from [query]'s search becomes the newest trip, with that search's [destination] (FR-40),
     * unless it's saved already or the list is full.
     */
    suspend fun save(query: FareQuery, fare: FareOption, destination: FareDestination? = null): SavedTrips.AddResult {
        load.await()
        val trip = SavedTrip.of(UUID.randomUUID().toString(), query, fare, clock.nowEpochMs(), destination)
        val result = SavedTrips.add(_items.value, trip)
        if (result is SavedTrips.AddResult.Added) commit(result.items)
        return result
    }

    /**
     * Offline mode's Save plan (D57): [query]'s trip becomes the newest, as a plan with no fare, unless its plan is saved
     * already or the list is full.
     */
    suspend fun savePlan(query: FareQuery): SavedTrips.AddResult {
        load.await()
        val result = SavedTrips.add(_items.value, SavedTrip.plan(UUID.randomUUID().toString(), query, clock.nowEpochMs()))
        if (result is SavedTrips.AddResult.Added) commit(result.items)
        return result
    }

    /** Delete (FR-37): trip [id] leaves the list, and it's the one [undoDelete] can bring back (`saved_trip_deleted`). */
    suspend fun delete(id: String): SavedTrips.Removal? {
        load.await()
        val removal = SavedTrips.remove(_items.value, id) ?: return null
        lastRemoval = removal
        removedAtMs = clock.uptimeMs()
        commit(removal.items)
        GhLog.evt("saved_trip_deleted", "id" to id, "index" to removal.index + 1)
        return removal
    }

    /** Undo (FR-37): the last deleted trip back at its index, within UNDO_MS (`saved_trip_restored`). */
    suspend fun undoDelete(): SavedTrip? {
        load.await()
        val removal = lastRemoval ?: return null
        lastRemoval = null
        if (clock.uptimeMs() - removedAtMs > SavedTripsConfig.UNDO_MS) return null
        val items = SavedTrips.restore(_items.value, removal)
        commit(items)
        GhLog.evt("saved_trip_restored", "id" to removal.trip.id, "index" to items.indexOf(removal.trip) + 1)
        return removal.trip
    }

    /** Trip [id]'s note (FR-36, `saved_trip_note`); unchanged text writes nothing. */
    fun setNote(id: String, text: String) {
        scope.launch {
            load.await()
            val trip = find(id) ?: return@launch
            if (trip.note == text) return@launch
            commit(SavedTrips.withNote(_items.value, id, text, clock.nowEpochMs()))
            GhLog.evt("saved_trip_note", "id" to id, "chars" to text.length.coerceAtMost(SavedTripsConfig.NOTE_MAX_CHARS))
        }
    }

    /** Refresh price's result for trip [id] (FR-38): the check, and a new point when it found the flight's [price]. */
    fun recordCheck(id: String, check: PriceCheck, price: Int?) {
        scope.launch {
            load.await()
            commit(SavedTrips.withCheck(_items.value, id, check, price))
        }
    }

    /** Debug builds: the whole list at once (DBG `trips_seed`, `trips_clear`). */
    fun replaceAll(items: List<SavedTrip>) {
        scope.launch {
            load.await()
            lastRemoval = null
            commit(items.take(SavedTripsConfig.MAX_SAVED_TRIPS))
        }
    }

    /** Waits for the writes already asked for: World Hop is about to restart (D59). */
    suspend fun flush() {
        yield()
        writes.withLock {}
    }

    /** Shows [items] at once and writes them, one write at a time, each writing the list as it then stands. */
    private fun commit(items: List<SavedTrip>) {
        _items.value = items
        scope.launch {
            try {
                withContext(NonCancellable) {
                    writes.withLock {
                        val snapshot = _items.value
                        withContext(Dispatchers.IO) { store.save(snapshot) }
                    }
                }
            } catch (e: IOException) {
                GhLog.evt("store_write_failed", "file" to FileSavedTripsStore.NAME, "reason" to e.javaClass.simpleName)
            }
        }
    }
}
