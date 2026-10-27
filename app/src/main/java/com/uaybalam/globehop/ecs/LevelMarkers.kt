package com.uaybalam.globehop.ecs

import android.content.Context
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.settings.LabelScale
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * The route's label at L0 (FR-17): [text] ("TIJ → CUN · 3,235 km") over the arc's [midpoint], [apexM] high, and the
 * trip's fare across the arc ([price], "from $142", D27) once it's in.
 */
data class RouteMarker(val text: String, val midpoint: LatLon, val apexM: Double, val price: String? = null)

/**
 * One level's markers in [frame] (FR-13 to FR-15): the dots, the From/To pins and the labels, kept in step with
 * From, To and the Settings label size. L0Group has one for the volume's life; each CapGroup has its own. Updates
 * run one at a time, so the last one asked for is the one shown. Main thread.
 */
class LevelMarkers(context: Context, geometry: GlobeGeometry, private val frame: MarkerFrame, private val index: AirportIndex) {
    private val dots = DotsAssembler(geometry)
    private val pins = PinAssembler(geometry)
    private val labels = LabelAssembler(context, geometry)
    private var shownAirports: Pair<String?, String?>? = null
    private var shownScale: LabelScale? = null
    private var shownRoute: RouteMarker? = null
    private val updates = Mutex()

    val dotCount: Int get() = dots.dots
    val labelCount: Int get() = labels.count
    val triangles: Int get() = dots.triangles + labels.triangles

    /**
     * Rebuilds the dots without [from] and [to] and moves the pins when the airports change, and redraws the labels
     * when the airports, [labelScale] (UI-13) or the L0 [route] label change; returns the dots' and labels' triangles.
     */
    suspend fun show(from: String?, to: String?, labelScale: LabelScale, route: RouteMarker? = null): Int =
        updates.withLock {
            val airports = from to to
            if (airports == shownAirports && labelScale == shownScale && route == shownRoute) return@withLock triangles
            val fromAirport = from?.let(index::get)
            val toAirport = to?.let(index::get)
            if (airports != shownAirports) {
                dots.show(frame, index, setOfNotNull(from, to))
                pins.show(frame, fromAirport, toAirport)
                shownAirports = airports
            }
            labels.show(frame, index, fromAirport, toAirport, labelScale.factor, route)
            shownScale = labelScale
            shownRoute = route
            triangles
        }

    fun dispose() {
        labels.dispose()
        pins.dispose()
        dots.dispose()
        shownAirports = null
        shownScale = null
        shownRoute = null
    }
}
