package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.log.Evt
import com.uaybalam.globehop.core.log.LatLonValue
import com.uaybalam.globehop.core.log.evt
import com.uaybalam.globehop.core.math.LatLon

/** The globe's EVT lines (§5.7), shared by the reducer and the app's debug path. */
object GlobeEvents {
    /** `result` is one of select, list, zoom, none, busy, invisible (FR-10). */
    fun pick(hit: LatLon, level: Int, candidates: Int, result: String): Evt =
        evt(
            "globe_pick",
            "lat" to LatLonValue(hit.lat),
            "lon" to LatLonValue(hit.lon),
            "level" to level,
            "candidates" to candidates,
            "result" to result,
        )

    fun focus(focus: LatLon, reason: FocusReason): Evt =
        evt("globe_focus", "lat" to LatLonValue(focus.lat), "lon" to LatLonValue(focus.lon), "reason" to reason.code)

    /** `globe_level from to lat lon reason` (FR-12): the level change starts. */
    fun level(from: Int, to: Int, focus: LatLon, reason: LevelReason): Evt =
        evt(
            "globe_level",
            "from" to from,
            "to" to to,
            "lat" to LatLonValue(focus.lat),
            "lon" to LatLonValue(focus.lon),
            "reason" to reason.code,
        )

    /** `route_shown from to km` (FR-17), the distance with 2 decimals. */
    fun routeShown(route: Route): Evt = evt("route_shown", "from" to route.from.iata, "to" to route.to.iata, "km" to route.km)

    /** `route_hidden reason=cleared` (FR-17); the route no longer hides by level (zoom-3d). */
    fun routeHidden(reason: String): Evt = evt("route_hidden", "reason" to reason)

    /** `spin state=on|off reason` (FR-16). */
    fun spin(on: Boolean, reason: SpinReason): Evt = evt("spin", "state" to if (on) "on" else "off", "reason" to reason.code)

    /** `globe_coast state=on deg_s ms`: a flick let go into a coast of [Coast.durationMs] (2026-11-26). */
    fun coastOn(coast: Coast): Evt = evt("globe_coast", "state" to "on", "deg_s" to coast.degPerS, "ms" to coast.durationMs)

    /** `globe_coast state=off reason`: it came to rest (`done`), or something stopped it where it was drawn. */
    fun coastOff(reason: String): Evt = evt("globe_coast", "state" to "off", "reason" to reason)
}
