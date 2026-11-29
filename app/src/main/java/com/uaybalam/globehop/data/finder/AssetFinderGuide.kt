package com.uaybalam.globehop.data.finder

import com.uaybalam.globehop.core.airports.AirportsState
import com.uaybalam.globehop.core.config.FinderConfig
import com.uaybalam.globehop.core.finder.Guide
import com.uaybalam.globehop.core.finder.GuideCodec
import com.uaybalam.globehop.core.finder.GuideFile
import com.uaybalam.globehop.core.finder.Idea
import com.uaybalam.globehop.core.finder.IdeasCodec
import com.uaybalam.globehop.core.finder.IdeasFile
import com.uaybalam.globehop.core.landmarks.ShelfCatalog
import com.uaybalam.globehop.data.landmarks.LandmarkSource
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Chupi's built-in guide (D56): `assets/finder/places.json`, read on Dispatchers.IO once the airports and the shelf have
 * loaded, and checked against both through `:core`'s GuideCodec. Logs `finder_guide_loaded places ms`, or
 * `finder_guide_failed reason errors` (a missing file, or its first broken rule), after which [guide] stays null and
 * Chupi offers no questionnaire.
 */
class AssetFinderGuide(
    private val source: LandmarkSource,
    airports: StateFlow<AirportsState>,
    shelf: StateFlow<ShelfCatalog?>,
    shelfLoaded: StateFlow<Boolean>,
    scope: CoroutineScope,
    private val clock: Clock,
) {
    private val _guide = MutableStateFlow<Guide?>(null)

    /** The guide's places; null while loading, or when the file failed. */
    val guide: StateFlow<Guide?> = _guide.asStateFlow()

    init {
        scope.launch {
            val ready = airports.first { it !is AirportsState.Loading } as? AirportsState.Ready
            shelfLoaded.first { it }
            _guide.value = withContext(Dispatchers.IO) { load(ready, shelf.value) }
        }
    }

    private fun load(airports: AirportsState.Ready?, shelf: ShelfCatalog?): Guide? {
        val start = clock.elapsedRealtimeMs()
        val text =
            try {
                source.open(FinderConfig.DIR + "/" + FinderConfig.FILE).bufferedReader().use { it.readText() }
            } catch (e: IOException) {
                GhLog.evt("finder_guide_failed", "reason" to "missing", "errors" to 1)
                return null
            }
        return when (val file = GuideCodec.decode(text, airports?.index, shelf)) {
            is GuideFile.Invalid -> {
                GhLog.evt("finder_guide_failed", "reason" to file.errors.first(), "errors" to file.errors.size)
                null
            }
            is GuideFile.Ok -> {
                GhLog.evt("finder_guide_loaded", "places" to file.guide.places.size, "ms" to clock.elapsedRealtimeMs() - start)
                file.guide.withIdeas(ideas(file.guide))
            }
        }
    }

    /**
     * Chupi's ideas for [guide]'s places (D57, offline Plan my trip): `assets/finder/ideas.json`. A missing or broken file
     * turns off only the guide's plans (`ideas_failed`); the finder doesn't need them.
     */
    private fun ideas(guide: Guide): Map<String, List<Idea>> {
        val start = clock.elapsedRealtimeMs()
        val text =
            try {
                source.open(FinderConfig.DIR + "/" + FinderConfig.IDEAS_FILE).bufferedReader().use { it.readText() }
            } catch (e: IOException) {
                GhLog.evt("ideas_failed", "reason" to "missing", "errors" to 1)
                return emptyMap()
            }
        return when (val file = IdeasCodec.decode(text, guide)) {
            is IdeasFile.Invalid -> {
                GhLog.evt("ideas_failed", "reason" to file.errors.first(), "errors" to file.errors.size)
                emptyMap()
            }
            is IdeasFile.Ok -> {
                val all = file.ideas.values.flatten()
                GhLog.evt(
                    "ideas_loaded",
                    "places" to file.ideas.size,
                    "sights" to all.count { it.meal == null },
                    "meals" to all.count { it.meal != null },
                    "ms" to clock.elapsedRealtimeMs() - start,
                )
                file.ideas
            }
        }
    }
}
