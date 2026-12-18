package com.uaybalam.worldhop.core.globe

import com.uaybalam.worldhop.core.airports.Airport
import com.uaybalam.worldhop.core.config.RouteConfig
import com.uaybalam.worldhop.core.math.Geo
import com.uaybalam.worldhop.core.math.GlobeMath
import com.uaybalam.worldhop.core.math.GreatCircle
import com.uaybalam.worldhop.core.math.LatLon

/** The From/To pair the globe shows as a route (FR-17): [km] apart (haversine, FR-22), its great circle's [midpoint]. */
data class Route(val from: Airport, val to: Airport, val km: Double, val midpoint: LatLon) {
    /** Where the view turns: the midpoint, its latitude clamped to ±MID_LAT_LIMIT_DEG. */
    val flyTarget: LatLon get() = GlobeMath.clampFocus(midpoint, RouteConfig.MID_LAT_LIMIT_DEG)

    /** True for the same From and To, in the same order. */
    fun sameAirports(other: Route?): Boolean = other != null && from.iata == other.from.iata && to.iata == other.to.iata

    companion object {
        /** The route from [from] to [to], or null unless both are set and they differ. */
        fun between(from: Airport?, to: Airport?): Route? {
            if (from == null || to == null || from.iata == to.iata) return null
            return Route(from, to, Geo.distanceKm(from.latLon, to.latLon), GreatCircle.midpoint(from.latLon, to.latLon))
        }
    }
}
