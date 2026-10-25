package com.uaybalam.globehop.debug.probes

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.Vector3
import com.uaybalam.globehop.config.GlobeVisualConfig
import com.uaybalam.globehop.core.log.LatLonValue
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.ecs.GestureSink
import com.uaybalam.globehop.ecs.GlobeHandle
import com.uaybalam.globehop.ecs.TapSample
import com.uaybalam.globehop.ecs.transform
import com.uaybalam.globehop.log.GhLog
import java.util.Locale
import kotlin.math.acos

/**
 * Phase 1 tap, drag and scale probe (task 8). It puts six white markers on the globe and logs every gesture with
 * its raw SDK values, so the human can check where taps land (R-01: within 3° of the marker) and whether drags
 * and scales are cumulative and in which units.
 */
class TapProbe : GestureSink {
    private var globe: GlobeHandle? = null
    private val markers = mutableListOf<Entity>()
    private var mesh: MeshResource? = null

    private val dragPx = FloatArray(AXES)
    private val dragM = DoubleArray(AXES)
    private var dragEvents = 0
    private var scaleTotal = 1.0
    private var scaleEvents = 0

    /** Adds the six markers to L0Group, in the globe frame. Main thread. */
    fun attach(globe: GlobeHandle) {
        detach()
        this.globe = globe
        val radius = (GlobeVisualConfig.MARKER_RADIUS_M * globe.geometry.scale).toFloat()
        val sphere = MeshResource.createSphere(radius).also { mesh = it }
        val material =
            UnlitMaterial.create(BlendingMode.OPAQUE).apply {
                setBaseColor(Color4(1f, 1f, 1f, 1f))
            }
        for (marker in MARKERS) {
            val p = GlobeMath.unit(marker) * globe.geometry.r0M
            val entity =
                Entity().apply {
                    transform.setPosition(Vector3(p.x.toFloat(), p.y.toFloat(), p.z.toFloat()))
                    components.set(ModelComponent(sphere, material))
                }
            globe.l0Group.addChild(entity)
            markers += entity
        }
        GhLog.evt("probe_markers", "count" to markers.size)
    }

    /** Removes the markers. Main thread. */
    fun detach() {
        markers.forEach { it.destroy() }
        markers.clear()
        mesh?.close()
        mesh = null
        globe = null
    }

    override fun onTap(sample: TapSample) {
        val globe = globe
        val volume = sample.volume
        if (globe == null || volume == null) {
            GhLog.evt("probe_tap", "raw_x" to sample.pxX, "raw_y" to sample.pxY, "raw_z" to sample.pxZ, "lat" to null, "lon" to null)
            return
        }
        // Direction from the L0 sphere's center (the content center) to the converted tap point.
        val direction = Vec3(volume.x, volume.y - globe.geometry.contentCenterYM, volume.z)
        val hit = GlobeMath.latLonAtView(globe.shownFocus, direction)
        val nearest = MARKERS.minBy { angleDeg(it, hit) }
        GhLog.evt(
            "probe_tap",
            "raw_x" to sample.pxX,
            "raw_y" to sample.pxY,
            "raw_z" to sample.pxZ,
            "vx" to meters(volume.x),
            "vy" to meters(volume.y),
            "vz" to meters(volume.z),
            "r" to meters(direction.length()),
            "lat" to LatLonValue(hit.lat),
            "lon" to LatLonValue(hit.lon),
            "marker" to "${nearest.lat.toInt()},${nearest.lon.toInt()}",
            "err_deg" to angleDeg(nearest, hit),
        )
    }

    override fun onDragStart() {
        dragPx.fill(0f)
        dragM.fill(0.0)
        dragEvents = 0
        GhLog.evt("probe_drag", "phase" to "start")
    }

    override fun onDrag(dxPx: Float, dyPx: Float, dzPx: Float, dxM: Double, dyM: Double, dzM: Double) {
        dragPx[0] += dxPx
        dragPx[1] += dyPx
        dragPx[2] += dzPx
        dragM[0] += dxM
        dragM[1] += dyM
        dragM[2] += dzM
        dragEvents++
        GhLog.evt("probe_drag", "phase" to "update", "dx" to dxPx, "dy" to dyPx, "dz" to dzPx)
    }

    override fun onDragEnd(cancelled: Boolean) {
        GhLog.evt(
            "probe_drag",
            "phase" to if (cancelled) "cancel" else "end",
            "events" to dragEvents,
            "dx_px" to dragPx[0],
            "dy_px" to dragPx[1],
            "dz_px" to dragPx[2],
            "dx_m" to meters(dragM[0]),
            "dy_m" to meters(dragM[1]),
            "dz_m" to meters(dragM[2]),
        )
    }

    override fun onScaleStart() {
        scaleTotal = 1.0
        scaleEvents = 0
        GhLog.evt("probe_scale", "phase" to "start")
    }

    override fun onScale(ratio: Float) {
        scaleTotal *= ratio
        scaleEvents++
        GhLog.evt("probe_scale", "phase" to "update", "value" to ratio, "total" to scaleTotal)
    }

    override fun onScaleEnd(cancelled: Boolean) {
        GhLog.evt("probe_scale", "phase" to if (cancelled) "cancel" else "end", "events" to scaleEvents, "total" to scaleTotal)
    }

    private fun angleDeg(a: LatLon, b: LatLon): Double {
        val dot = (GlobeMath.unit(a) dot GlobeMath.unit(b)).coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(dot))
    }

    /** Meters with 4 decimals; EvtFormat's default 2 would round to centimeters. */
    private fun meters(value: Double) = String.format(Locale.US, "%.4f", value)

    private companion object {
        const val AXES = 3

        /** Phase 1 task 8: (0°, 0°), (0°, 90°), (0°, −90°), (45°, 0°), (−45°, 0°), (60°, 135°). */
        val MARKERS =
            listOf(
                LatLon(0.0, 0.0),
                LatLon(0.0, 90.0),
                LatLon(0.0, -90.0),
                LatLon(45.0, 0.0),
                LatLon(-45.0, 0.0),
                LatLon(60.0, 135.0),
            )
    }
}
