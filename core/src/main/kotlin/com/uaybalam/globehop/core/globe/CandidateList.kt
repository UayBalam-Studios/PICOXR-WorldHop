package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.math.LatLon

/**
 * The "Which airport?" list (UI-08, D-12): the first LIST_MAX airports nearest the pinch at [hit], in distance
 * order. [total] counts every candidate the pinch found. [zoomable] shows "Zoom in here", which zooms one level in
 * centered on [hit]; it's false at L3.
 */
data class CandidateList(val hit: LatLon, val airports: List<Airport>, val total: Int, val zoomable: Boolean)
