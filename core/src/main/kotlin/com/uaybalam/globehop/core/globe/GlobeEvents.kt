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
}
