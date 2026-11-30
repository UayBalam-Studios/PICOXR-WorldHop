package com.uaybalam.globehop.ecs

import android.content.Context
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.l10n.UiLanguage
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.settings.LabelScale
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * The route's label at L0 (FR-17): [text] ("TIJ → CUN · 3,235 km") over the arc's [midpoint], [apexM] high, and the
 * trip's fare across the arc ([price], "from $142", D27) once it's in.
 */
data class RouteMarker(val text: String, val midpoint: LatLon, val apexM: Double, val price: String? = null)

/** The ring around the landmark preview's airport [iata] (D43) and its chip's [text] ("Seattle · SEA"). */
data class RingMarker(val iata: String, val text: String)

/**
 * One level's trip markers in [frame] (FR-14, FR-15): the From/To pins, the landmark preview's ring (D43) and their
 * labels, kept in step with From, To, the ring and the Settings label size. Since D42 each level's marker root under
 * L0Group has one for the volume's life, in the globe frame; the airport dots and IATA labels are the level's
 * MarkerLayer. Updates run one at a time, so the last one asked for is the one shown. Main thread.
 */
class LevelMarkers(
    context: Context,
    geometry: GlobeGeometry,
    private val frame: MarkerFrame,
    private val index: AirportIndex,
    language: UiLanguage = UiLanguage.EN,
) {
    private val pins = PinAssembler(geometry)
    private val rings = RingAssembler(geometry)
    private val labels = LabelAssembler(context, geometry, language)
    private var shownAirports: Pair<String?, String?>? = null
    private var shownScale: LabelScale? = null
    private var shownRoute: RouteMarker? = null
    private var shownRing: RingMarker? = null
    private var shownLift: MarkerLift? = null
    private val updates = Mutex()

    val labelCount: Int get() = labels.count
    val triangles: Int get() = labels.triangles + rings.triangles

    /**
     * Moves the pins when the airports or the [lift] change, moves the [ring] when it or the lift changes, and redraws
     * the labels when the airports, [labelScale] (UI-13), the L0 [route] label, the ring or the lift change (D45: the
     * risen terrain under the patch); returns the ring's and labels' triangles.
     */
    suspend fun show(
        from: String?,
        to: String?,
        labelScale: LabelScale,
        route: RouteMarker? = null,
        ring: RingMarker? = null,
        lift: MarkerLift = MarkerLift.NONE,
    ): Int =
        updates.withLock {
            val airports = from to to
            if (airports == shownAirports && labelScale == shownScale && route == shownRoute && ring == shownRing && lift == shownLift) return@withLock triangles
            val fromAirport = from?.let(index::get)
            val toAirport = to?.let(index::get)
            if (airports != shownAirports || lift != shownLift) {
                pins.show(frame, fromAirport, toAirport, lift)
                shownAirports = airports
            }
            if (ring?.iata != shownRing?.iata || lift != shownLift) rings.show(frame, ring?.iata?.let(index::get), lift)
            labels.show(frame, index, fromAirport, toAirport, labelScale.factor, route, ring, lift)
            shownScale = labelScale
            shownRoute = route
            shownRing = ring
            shownLift = lift
            triangles
        }

    fun dispose() {
        labels.dispose()
        rings.dispose()
        pins.dispose()
        shownAirports = null
        shownScale = null
        shownRoute = null
        shownRing = null
        shownLift = null
    }
}
