package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LabelConfig
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** What a label marks. ROUTE arrives in Phase 5 and IATA in Phase 4. */
enum class LabelKind { FROM, TO, ROUTE, IATA }

/**
 * One label to place. [widthEm] is the text's measured width in ems at the atlas text size (LabelAtlas measures it),
 * so planning and rendering agree on the quad's size (FR-14). [key] names its atlas cell.
 */
data class LabelRequest(val key: String, val kind: LabelKind, val widthEm: Double, val at: LatLon)

/**
 * A placed label: a [widthM] × [heightM] quad centered at [center], with [right] along local east and [up] along
 * local north, all in the globe frame at L0.
 */
data class PlacedLabel(
    val request: LabelRequest,
    val center: Vec3,
    val right: Vec3,
    val up: Vec3,
    val widthM: Double,
    val heightM: Double,
)

/** Label placement (FR-14, pure). Phase 2 places the From/To labels at the Globe level. */
object LabelPlanner {
    fun quadHeight(geometry: GlobeGeometry, labelScale: Double): Double =
        LabelConfig.QUAD_HEIGHT_EM * LabelConfig.LABEL_TEXT_M * labelScale * geometry.scale

    fun quadWidth(widthEm: Double, geometry: GlobeGeometry, labelScale: Double): Double =
        (widthEm + LabelConfig.QUAD_PAD_EM) * LabelConfig.LABEL_TEXT_M * labelScale * geometry.scale

    /**
     * The From and To labels at L0, which are never dropped. Each lies in the tangent plane at the pin head's top
     * (surface + PIN_STEM_H_M + 2 × PIN_HEAD_R_M), centered on its pin and shifted north by half its height +
     * PIN_LABEL_NORTH_M. A To label within LABEL_GAP_M of the From label moves up by one label height +
     * LABEL_GAP_M, at most MAX_TO_MOVES times, and then stays.
     */
    fun planL0(
        from: LabelRequest?,
        to: LabelRequest?,
        geometry: GlobeGeometry = GlobeGeometry(),
        labelScale: Double = 1.0,
    ): List<PlacedLabel> {
        val placedFrom = from?.let { pinLabel(it, geometry, labelScale) }
        val placedTo = to?.let { pinLabel(it, geometry, labelScale) }
        if (placedFrom == null || placedTo == null) return listOfNotNull(placedFrom, placedTo)
        val gap = LabelConfig.LABEL_GAP_M * geometry.scale
        var moved: PlacedLabel = placedTo
        var moves = 0
        while (moves < LabelConfig.MAX_TO_MOVES && conflicts(placedFrom, moved, gap)) {
            moved = moved.copy(center = moved.center + moved.up * (moved.heightM + gap))
            moves++
        }
        return listOf(placedFrom, moved)
    }

    private fun pinLabel(request: LabelRequest, geometry: GlobeGeometry, labelScale: Double): PlacedLabel {
        val height = quadHeight(geometry, labelScale)
        val width = quadWidth(request.widthEm, geometry, labelScale)
        val radius = geometry.r0M + (GlobeConfig.PIN_STEM_H_M + 2 * GlobeConfig.PIN_HEAD_R_M) * geometry.scale
        val (right, up) = tangentBasis(request.at)
        val north = height / 2 + LabelConfig.PIN_LABEL_NORTH_M * geometry.scale
        val center = GlobeMath.unit(request.at) * radius + up * north
        return PlacedLabel(request, center, right, up, width, height)
    }

    /**
     * True when [b]'s rectangle comes within [gap] of [a]'s, measured in [a]'s plane. Labels far apart on the
     * sphere never conflict; for nearby ones the two tangent planes are practically the same.
     */
    fun conflicts(a: PlacedLabel, b: PlacedLabel, gap: Double): Boolean {
        val d = b.center - a.center
        if (d.length() > a.widthM + b.widthM + a.heightM + b.heightM + gap) return false
        val dx = abs(d dot a.right)
        val dy = abs(d dot a.up)
        return dx < (a.widthM + b.widthM) / 2 + gap && dy < (a.heightM + b.heightM) / 2 + gap
    }

    /** Local east and north at [at], in the globe frame. */
    fun tangentBasis(at: LatLon): Pair<Vec3, Vec3> {
        val phi = Math.toRadians(at.lat)
        val lambda = Math.toRadians(at.lon)
        val east = Vec3(cos(lambda), 0.0, -sin(lambda))
        val north = Vec3(-sin(phi) * sin(lambda), cos(phi), -sin(phi) * cos(lambda))
        return east to north
    }
}
