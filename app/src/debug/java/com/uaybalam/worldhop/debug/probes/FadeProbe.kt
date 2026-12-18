package com.uaybalam.worldhop.debug.probes

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.SystemClock
import androidx.core.graphics.createBitmap
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.OpacityControllerComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.Material
import com.pico.spatial.core.ecs.resource.Resource
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.uaybalam.worldhop.R
import com.uaybalam.worldhop.config.GlobeVisualConfig
import com.uaybalam.worldhop.core.airports.Airport
import com.uaybalam.worldhop.core.airports.AirportIndex
import com.uaybalam.worldhop.core.airports.Tier
import com.uaybalam.worldhop.core.config.GlobeConfig
import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.config.LabelConfig
import com.uaybalam.worldhop.core.config.LevelSpecs
import com.uaybalam.worldhop.core.math.GlobeMath
import com.uaybalam.worldhop.core.math.Vec3
import com.uaybalam.worldhop.core.mesh.LabelPlanner
import com.uaybalam.worldhop.core.mesh.MeshData
import com.uaybalam.worldhop.ecs.FadeMaterial
import com.uaybalam.worldhop.ecs.GlobeAssembler
import com.uaybalam.worldhop.ecs.GlobeHandle
import com.uaybalam.worldhop.ecs.MeshFactory
import com.uaybalam.worldhop.log.GhLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * D42's gate, DBG `probe_fade on|off|band <inner> <outer>|opacity <0..1>|unlit|shader`: every Globe-level airport as a
 * gold sprite quad where its dot is (today's dots and labels are hidden while it's on), plus the PROBE_LABELS
 * airports nearest the focus as IATA labels, in one mesh under L0Group with the bundle's MarkerFade material. The
 * shader's focus follows where the globe is drawn about 60 times a second. What it shows: the bundle loads and draws
 * on a code-built mesh, labels read upright, the band follows DBG `frame_probe`, opacity multiplies, the opaque globe
 * hides the back side, and labels draw over dots (index order). Main thread.
 */
class FadeProbe(private val context: Context, private val scope: CoroutineScope) {
    private var entity: Entity? = null
    private var follow: Job? = null
    private val resources = mutableListOf<Resource>()
    private var bitmap: Bitmap? = null
    private var texture: TextureResource? = null
    private var unlit: UnlitMaterial? = null
    private var hiddenMarkers: GlobeAssembler? = null

    val isOn: Boolean get() = entity != null

    fun command(arg: String?, globe: GlobeHandle?, fade: FadeMaterial, index: AirportIndex?) {
        val parts = arg?.trim()?.split(Regex("\\s+")).orEmpty()
        when (parts.firstOrNull()) {
            "on" -> if (entity == null && globe != null && index != null) scope.launch { add(globe, fade, index) }
            "off" -> remove()
            "band" -> {
                val inner = parts.getOrNull(1)?.toDoubleOrNull() ?: return
                val outer = parts.getOrNull(2)?.toDoubleOrNull() ?: return
                fade.setBand(cos(Math.toRadians(inner)).toFloat(), cos(Math.toRadians(outer)).toFloat())
                GhLog.evt("probe_fade", "band_inner" to inner, "band_outer" to outer)
            }
            "opacity" -> parts.getOrNull(1)?.toFloatOrNull()?.let(::opacity)
            "unlit" -> swap(fade, useUnlit = true)
            "shader" -> swap(fade, useUnlit = false)
        }
    }

    fun remove() {
        follow?.cancel()
        follow = null
        hiddenMarkers?.let { if (it.isBuilt) it.l0Markers.enabled = true }
        hiddenMarkers = null
        entity?.destroy() ?: return
        entity = null
        resources.forEach { runCatching { it.close() } }
        resources.clear()
        bitmap?.recycle()
        bitmap = null
        texture = null
        unlit = null
        GhLog.evt("probe_fade", "state" to "off")
    }

    private suspend fun add(globe: GlobeHandle, fade: FadeMaterial, index: AirportIndex) {
        val start = SystemClock.elapsedRealtime()
        val material = fade.load()
        if (material == null) {
            GhLog.evt("probe_fade", "state" to "failed", "reason" to "no_material")
            return
        }
        val focus = GlobeMath.unit(globe.shownFocus)
        val dots = index.tier(Tier.T1)
        val labels = dots.sortedByDescending { GlobeMath.unit(it.latLon) dot focus }.take(PROBE_LABELS)
        val built = withContext(Dispatchers.Default) { build(globe.geometry, dots, labels) }
        val (mesh, atlasTexture) = MeshFactory.offMain { MeshFactory.resource(MeshFactory.model(built.mesh), MESH_NAME) to TextureResource.create(built.atlas) }
        resources += mesh
        resources += atlasTexture
        bitmap = built.atlas
        texture = atlasTexture
        fade.setAtlas(atlasTexture)
        fade.setBand(cos(Math.toRadians(BAND_INNER_DEG)).toFloat(), cos(Math.toRadians(BAND_OUTER_DEG)).toFloat())
        val probe = Entity().apply { components.set(ModelComponent(mesh, material)) }
        globe.l0Group.addChild(probe)
        entity = probe
        (globe as? GlobeAssembler)?.let {
            it.l0Markers.enabled = false
            hiddenMarkers = it
        }
        follow =
            scope.launch {
                while (isActive) {
                    val f = GlobeMath.unit(globe.shownFocus)
                    fade.setFocus(f.x.toFloat(), f.y.toFloat(), f.z.toFloat())
                    delay(FOLLOW_MS)
                }
            }
        GhLog.evt(
            "probe_fade",
            "state" to "on",
            "dots" to dots.size,
            "labels" to built.labels,
            "ms" to SystemClock.elapsedRealtime() - start,
            "params" to fade.parameterNames.joinToString(","),
        )
    }

    private fun opacity(value: Float) {
        val shown = entity ?: return
        if (value >= 1f) {
            shown.components.remove(OpacityControllerComponent::class.java)
        } else {
            val current = shown.components[OpacityControllerComponent::class.java]
            if (current != null) current.opacity = value else shown.components.set(OpacityControllerComponent(value))
        }
        GhLog.evt("probe_fade", "opacity" to value)
    }

    private fun swap(fade: FadeMaterial, useUnlit: Boolean) {
        val shown = entity ?: return
        val atlas = texture ?: return
        val next: Material =
            if (useUnlit) {
                unlit ?: UnlitMaterial.create(BlendingMode.TRANSPARENT).apply { setBaseColorTexture(atlas) }.also { unlit = it }
            } else {
                fade.material ?: return
            }
        shown.components[ModelComponent::class.java]?.materials?.set(0, next)
        GhLog.evt("probe_fade", "material" to if (useUnlit) "unlit" else "shader")
    }

    private class Built(val mesh: MeshData, val atlas: Bitmap, val labels: Int)

    /** The atlas (the gold disc, then each label's cell) and the mesh: dots first, then labels, so labels draw on top. */
    private fun build(geometry: GlobeGeometry, dots: List<Airport>, labels: List<Airport>): Built {
        val atlas = createBitmap(ATLAS_W, ATLAS_H)
        val canvas = Canvas(atlas)
        val disc = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GlobeVisualConfig.DOT_T1 }
        val cell = LabelConfig.CELL_HEIGHT_PX
        canvas.drawCircle(cell / 2f, cell / 2f, cell / 2f - DISC_MARGIN_PX, disc)
        val text =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = context.resources.getFont(R.font.inter_bold)
                textSize = LabelConfig.TEXT_PX.toFloat()
                color = Color.WHITE
            }
        val plate = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; alpha = (LabelConfig.PLATE_ALPHA * OPAQUE).roundToInt() }
        val baseline = cell / 2f - (text.descent() + text.ascent()) / 2f

        val quads = ArrayList<Quad>(dots.size + labels.size)
        val discCell = uv(0, 0, cell, cell)
        val dotRadius = LevelSpecs.L0.dotRadiusM(geometry)
        val dotLift = geometry.r0M + GlobeConfig.DOT_LIFT_M * geometry.scale
        for (airport in dots) {
            val (n, east, north) = frame(airport)
            val center = n * dotLift
            quads += Quad(center, east * dotRadius, north * dotRadius, n, discCell)
        }
        var x = cell
        var y = 0
        val height = LabelPlanner.quadHeight(geometry, 1.0)
        val labelLift = geometry.r0M + LabelConfig.LABEL_LIFT_M * geometry.scale
        var placed = 0
        for (airport in labels) {
            val w = ceil(text.measureText(airport.iata)).toInt() + 2 * LabelConfig.CELL_PAD_PX
            if (x + w > ATLAS_W) {
                x = 0
                y += cell
            }
            if (y + cell > ATLAS_H) break
            canvas.drawRoundRect(RectF(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + cell).toFloat()), cell / 2f, cell / 2f, plate)
            canvas.drawText(airport.iata, (x + LabelConfig.CELL_PAD_PX).toFloat(), y + baseline, text)
            val width = LabelPlanner.quadWidth(text.measureText(airport.iata).toDouble() / LabelConfig.TEXT_PX, geometry, 1.0)
            val (n, east, north) = frame(airport)
            val center = n * labelLift + east * (LabelConfig.LABEL_OFFSET_M * geometry.scale + width / 2)
            quads += Quad(center, east * (width / 2), north * (height / 2), n, uv(x, y, x + w, y + cell))
            x += w
            placed++
        }
        return Built(mesh(quads), atlas, placed)
    }

    private class Quad(val center: Vec3, val halfRight: Vec3, val halfUp: Vec3, val normal: Vec3, val uv: FloatArray)

    /** u0, v0, u1, v1 of a pixel rectangle, v flipped per FLIP_V as every globe mesh is. */
    private fun uv(x0: Int, y0: Int, x1: Int, y1: Int): FloatArray {
        val v0 = y0 / ATLAS_H.toFloat()
        val v1 = y1 / ATLAS_H.toFloat()
        return floatArrayOf(
            x0 / ATLAS_W.toFloat(),
            if (GlobeConfig.FLIP_V) 1f - v0 else v0,
            x1 / ATLAS_W.toFloat(),
            if (GlobeConfig.FLIP_V) 1f - v1 else v1,
        )
    }

    /** Each quad's four corners (top-left, top-right, bottom-left, bottom-right) with the airport's direction as normal. */
    private fun mesh(quads: List<Quad>): MeshData {
        val positions = FloatArray(quads.size * CORNERS * AXES)
        val normals = FloatArray(positions.size)
        val uvs = FloatArray(quads.size * CORNERS * 2)
        val indices = IntArray(quads.size * TRIANGLES_PER_QUAD * AXES)
        for ((q, quad) in quads.withIndex()) {
            val corners =
                listOf(
                    quad.center - quad.halfRight + quad.halfUp,
                    quad.center + quad.halfRight + quad.halfUp,
                    quad.center - quad.halfRight - quad.halfUp,
                    quad.center + quad.halfRight - quad.halfUp,
                )
            val us = floatArrayOf(quad.uv[0], quad.uv[2], quad.uv[0], quad.uv[2])
            val vs = floatArrayOf(quad.uv[1], quad.uv[1], quad.uv[3], quad.uv[3])
            for ((c, corner) in corners.withIndex()) {
                val p = (q * CORNERS + c) * AXES
                positions[p] = corner.x.toFloat()
                positions[p + 1] = corner.y.toFloat()
                positions[p + 2] = corner.z.toFloat()
                normals[p] = quad.normal.x.toFloat()
                normals[p + 1] = quad.normal.y.toFloat()
                normals[p + 2] = quad.normal.z.toFloat()
                val t = (q * CORNERS + c) * 2
                uvs[t] = us[c]
                uvs[t + 1] = vs[c]
            }
            val base = q * CORNERS
            intArrayOf(base, base + 2, base + 3, base, base + 3, base + 1).copyInto(indices, q * TRIANGLES_PER_QUAD * AXES)
        }
        return MeshData(positions, normals, uvs, indices)
    }

    /** The airport's direction, local east and local north, in the globe frame. */
    private fun frame(airport: Airport): Triple<Vec3, Vec3, Vec3> {
        val phi = Math.toRadians(airport.lat)
        val lambda = Math.toRadians(airport.lon)
        val n = Vec3(cos(phi) * sin(lambda), sin(phi), cos(phi) * cos(lambda))
        val east = Vec3(cos(lambda), 0.0, -sin(lambda))
        val north = Vec3(-sin(phi) * sin(lambda), cos(phi), -sin(phi) * cos(lambda))
        return Triple(n, east, north)
    }

    private companion object {
        const val PROBE_LABELS = 50
        const val BAND_INNER_DEG = 55.0
        const val BAND_OUTER_DEG = 75.0
        const val FOLLOW_MS = 16L
        const val ATLAS_W = 1024
        const val ATLAS_H = 512
        const val DISC_MARGIN_PX = 4f
        const val OPAQUE = 255
        const val CORNERS = 4
        const val AXES = 3
        const val TRIANGLES_PER_QUAD = 2
        const val MESH_NAME = "probe_fade"
    }
}
