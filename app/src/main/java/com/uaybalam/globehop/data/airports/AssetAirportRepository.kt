package com.uaybalam.globehop.data.airports

import com.uaybalam.globehop.core.airports.AirportCodec
import com.uaybalam.globehop.core.airports.AirportNamesCodec
import com.uaybalam.globehop.core.airports.LocalName
import com.uaybalam.globehop.core.airports.AirportSearch
import com.uaybalam.globehop.core.airports.AirportsFailure
import com.uaybalam.globehop.core.airports.AirportsState
import com.uaybalam.globehop.core.airports.Tier
import com.uaybalam.globehop.core.config.AirportConfig
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream

/** Opens one bundled data file by its asset path (TECH-05). */
fun interface AirportSource {
    fun open(path: String): InputStream
}

/**
 * The bundled airports (FR-01), loaded once at app start on Dispatchers.IO: airports.tsv through `:core`'s
 * AirportCodec, and airports_meta.json through Android's built-in org.json. The search's normalized strings are
 * built in the same pass, so [search] is set before [state] turns Ready. Emits `airports_loaded`, or
 * `airports_failed reason` (an addition to §5.7) for F6.
 */
class AssetAirportRepository(private val source: AirportSource, scope: CoroutineScope, private val clock: Clock) {
    private val _state = MutableStateFlow<AirportsState>(AirportsState.Loading)
    val state: StateFlow<AirportsState> = _state.asStateFlow()

    /** FR-02's search over the loaded index; null until Ready. */
    @Volatile var search: AirportSearch? = null
        private set

    /** The OurAirports snapshot date from airports_meta.json, for About (Phase 3). */
    @Volatile var snapshotDate: String? = null
        private set

    init {
        scope.launch { _state.value = withContext(Dispatchers.IO) { load() } }
    }

    private fun load(): AirportsState {
        val start = clock.elapsedRealtimeMs()
        val result =
            try {
                snapshotDate = JSONObject(read(AirportConfig.META_ASSET)).optString("date").ifEmpty { null }
                AirportCodec.load(read(AirportConfig.TSV_ASSET))
            } catch (e: FileNotFoundException) {
                AirportsState.Failed(AirportsFailure.MISSING_FILE)
            } catch (e: IOException) {
                AirportsState.Failed(AirportsFailure.READ_ERROR)
            } catch (e: JSONException) {
                AirportsState.Failed(AirportsFailure.READ_ERROR)
            }
        val named = if (result is AirportsState.Ready) AirportsState.Ready(AirportNamesCodec.apply(result.index, zhNames()), result.skipped) else result
        if (named is AirportsState.Ready) search = AirportSearch(named.index)
        val ms = clock.elapsedRealtimeMs() - start
        when (named) {
            is AirportsState.Ready ->
                GhLog.evt(
                    "airports_loaded",
                    "count" to named.index.size,
                    "t1" to named.index.tier(Tier.T1).size,
                    "t2" to named.index.tier(Tier.T2).size,
                    "t3" to named.index.tier(Tier.T3).size,
                    "skipped" to named.skipped,
                    "zh" to named.index.airports.count { it.local != null },
                    "ms" to ms,
                )
            is AirportsState.Failed -> GhLog.evt("airports_failed", "reason" to named.reason, "ms" to ms)
            AirportsState.Loading -> Unit
        }
        return named
    }

    /**
     * The airports' Chinese names (D59), searched in either language and shown in Chinese; none when the file is missing
     * or broken (`airport_names_failed`), and the airports load without them.
     */
    private fun zhNames(): Map<String, LocalName> =
        try {
            val decoded = AirportNamesCodec.decode(read(AirportConfig.ZH_NAMES_ASSET))
            if (decoded == null) GhLog.evt("airport_names_failed", "reason" to "header")
            decoded?.names.orEmpty().also { if (decoded != null && decoded.skipped > 0) GhLog.evt("airport_names_skipped", "count" to decoded.skipped) }
        } catch (e: IOException) {
            GhLog.evt("airport_names_failed", "reason" to e.javaClass.simpleName)
            emptyMap()
        }

    private fun read(path: String): String = source.open(path).use { it.readBytes().toString(Charsets.UTF_8) }
}
