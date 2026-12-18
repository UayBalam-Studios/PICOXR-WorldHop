package com.uaybalam.worldhop.data.finder

import com.uaybalam.worldhop.core.airports.AirportsState
import com.uaybalam.worldhop.core.config.FinderConfig
import com.uaybalam.worldhop.core.finder.Guide
import com.uaybalam.worldhop.core.finder.GuideCodec
import com.uaybalam.worldhop.core.finder.GuideFile
import com.uaybalam.worldhop.core.finder.Idea
import com.uaybalam.worldhop.core.finder.IdeasCodec
import com.uaybalam.worldhop.core.finder.IdeasFile
import com.uaybalam.worldhop.core.l10n.OverlayFile
import com.uaybalam.worldhop.core.l10n.OverlayReport
import com.uaybalam.worldhop.core.l10n.Overlays
import com.uaybalam.worldhop.core.l10n.UiLanguage
import com.uaybalam.worldhop.core.landmarks.ShelfCatalog
import com.uaybalam.worldhop.data.landmarks.LandmarkSource
import com.uaybalam.worldhop.log.GhLog
import com.uaybalam.worldhop.platform.Clock
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    /** In Chinese (D59) the guide's and the ideas' Chinese are laid over them. */
    private val language: UiLanguage = UiLanguage.EN,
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
                val withIdeas = file.guide.withIdeas(ideas(file.guide))
                if (language.cjk) inChinese(withIdeas) else withIdeas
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

    /**
     * [guide] with its Simplified Chinese (D59): `places.zh-Hans.json` over the places and `ideas.zh-Hans.json` over the
     * ideas. A missing or broken file leaves its part English (`l10n_failed file reason`); `l10n_loaded file entries
     * missing stale ms` says what each covered.
     */
    private fun inChinese(guide: Guide): Guide {
        var out = guide
        overlay(FinderConfig.ZH_FILE, Overlays::decodeGuide)?.let { places ->
            val start = clock.elapsedRealtimeMs()
            val (applied, report) = Overlays.applyGuide(out, places)
            logOverlay(FinderConfig.ZH_FILE, report, start)
            out = applied
        }
        if (out.ideas.isNotEmpty()) {
            overlay(FinderConfig.IDEAS_ZH_FILE, Overlays::decodeIdeas)?.let { ideas ->
                val start = clock.elapsedRealtimeMs()
                val (applied, report) = Overlays.applyIdeas(out.ideas, ideas)
                logOverlay(FinderConfig.IDEAS_ZH_FILE, report, start)
                out = out.withIdeas(applied)
            }
        }
        return out
    }

    private fun <T> overlay(file: String, decode: (String) -> OverlayFile<T>): T? {
        val text =
            try {
                source.open(FinderConfig.DIR + "/" + file).bufferedReader().use { it.readText() }
            } catch (e: IOException) {
                GhLog.evt("l10n_failed", "file" to file, "reason" to "missing")
                return null
            }
        return when (val decoded = decode(text)) {
            is OverlayFile.Invalid -> {
                GhLog.evt("l10n_failed", "file" to file, "reason" to decoded.errors.first(), "errors" to decoded.errors.size)
                null
            }
            is OverlayFile.Ok -> decoded.value
        }
    }

    private fun logOverlay(file: String, report: OverlayReport, start: Long) {
        GhLog.evt(
            "l10n_loaded",
            "file" to file,
            "entries" to report.applied,
            "missing" to report.missing.size,
            "stale" to report.stale.size,
            "ms" to clock.elapsedRealtimeMs() - start,
        )
    }
}
