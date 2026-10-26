package com.uaybalam.globehop.core.config

/** Where GlobeToolbar lives (SP-04). Phase 1 records the mode that works on the device. */
enum class ToolbarMode { TOOLBAR, AUGMENT, PANEL }

/**
 * Globe constants (FR-09 to FR-16, SP-04, SP-05). Meter values are for a 0.70 m volume; [GlobeGeometry] scales
 * them by VOLUME_M / 0.70 (D-25). The Phase 1 probe answers (VOLUME_M, TOOLBAR_MODE, FLIP_V, WINDING_CCW,
 * GLOBE_HOVER) are the emulator values, adopted for Phase 2 by the human's decision (2026-10-25) until the headset
 * checks record their own (CLAUDE.md).
 */
object GlobeConfig {
    const val REFERENCE_VOLUME_M = 0.70
    const val VOLUME_M = 0.70
    val TOOLBAR_MODE = ToolbarMode.TOOLBAR

    const val R0_M = 0.28
    const val DISPLAY_HALF_W_M = 0.30
    const val CONTENT_CENTER_Y_M = 0.0
    const val PANEL_R0_M = 0.26
    const val PANEL_DISPLAY_HALF_W_M = 0.27
    const val PANEL_CONTENT_CENTER_Y_M = 0.03
    const val CAP_APEX_Z_M = 0.20
    const val BOUNDS_MARGIN_M = 0.02

    const val SPHERE_LAT_SEGMENTS = 64
    const val SPHERE_LON_SEGMENTS = 128
    const val CAP_RINGS = 24
    const val CAP_SEGMENTS = 64

    const val DOT_LIFT_M = 0.001

    /** Dot radius per tier as a fraction of the level's dot radius (FR-13): T1, T2, T3. */
    val DOT_TIER_FACTORS = doubleArrayOf(1.0, 0.8, 0.65)

    /** From/To pins (FR-15): a stem cylinder along the airport's normal, then a head sphere on top. */
    const val PIN_STEM_H_M = 0.014
    const val PIN_STEM_R_M = 0.0012
    const val PIN_HEAD_R_M = 0.0042

    const val PICK_RADIUS_M = 0.020
    const val LIST_MAX = 5

    /** At caps, dots and labels show for airports within θ_k − this of the focus (FR-13), clear of the lens edge. */
    const val CAP_VISIBLE_MARGIN_DEG = 0.3

    /**
     * True: an `OpacityControllerComponent`'s `opacity` can change in place, so level crossfades animate without
     * allocating (FR-12). The Phase 4 probe on the emulator showed the globe see-through at 0.3 set in place, the
     * same as a fresh component (docs/evidence/phase-4/00_opacity*). With false, level changes switch instantly.
     */
    const val FADE_IN_PLACE = true

    const val FLY_DEG_PER_S = 150.0
    const val FLY_MIN_MS = 400L
    const val FLY_MAX_MS = 1200L
    const val LEVEL_FADE_MS = 200L

    /** zoom-3d: a level change grows or shrinks the globe over this (with reduce motion, at once). */
    const val ZOOM_GROW_MS = 600L

    /** zoom-3d: at caps the base sphere sits this far under the detail patch and its markers, built at R_k. */
    const val BASE_SINK_M = 0.003
    const val IDLE_BEFORE_SPIN_MS = 8000L
    const val SPIN_DEG_PER_S = 4.0
    const val SCALE_ZOOM_IN = 1.30
    const val SCALE_ZOOM_OUT = 0.77

    /**
     * True: the runtime samples `MeshModel.uv0` with a bottom-left origin. With false, the emulator showed every
     * basemap label upside down at the opposite latitude, and the label quads sampled the atlas's empty rows
     * (docs/evidence/phase-2, 09_labels_*). The knowledge base doesn't document the origin.
     */
    const val FLIP_V = true
    const val WINDING_CCW = true
    const val GLOBE_HOVER = false

    /** The L0 focus latitude limit (FR-09). */
    const val L0_LAT_LIMIT_DEG = 70.0

    /** The focus before the airports load, and DefaultFocus's fallback when the locale has no airports (FR-21). */
    const val INITIAL_FOCUS_LAT = 20.0
    const val INITIAL_FOCUS_LON = 0.0
}

/** Globe geometry for one volume size and toolbar mode: the [GlobeConfig] meters scaled by [scale] (D-25). */
data class GlobeGeometry(
    val volumeM: Double = GlobeConfig.VOLUME_M,
    val toolbarMode: ToolbarMode = GlobeConfig.TOOLBAR_MODE,
) {
    val scale: Double = volumeM / GlobeConfig.REFERENCE_VOLUME_M
    private val panel = toolbarMode == ToolbarMode.PANEL

    /** L0 sphere radius. */
    val r0M: Double = (if (panel) GlobeConfig.PANEL_R0_M else GlobeConfig.R0_M) * scale

    /** Half width of the magnified caps' footprint (FR-09). */
    val displayHalfWM: Double = (if (panel) GlobeConfig.PANEL_DISPLAY_HALF_W_M else GlobeConfig.DISPLAY_HALF_W_M) * scale

    /** Height of the content center above the volume center (PANEL mode lifts it, SP-04). */
    val contentCenterYM: Double =
        (if (panel) GlobeConfig.PANEL_CONTENT_CENTER_Y_M else GlobeConfig.CONTENT_CENTER_Y_M) * scale

    val capApexZM: Double = GlobeConfig.CAP_APEX_Z_M * scale
    val pickRadiusM: Double = GlobeConfig.PICK_RADIUS_M * scale

    /** SP-05: every generated vertex keeps |x|, |y|, |z| within this half extent. */
    val boundsHalfM: Double = volumeM / 2 - GlobeConfig.BOUNDS_MARGIN_M * scale

    companion object {
        /** The configuration every `:core` test builds (FR-09): TOOLBAR mode in a 0.70 m volume. */
        val REFERENCE = GlobeGeometry(GlobeConfig.REFERENCE_VOLUME_M, ToolbarMode.TOOLBAR)
    }
}
