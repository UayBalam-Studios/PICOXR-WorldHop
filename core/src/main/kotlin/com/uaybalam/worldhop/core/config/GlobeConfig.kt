package com.uaybalam.worldhop.core.config

/** Where the globe's controls live (SP-04): the system Toolbar until D41, Augments since; PANEL lifts the globe. */
enum class ToolbarMode { TOOLBAR, AUGMENT, PANEL }

/**
 * Globe constants (FR-09 to FR-16, SP-04, SP-05). Meter values are for a 0.70 m volume; [GlobeGeometry] scales
 * them by VOLUME_M / 0.70 (D-25). The Phase 1 probe answers (VOLUME_M, TOOLBAR_MODE, FLIP_V, WINDING_CCW,
 * GLOBE_HOVER) are the emulator values, adopted for Phase 2 by the human's decision (2026-10-25) until the headset
 * checks record their own (CLAUDE.md).
 */
object GlobeConfig {
    const val REFERENCE_VOLUME_M = 0.70

    /**
     * The Globe level's volume (D41, the human's choice 2026-11-16): a 1.14 m globe in a 1.42 m volume, 36° across at
     * the 1.75 m where PICO opens a window's center, as the V2 Proportions board draws it. Every meter value scales
     * with it (D-25).
     */
    const val VOLUME_M = 1.42

    /** D41: the controls column and the search dock are Augments beside and under the volume (no geometry change). */
    val TOOLBAR_MODE = ToolbarMode.AUGMENT

    /**
     * The system's largest volume side (knowledge base `spatial-design_foundation_window.md`: at most 2700 dp a side):
     * 2.16 m at the emulator's 0.8 mm a dp. The app clamps a level's volume to it (`globe_volume_clamped`).
     */
    const val MAX_VOLUME_DP = 2700f

    /** The emulator's dp size (`LocalPhysicalLengthConverter`, Phase 1: 875 dp = 0.70 m), for the volume-cap test. */
    const val EMULATOR_M_PER_DP = 0.0008

    const val R0_M = 0.28
    const val CONTENT_CENTER_Y_M = 0.0
    const val PANEL_R0_M = 0.26
    const val PANEL_CONTENT_CENTER_Y_M = 0.03
    const val BOUNDS_MARGIN_M = 0.02

    const val DOT_LIFT_M = 0.001

    /** Dot radius per tier as a fraction of the level's dot radius (FR-13): T1, T2, T3. */
    val DOT_TIER_FACTORS = doubleArrayOf(1.0, 0.8, 0.65)

    /** From/To pins (FR-15): a stem cylinder along the airport's normal, then a head sphere on top. */
    const val PIN_STEM_H_M = 0.014
    const val PIN_STEM_R_M = 0.0012
    const val PIN_HEAD_R_M = 0.0042

    /**
     * The landmark preview's ring (D43, board 22): a white ring and a translucent gold halo around the previewed
     * airport, flat in its tangent plane RING_LIFT_M above the surface (over the dots, at DOT_LIFT_M). Radii are
     * multiples of the level's dot radius; at caps the IATA labels keep clear of the white ring, not of the halo.
     */
    const val RING_LIFT_M = 0.0015
    const val RING_INNER_DOTS = 3.6
    const val RING_OUTER_DOTS = 4.4
    const val RING_HALO_DOTS = 7.0
    const val RING_SEGMENTS = 48

    const val PICK_RADIUS_M = 0.020
    const val LIST_MAX = 5

    /**
     * The markers' fade at every level (D42), as fractions of the visible disc's radius seen from VIEW_DISTANCE_M: full
     * opacity out to [FADE_INNER_DISC], none at [FADE_OUTER_DISC], the rim. The human drew it on 2026-11-17 as a red
     * line about 90% of the way out, "equivalent on all zoom sizes"; `MarkerFade` turns it into each level's angles.
     */
    const val FADE_INNER_DISC = 0.90
    const val FADE_OUTER_DISC = 1.0

    /**
     * The tier dot sprites' disc fills this much of its atlas cell (D42), the rest an antialiased margin: a dot's quad is
     * the level's dot radius / this, so the disc keeps FR-13's radius.
     */
    const val DOT_SPRITE_FILL = 0.875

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

    const val IDLE_BEFORE_SPIN_MS = 8000L
    const val SPIN_DEG_PER_S = 4.0

    /**
     * A flick's coast (2026-11-26, the human's request; undocumented in the app on purpose, to be discovered): a drag
     * let go while the hand still moves keeps the globe turning about its axis, like a desk globe, and friction stops
     * it. The hand's speed over the drag's last FLING_WINDOW_MS sets the turn rate (on the level's sphere, as the drag
     * turns it); under COAST_MIN_DEG_PER_S the globe rests where it was let go, and COAST_MAX_DEG_PER_S caps a wild
     * throw. The friction is viscous (COAST_TAU_S) plus a constant drag (COAST_DECEL_DEG_PER_S2), so the coast slows
     * smoothly and stops at a finite time, at zero speed: 100°/s turns about 120° in 3.3 s.
     */
    const val FLING_WINDOW_MS = 100L
    const val COAST_MIN_DEG_PER_S = 20.0
    const val COAST_MAX_DEG_PER_S = 270.0
    const val COAST_TAU_S = 2.0
    const val COAST_DECEL_DEG_PER_S2 = 12.0

    /**
     * The airport dots and their IATA labels fade out while the user turns the globe (a drag, then its coast) and back
     * in once it rests (2026-11-26, the human's request); the trip's pins, ring and route stay. Each is the time for a
     * whole fade; a partial one takes its share. With reduce motion they hide and show at once. The human found the
     * first 180 / 400 ms "too quick … it should be slower" on the headset; DBG `dots_fade_ms "<out> <in>"` retimes them live.
     */
    const val DOTS_FADE_OUT_MS = 700L
    const val DOTS_FADE_IN_MS = 1400L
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

    /** Height of the content center above the volume center (PANEL mode lifts it, SP-04). */
    val contentCenterYM: Double =
        (if (panel) GlobeConfig.PANEL_CONTENT_CENTER_Y_M else GlobeConfig.CONTENT_CENTER_Y_M) * scale

    val pickRadiusM: Double = GlobeConfig.PICK_RADIUS_M * scale

    /** SP-05: every generated vertex keeps |x|, |y|, |z| within this half extent at L0 (`LevelSpec.boundsHalfM`). */
    val boundsHalfM: Double = volumeM / 2 - GlobeConfig.BOUNDS_MARGIN_M * scale

    companion object {
        /** The configuration every `:core` test builds (FR-09): TOOLBAR mode in a 0.70 m volume. */
        val REFERENCE = GlobeGeometry(GlobeConfig.REFERENCE_VOLUME_M, ToolbarMode.TOOLBAR)
    }
}
