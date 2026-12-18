package com.uaybalam.worldhop.core.airports

import com.uaybalam.worldhop.core.config.GlobeConfig
import com.uaybalam.worldhop.core.math.GlobeMath
import com.uaybalam.worldhop.core.math.LatLon
import com.uaybalam.worldhop.core.math.Vec3
import java.util.Locale

/**
 * The globe's starting focus (FR-21, D-19): the normalized mean of the unit vectors of the locale country's T1
 * airports, or of its T2 airports when it has no T1; (20°, 0°) when it has neither. No location permission.
 */
object DefaultFocus {
    val FALLBACK = LatLon(GlobeConfig.INITIAL_FOCUS_LAT, GlobeConfig.INITIAL_FOCUS_LON)

    fun forCountry(index: AirportIndex, countryCode: String?): LatLon {
        val code = countryCode.orEmpty().uppercase(Locale.ROOT)
        val airports =
            index.tier(Tier.T1).filter { it.countryCode == code }
                .ifEmpty { index.tier(Tier.T2).filter { it.countryCode == code } }
        if (airports.isEmpty()) return FALLBACK
        var sum = Vec3.ZERO
        for (airport in airports) sum += GlobeMath.unit(airport.lat, airport.lon)
        // Airports spread evenly around the globe would cancel out; there's no meaningful mean then.
        return if (sum.length() < MIN_MEAN_LENGTH) FALLBACK else GlobeMath.latLonOf(sum)
    }

    private const val MIN_MEAN_LENGTH = 1e-9
}
