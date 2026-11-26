package com.uaybalam.globehop.core.config

/** Where the globe's attachments sit (D41, `GlobeLayout`): the search dock, the panels above it, the controls column. */
object GlobeLayoutConfig {
    /**
     * How far from the viewer PICO opens a window's center (knowledge base
     * `spatial-sdk_spatial-container_understand-spatial-containers-&-space-state.md`): the angles below are seen from here.
     */
    const val VIEW_DISTANCE_M = 1.75

    /**
     * How far in front of the sphere's nearest point the attachments' plane sits, in the world (not scaled): clear of the
     * route arc and its label (RouteConfig.ARC_H_MAX_M, scaled, plus the label), which drew over the lists at 3 cm.
     */
    const val CLEAR_M = 0.10

    /** How far outside the sphere's silhouette the dock's top sits (and the tour's cards beside the globe). */
    const val MARGIN_DEG = 1.5

    /** How far outside the silhouette the controls column's right edge sits: 2° further left than D41's 1.5° (the human, 2026-11-26). */
    const val COLUMN_MARGIN_DEG = 3.5

    /** How far over the silhouette the trip title's bottom sits: higher than the dock's margin (the human, 2026-11-26). */
    const val TITLE_MARGIN_DEG = 3.0

    /** The furthest below and beside straight ahead the dock and the column go as the globe grows. */
    const val MAX_DOWN_DEG = 30.0
    const val MAX_SIDE_DEG = 30.0

    /**
     * The furthest above straight ahead the trip title's bottom goes (D51, "Plan your trip"): PICO's design guidelines
     * put core content within ±20° up and down, never past ±22.5°. At the Globe level it sits TITLE_MARGIN_DEG over the
     * 18.9° silhouette, at 21.9°; from Region in, the globe is taller than that, so the title crosses its top edge.
     */
    const val MAX_UP_DEG = 22.5

    /**
     * The first-flight tour's cards (D44, TourLayout) keep their far edge within this of straight ahead: PICO's design
     * guidelines (`spatial-design_pico-design-guidelines.md`) put core content within ±33.5°, and never past ±42°. At 40°
     * the welcome's edge sat on the emulator camera's; at 38° the 480 dp welcome slides about 1° in over the globe's edge,
     * and the 420 dp steps still clear it.
     */
    const val TOUR_MAX_DEG = 38.0

    /**
     * Beside the globe a card may reach this far out (PICO's "never past 42 degrees") rather than slide in over the
     * globe: the human, 2026-11-26, "The planet should look free, and no UI should appear in front". At the Globe level
     * the 480 dp welcome reaches 39.8 degrees; zoomed in, where even this doesn't fit, a card still slides in over the
     * globe's edge.
     */
    const val TOUR_EDGE_MAX_DEG = 42.0

    /** The Search card sits this far right of the dock's right end, and the cards under the dock this far below it. */
    const val TOUR_DOCK_GAP_M = 0.02
}
