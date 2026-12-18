package com.uaybalam.worldhop.core.settings

import com.uaybalam.worldhop.core.config.LinkConfig
import com.uaybalam.worldhop.core.links.FlightProvider
import com.uaybalam.worldhop.core.math.DistanceUnit
import kotlin.math.abs
import kotlin.math.roundToInt

/** Globe label sizes (UI-13): Settings' 100% / 125% / 150%. [code] is how DBG commands and EVT lines write it. */
enum class LabelScale(val factor: Double, val code: String) {
    NORMAL(1.0, "1.0"),
    LARGE(1.25, "1.25"),
    LARGEST(1.5, "1.5"),
    ;

    val percent: Int get() = (factor * PERCENT).roundToInt()

    companion object {
        val DEFAULT = NORMAL

        /** The scale whose factor is [value] ("1.5", "1.50", "1.25"…), or null. */
        fun parse(value: String?): LabelScale? = value?.trim()?.toDoubleOrNull()?.let(::matching)

        /** A stored factor; anything that isn't one of the three becomes [DEFAULT]. */
        fun of(factor: Double): LabelScale = matching(factor) ?: DEFAULT

        private fun matching(factor: Double): LabelScale? = entries.firstOrNull { abs(it.factor - factor) < EPSILON }

        private const val PERCENT = 100
        private const val EPSILON = 1e-6
    }
}

/**
 * The Settings choices (FR-20, DATA-05) with their defaults. [units] stays null until the user picks one, so the
 * locale decides (D-22). Auto-rotate is used from Phase 4 and the units from Phase 5.
 */
data class AppSettings(
    val provider: FlightProvider = LinkConfig.DEFAULT_PROVIDER,
    val autoRotate: Boolean = true,
    val reduceMotion: Boolean = false,
    val labelScale: LabelScale = LabelScale.DEFAULT,
    val units: DistanceUnit? = null,
    /** Trip landmarks in the room (D37): on until the user turns them off. */
    val landmarks: Boolean = true,
    /** Chupi, the hummingbird companion, in the room (D50): on until the user turns it off. */
    val chupi: Boolean = true,
    /** Chupi's chirps and wing sounds (D50). */
    val chupiSounds: Boolean = true,
    /**
     * Live services (D57): live fares, travel guides, places and Plan my trip with AI, over the internet. Off until the
     * user turns it on: offline, the app makes no network request at all.
     */
    val liveServices: Boolean = false,
) {
    /** The provider Search uses: the stored one, unless LinkConfig turned it off (FR-06). */
    fun effectiveProvider(flags: Map<FlightProvider, Boolean> = LinkConfig.ENABLED): FlightProvider =
        if (flags[provider] == true) provider else LinkConfig.DEFAULT_PROVIDER

    /** The stored unit, or the locale country's (D-22). */
    fun effectiveUnits(countryCode: String?): DistanceUnit = units ?: DistanceUnit.forCountry(countryCode)
}
