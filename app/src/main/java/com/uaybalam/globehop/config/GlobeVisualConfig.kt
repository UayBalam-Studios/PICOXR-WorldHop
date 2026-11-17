package com.uaybalam.globehop.config

/** Globe visuals (UI-11, FR-18); all 3D content is unlit (D-14). Colors are ARGB. */
object GlobeVisualConfig {
    // UI-11 dots, pins, labels and route (used from Phase 2)
    const val DOT_T1 = 0xFFFFC94A.toInt()
    const val DOT_T2 = 0xFFFFFFFF.toInt()
    const val DOT_T3 = 0xFF9FB3C8.toInt()
    const val PIN_FROM = 0xFF3D8BFD.toInt()
    const val PIN_TO = 0xFFFF6B5A.toInt()
    const val LABEL_PLATE_ALPHA = 0.55f
    const val ROUTE_ARC = 0xFFFFFFFF.toInt()
    const val ROUTE_ARC_ALPHA = 0.85f

    // The landmark preview's stand (D43): board 22's glass base, a faint white disc
    const val PREVIEW_STAND = 0xFFFFFFFF.toInt()
    const val PREVIEW_STAND_OPACITY = 0.18f

    // The ring around the previewed airport on the globe (D43, board 22): a white ring in a translucent gold halo
    const val RING = 0xFFFFFFFF.toInt()
    const val RING_HALO = 0xFFF2B33D.toInt()
    const val RING_HALO_OPACITY = 0.45f

    // PlaceholderBasemap (FR-18)
    const val HEMISPHERE_PX = 2048
    const val PLACEHOLDER_OCEAN = 0xFF0E3B5A.toInt()
    const val GRID_STEP_DEG = 15
    const val LABEL_STEP_DEG = 30
    const val GRID_LINE_ALPHA = 0.22f
    const val GRID_LINE_PX = 3f
    const val MAJOR_LINE_ALPHA = 0.45f
    const val MAJOR_LINE_PX = 5f
    const val LABEL_TEXT_PX = 36f
    const val LABEL_ALPHA = 0.70f
    const val LABEL_OFFSET_PX = 10f

    // Phase 1 probes
    const val MARKER_RADIUS_M = 0.006
    const val MARKER_COLOR = 0xFFFFFFFF.toInt()
    const val BLEND_QUAD_WIDTH_M = 0.10
    const val BLEND_QUAD_HEIGHT_M = 0.03
    const val BLEND_QUAD_GAP_M = 0.02
    const val BLEND_BITMAP_WIDTH_PX = 400
    const val BLEND_BITMAP_HEIGHT_PX = 120
    const val BLEND_TEXT_PX = 56f
}
