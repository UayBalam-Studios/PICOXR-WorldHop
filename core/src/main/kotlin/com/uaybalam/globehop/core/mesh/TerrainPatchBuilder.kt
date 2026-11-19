package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.basemap.RegionBox
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.config.ReliefConfig
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.terrain.HeightField
import com.uaybalam.globehop.core.terrain.TerrainLift
import kotlin.math.acos
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

/** A built detail patch: its [mesh] and its highest point above R_k, in meters (`cap_build … rise_max_mm`). */
class TerrainPatch(val mesh: MeshData, val riseMaxM: Double)

/**
 * A cap level's detail patch on its terrain (D45, pure; it replaced the polar grid of zoom-3d's CapMeshBuilder). The vertices sit on a
 * grid anchored to the globe: rows of constant latitude at multiples of the level's spacing s, each row's
 * round(360 cos φ / s) vertices from −180°, so a mountain keeps its exact vertices when the patch is rebuilt round a new
 * focus after a drag (RefreshDetail), and doesn't pop (the region grid under it is resampled per focus, which moves a
 * vertex by well under 0.1 mm). The rows within θ_k of the focus, plus one more each way, are zipped together; vertices
 * past θ_k are pulled onto the rim along their great circle from the focus, so the rim is a circle (they're in the
 * feather, where nothing rises). Triangles with all three corners pulled are dropped (slivers on the rim), and so is
 * any triangle the pull turned inside out. Each vertex is n · (R_k + h · RISE · R_k / R_E · feather) in the
 * globe frame (LevelDirector hangs the patch unrotated under L0Group), h being [field]'s land smoothed over the spacing
 * and sampled at the vertex, so water stays at R_k. Normals stay n: the GlobeSurface material shades from the terrain
 * texture's slopes, so shading doesn't change with the rise. UVs are the vertex's lat/lon in [box], the region texture.
 * Triangles wind counter-clockwise seen from outside when [windingCcw].
 */
object TerrainPatchBuilder {
    fun build(
        level: Int,
        focus: LatLon,
        field: HeightField?,
        box: RegionBox = RegionBox.of(focus, level),
        geometry: GlobeGeometry = GlobeGeometry(),
        rise: Double = ReliefConfig.RISE[level],
        spacingDeg: Double = ReliefConfig.CAP_SPACING_DEG[level],
        flipV: Boolean = GlobeConfig.FLIP_V,
        windingCcw: Boolean = GlobeConfig.WINDING_CCW,
    ): TerrainPatch {
        val spec = LevelSpecs[level]
        val theta = checkNotNull(spec.thetaDeg) { "level $level is the sphere, not a cap" }
        require(spacingDeg > 0) { "level $level has no spacing" }
        val radius = spec.surfaceRadiusM(geometry)
        val rows = rowsOf(focus, theta, spacingDeg)

        val count = rows.sumOf { it.lons.size }
        val positions = FloatArray(count * AXES)
        val normals = FloatArray(count * AXES)
        val uvs = FloatArray(count * 2)
        val pulled = BooleanArray(count)
        val focusN = GlobeMath.unit(focus)
        val riseScale = rise * radius / ReliefConfig.EARTH_RADIUS_M
        val smoothed = if (field != null && riseScale > 0) field.smoothed(boxSize(field, spacingDeg)) else null
        var riseMax = 0.0
        var v = 0
        for (row in rows) {
            for (lon in row.lons) {
                var n = GlobeMath.unit(row.lat, lon)
                val angle = Math.toDegrees(acos((n dot focusN).coerceIn(-1.0, 1.0)))
                if (angle > theta) {
                    n = onRim(focusN, n, theta)
                    pulled[v] = true
                }
                val at = if (angle > theta) GlobeMath.latLonOf(n) else LatLon(row.lat, lon)
                val h = if (smoothed != null && field != null) field.sample(smoothed, at.lat, at.lon) else 0.0
                val up = h * riseScale * TerrainLift.feather(minOf(angle, theta), theta)
                if (up > riseMax) riseMax = up
                val p = n * (radius + up)
                positions[v * AXES] = p.x.toFloat()
                positions[v * AXES + 1] = p.y.toFloat()
                positions[v * AXES + 2] = p.z.toFloat()
                normals[v * AXES] = n.x.toFloat()
                normals[v * AXES + 1] = n.y.toFloat()
                normals[v * AXES + 2] = n.z.toFloat()
                val tv = box.v(at.lat)
                uvs[v * 2] = box.u(at.lon).toFloat()
                uvs[v * 2 + 1] = (if (flipV) 1.0 - tv else tv).toFloat()
                v++
            }
        }

        val indices = ArrayList<Int>(count * 6)
        fun triangle(a: Int, b: Int, c: Int) {
            if (pulled[a] && pulled[b] && pulled[c]) return
            // A long fan triangle whose far corner was pulled onto the rim can turn inside out: drop it (the rim's
            // neighbors still cover the cap, TerrainPatchBuilderTest).
            if ((pulled[a] || pulled[b] || pulled[c]) && !facesOut(positions, a, b, c)) return
            indices += a
            indices += if (windingCcw) b else c
            indices += if (windingCcw) c else b
        }
        var start = 0
        for (r in 0 until rows.size - 1) {
            val south = rows[r]
            val north = rows[r + 1]
            val sa = start
            val sb = start + south.lons.size
            var i = 0
            var j = 0
            // Zip the two rows west to east; counter-clockwise seen from outside, east to the right and north up.
            while (i < south.lons.size - 1 || j < north.lons.size - 1) {
                if (j >= north.lons.size - 1 || (i < south.lons.size - 1 && south.lons[i + 1] <= north.lons[j + 1])) {
                    triangle(sa + i, sa + i + 1, sb + j)
                    i++
                } else {
                    triangle(sa + i, sb + j + 1, sb + j)
                    j++
                }
            }
            start = sb
        }
        return TerrainPatch(MeshData(positions, normals, uvs, indices.toIntArray()), riseMax)
    }

    /** A row of the grid: its latitude and its vertices' longitudes, west to east (unwrapped, so they may pass ±180°). */
    class Row(val lat: Double, val lons: DoubleArray)

    /**
     * The rows within θ + s of [focus], south to north: row k at latitude k·s with round(360 cos φ / s) vertices a turn,
     * those within θ + s of the focus.
     */
    fun rowsOf(
        focus: LatLon,
        thetaDeg: Double,
        spacingDeg: Double,
    ): List<Row> {
        val reach = thetaDeg + spacingDeg
        val sinF = sin(Math.toRadians(focus.lat))
        val cosF = cos(Math.toRadians(focus.lat))
        val cosReach = cos(Math.toRadians(reach))
        val rows = ArrayList<Row>()
        for (k in ceil((focus.lat - reach) / spacingDeg).toInt()..floor((focus.lat + reach) / spacingDeg).toInt()) {
            val lat = k * spacingDeg
            if (lat <= -POLE_DEG || lat >= POLE_DEG) continue
            val cosLat = cos(Math.toRadians(lat))
            // The row's half width round the focus: cos(reach) = sin φ sin φ0 + cos φ cos φ0 cos Δλ.
            val x = (cosReach - sin(Math.toRadians(lat)) * sinF) / (cosLat * cosF)
            if (x > 1.0) continue
            val half = Math.toDegrees(acos(x.coerceAtLeast(-1.0)))
            val step = FULL_TURN / maxOf(MIN_ROW, (FULL_TURN * cosLat / spacingDeg).roundToInt())
            val j0 = ceil((focus.lon - half + HALF_TURN) / step).toInt()
            val j1 = floor((focus.lon + half + HALF_TURN) / step).toInt()
            if (j1 >= j0) rows += Row(lat, DoubleArray(j1 - j0 + 1) { -HALF_TURN + (j0 + it) * step })
        }
        return rows
    }

    /** The smoothing box for [spacingDeg]: the field's pixels across one spacing, rounded to odd. */
    fun boxSize(
        field: HeightField,
        spacingDeg: Double,
    ): Int = (spacingDeg * field.pxPerDegLat).roundToInt().coerceAtLeast(1) or 1

    /** True when triangle a, b, c of [positions] winds counter-clockwise seen from outside (the sphere's center at 0). */
    private fun facesOut(
        positions: FloatArray,
        a: Int,
        b: Int,
        c: Int,
    ): Boolean {
        fun p(i: Int) = Vec3(positions[i * AXES].toDouble(), positions[i * AXES + 1].toDouble(), positions[i * AXES + 2].toDouble())
        val pa = p(a)
        val pb = p(b)
        val pc = p(c)
        return (((pb - pa) cross (pc - pa)) dot (pa + pb + pc)) > 0
    }

    /** [n] moved onto the circle θ from [focus], keeping its bearing. */
    private fun onRim(
        focus: Vec3,
        n: Vec3,
        thetaDeg: Double,
    ): Vec3 {
        val side = (n - focus * (n dot focus)).normalized()
        val t = Math.toRadians(thetaDeg)
        return (focus * cos(t) + side * sin(t)).normalized()
    }

    private const val AXES = 3
    private const val FULL_TURN = 360.0
    private const val HALF_TURN = 180.0
    private const val MIN_ROW = 3
    private const val POLE_DEG = 90.0
}
