package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.links.FlightProvider
import com.uaybalam.globehop.core.links.LinkQuery
import com.uaybalam.globehop.core.trip.RecentSearch
import com.uaybalam.globehop.core.trip.Recents
import com.uaybalam.globehop.data.store.FileRecentsStore
import com.uaybalam.globehop.data.store.StoreRead
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import java.io.IOException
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
 * The recent searches (FR-19, UI-10), app-scoped: newest first, at most MAX_RECENTS. recents.json is read on
 * Dispatchers.IO at startup, and each change is written there at once, one write at a time. Changes wait for the
 * first read, so an early search can't be lost under it. Main thread.
 */
class RecentsRepository(
    private val store: FileRecentsStore,
    private val scope: CoroutineScope,
    private val clock: Clock,
) {
    private val _items = MutableStateFlow<List<RecentSearch>>(emptyList())
    val items: StateFlow<List<RecentSearch>> = _items.asStateFlow()

    private val writes = Mutex()
    private val loaded =
        scope.async {
            when (val read = withContext(Dispatchers.IO) { store.load(clock.nowEpochMs()) }) {
                is StoreRead.Ok -> _items.value = read.value
                is StoreRead.Corrupt ->
                    GhLog.evt("store_corrupt", "file" to read.file, "renamed" to read.renamedTo, "reason" to read.reason)
                StoreRead.Absent -> Unit
            }
        }

    /** Returns once recents.json has been read (or found missing or corrupt). */
    suspend fun awaitLoaded() = loaded.await()

    /** A started search goes on top (`recents_saved count`). */
    fun record(query: LinkQuery, provider: FlightProvider) {
        val search = RecentSearch.of(query, provider, clock.nowEpochMs())
        scope.launch {
            loaded.await()
            val next = Recents.add(_items.value, search)
            _items.value = next
            if (write(next)) GhLog.evt("recents_saved", "count" to next.size)
        }
    }

    /** Settings' Clear recent searches, or DBG `clear_recents` (`recents_cleared`). */
    fun clear() {
        scope.launch {
            loaded.await()
            _items.value = emptyList()
            if (write(emptyList())) GhLog.evt("recents_cleared")
        }
    }

    /** Waits for the writes already asked for: World Hop is about to restart (D59). */
    suspend fun flush() {
        yield()
        writes.withLock {}
    }

    private suspend fun write(items: List<RecentSearch>): Boolean =
        try {
            withContext(NonCancellable) { writes.withLock { withContext(Dispatchers.IO) { store.save(items) } } }
            true
        } catch (e: IOException) {
            GhLog.evt("store_write_failed", "file" to FileRecentsStore.NAME, "reason" to e.javaClass.simpleName)
            false
        }
}
