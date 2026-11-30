package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.config.DestinationConfig
import com.uaybalam.globehop.core.destination.About
import com.uaybalam.globehop.core.destination.Destination
import com.uaybalam.globehop.core.destination.DestinationCodec
import com.uaybalam.globehop.core.destination.DestinationFreshness
import com.uaybalam.globehop.core.destination.Place
import com.uaybalam.globehop.core.destination.SerpApiPlaces
import com.uaybalam.globehop.core.destination.WikivoyageSummary
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.saved.SavedTrip
import com.uaybalam.globehop.data.destination.DestinationResponse
import com.uaybalam.globehop.data.destination.DestinationSource
import com.uaybalam.globehop.data.store.FileDestinationStore
import com.uaybalam.globehop.data.store.StoreRead
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

/** A destination's key (FR-44): the To airport and the language it's read in. */
data class DestinationKey(val iata: String, val language: String)

/** What the Trips window shows of a destination (UI-38, UI-40). [placesLoaded] is true once places have an answer. */
data class DestinationState(
    val about: About? = null,
    val aboutLoading: Boolean = false,
    val places: List<Place> = emptyList(),
    val placesLoading: Boolean = false,
    val placesLoaded: Boolean = false,
    val placesFailed: Boolean = false,
)

/**
 * Destination details (D31, FR-44), app-scoped. Each destination's About and places are kept in
 * `filesDir/destinations/<IATA>_<lang>.json`, each fresh for DESTINATION_TTL_DAYS. [load] asks only for what isn't
 * fresh: About at once, the places only for the Things to do tab, and never the places without the user's SerpApi key (D60). One
 * load per destination runs at a time. A part that fails isn't stored, and isn't asked again until the Trips window
 * opens again ([onWindowOpened]). The fake source's answers aren't stored. Logs `destination_requested`,
 * `destination_failed`, and `destination_loaded` when a load reads the file or gets an answer. Main thread; reads,
 * writes and requests run on Dispatchers.IO.
 */
class DestinationRepository(
    private val store: FileDestinationStore,
    private val scope: CoroutineScope,
    private val clock: Clock,
    source: DestinationSource?,
    /** Live services (D57): off, nothing loads (About and the places are live services). */
    private val live: () -> Boolean = { true },
) {
    /** Where About and the places come from; null turns them off (DBG `destination off`). */
    var source: DestinationSource? = source
        private set

    private val _states = MutableStateFlow<Map<DestinationKey, DestinationState>>(emptyMap())
    val states: StateFlow<Map<DestinationKey, DestinationState>> = _states.asStateFlow()

    private val _revision = MutableStateFlow(0)

    /** Bumped when the source changes or the cache goes (debug builds), so an open Trips window loads again. */
    val revision: StateFlow<Int> = _revision.asStateFlow()

    private val records = HashMap<DestinationKey, Destination>()
    private val fakeKeys = HashSet<DestinationKey>()
    private val readKeys = HashSet<DestinationKey>()
    private val failed = HashSet<Pair<DestinationKey, Part>>()
    private val jobs = HashMap<DestinationKey, Job>()

    private enum class Part(val code: String) { ABOUT("about"), PLACES("places") }

    fun key(trip: SavedTrip): DestinationKey =
        DestinationKey(trip.query.link.to, WikivoyageSummary.language(trip.query.language))

    /** Places need a source that can find them (the user's SerpApi key, D60) and Live services (D57). */
    fun placesOff(): Boolean = source?.placesOn != true || !live()

    /** The Trips window opened: parts that failed may be asked again. */
    fun onWindowOpened() = failed.clear()

    /**
     * [trip]'s destination: About, and the places when [withPlaces]. [airport] is the To airport, or null until the
     * airports load: About then waits for a title, and the places for the airport. The returned job ends when this load
     * has its answer, so Plan my trip can wait for the places (D38).
     */
    fun load(trip: SavedTrip, airport: Airport?, withPlaces: Boolean): Job {
        // Offline (D57): a finished job, so Plan my trip doesn't wait for places that won't come.
        if (!live()) return Job().apply { complete() }
        val key = key(trip)
        val previous = jobs[key]
        val job =
            scope.launch {
                previous?.join()
                refresh(key, trip, airport, withPlaces)
            }
        jobs[key] = job
        return job
    }

    /** A new SerpApi key (D60), or debug builds: [source] from now on (null turns the details off), with nothing kept in memory. */
    fun use(source: DestinationSource?) {
        this.source = source
        forget()
    }

    /** Debug builds (DBG `destination refresh`): the memory and the files go, so everything loads again. */
    fun clear() {
        forget()
        scope.launch { withContext(NonCancellable + Dispatchers.IO) { store.clear() } }
    }

    private fun forget() {
        jobs.values.forEach { it.cancel() }
        jobs.clear()
        records.clear()
        fakeKeys.clear()
        readKeys.clear()
        failed.clear()
        _states.value = emptyMap()
        _revision.value += 1
    }

    /**
     * About in the trip's language, else (D59) from English Wikivoyage under the airport's English city, so a Chinese
     * trip to a place Chinese Wikivoyage lacks still has one. Blocking.
     */
    private fun about(source: DestinationSource, key: DestinationKey, titles: List<String>, airport: Airport?): DestinationResponse<About?> {
        val first = source.about(key.iata, key.language, titles)
        val english = listOfNotNull(airport?.displayCity)
        if (key.language == DestinationConfig.WIKIVOYAGE_FALLBACK || first !is DestinationResponse.Ok || first.value != null || english.isEmpty()) return first
        return source.about(key.iata, DestinationConfig.WIKIVOYAGE_FALLBACK, english)
    }

    private suspend fun refresh(key: DestinationKey, trip: SavedTrip, airport: Airport?, withPlaces: Boolean) {
        val source = source ?: return
        val startMs = clock.uptimeMs()
        // The fake's answers are never mixed with stored ones.
        val fromDisk = source.cached && readKeys.add(key) && readFile(key)
        var record = records[key] ?: Destination(key.iata, key.language)
        val now = clock.nowEpochMs()
        // A Chinese trip (D59) tries the airport's Chinese city, Google's city (Chinese for it) and the Chinese aliases.
        val titles =
            if (key.language == ZH) {
                listOfNotNull(airport?.local?.displayCity, trip.destination?.city) + airport?.local?.aliases.orEmpty()
            } else {
                listOfNotNull(trip.destination?.city, airport?.displayCity)
            }
        val location = airport?.let { LatLon(it.lat, it.lon) }
        val wantAbout =
            titles.isNotEmpty() && !DestinationFreshness.isFresh(record.aboutFetchedAtEpochMs, now) &&
                (key to Part.ABOUT) !in failed
        val wantPlaces =
            withPlaces && location != null && !placesOff() &&
                !DestinationFreshness.isFresh(record.placesFetchedAtEpochMs, now) && (key to Part.PLACES) !in failed
        if (!wantAbout && !wantPlaces) {
            publish(key, record)
            if (fromDisk) loaded(key, record, SOURCE_DISK, startMs)
            return
        }
        publish(key, record, aboutLoading = wantAbout, placesLoading = wantPlaces)
        val parts = listOfNotNull(Part.ABOUT.takeIf { wantAbout }, Part.PLACES.takeIf { wantPlaces })
        GhLog.evt("destination_requested", "iata" to key.iata, "lang" to key.language, "parts" to parts.joinToString(",") { it.code })
        var fetched = false
        if (wantAbout) {
            when (val response = withContext(Dispatchers.IO) { about(source, key, titles, airport) }) {
                is DestinationResponse.Ok -> {
                    record = record.copy(about = response.value, aboutFetchedAtEpochMs = now)
                    fetched = true
                }
                is DestinationResponse.Failed -> fail(key, Part.ABOUT, response)
            }
        }
        if (wantPlaces) {
            // In English whatever the UI's language: the categories read Google's English place types (D59).
            val query = DestinationConfig.PLACES_QUERY
            when (val response = withContext(Dispatchers.IO) { source.places(key.iata, location, query, DestinationConfig.PLACES_LANGUAGE) }) {
                is DestinationResponse.Ok -> {
                    record = record.copy(places = SerpApiPlaces.nearby(response.value, location), placesFetchedAtEpochMs = now)
                    fetched = true
                }
                is DestinationResponse.Failed -> fail(key, Part.PLACES, response)
            }
        }
        records[key] = record
        if (fetched) {
            if (source.cached) save(record) else fakeKeys.add(key)
        }
        publish(key, record)
        when {
            fetched -> loaded(key, record, source.name, startMs)
            fromDisk -> loaded(key, record, SOURCE_DISK, startMs)
        }
    }

    /** Reads [key]'s file into [records]; true when it held a destination. */
    private suspend fun readFile(key: DestinationKey): Boolean {
        val name = DestinationConfig.DESTINATION_DIR + "/" + DestinationCodec.fileName(key.iata, key.language)
        return when (val read = withContext(Dispatchers.IO) { store.load(key.iata, key.language, clock.nowEpochMs()) }) {
            is StoreRead.Ok -> {
                records[key] = read.value
                true
            }
            is StoreRead.Corrupt -> {
                GhLog.evt("store_corrupt", "file" to name, "renamed" to read.renamedTo, "reason" to read.reason)
                false
            }
            StoreRead.Absent -> false
        }
    }

    private suspend fun save(record: Destination) {
        try {
            withContext(NonCancellable + Dispatchers.IO) { store.save(record) }
        } catch (e: IOException) {
            val name = DestinationConfig.DESTINATION_DIR + "/" + DestinationCodec.fileName(record.iata, record.language)
            GhLog.evt("store_write_failed", "file" to name, "reason" to e.javaClass.simpleName)
        }
    }

    private fun fail(key: DestinationKey, part: Part, response: DestinationResponse.Failed) {
        failed.add(key to part)
        GhLog.evt("destination_failed", "iata" to key.iata, "part" to part.code, "reason" to response.failure.code)
    }

    private fun loaded(key: DestinationKey, record: Destination, source: String, startMs: Long) {
        GhLog.evt(
            "destination_loaded",
            "iata" to key.iata,
            "lang" to key.language,
            "about" to (record.about != null),
            "places" to record.places.size,
            "source" to source,
            "ms" to clock.uptimeMs() - startMs,
        )
    }

    private fun publish(key: DestinationKey, record: Destination, aboutLoading: Boolean = false, placesLoading: Boolean = false) {
        val state =
            DestinationState(
                about = record.about,
                aboutLoading = aboutLoading,
                places = record.places,
                placesLoading = placesLoading,
                placesLoaded = record.placesFetchedAtEpochMs != null,
                placesFailed = (key to Part.PLACES) in failed,
            )
        _states.value = _states.value + (key to state)
    }

    private companion object {
        /** The language code of a trip saved in Chinese (D59). */
        const val ZH = "zh"
        const val SOURCE_DISK = "disk"
    }
}
