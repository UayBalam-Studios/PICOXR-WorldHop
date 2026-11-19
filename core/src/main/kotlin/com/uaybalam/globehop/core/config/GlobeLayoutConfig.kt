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

    /** How far outside the sphere's silhouette the dock's top and the column's right edge sit. */
    const val MARGIN_DEG = 1.5

    /** The furthest below and beside straight ahead the dock and the column go as the globe grows. */
    const val MAX_DOWN_DEG = 30.0
    const val MAX_SIDE_DEG = 30.0

    /**
     * The first-flight tour's cards (D44, TourLayout) keep their far edge within this of straight ahead: PICO's design
     * guidelines (`spatial-design_pico-design-guidelines.md`) put core content within ±33.5°, and never past ±42°. At 40°
     * the welcome's edge sat on the emulator camera's; at 38° the 480 dp welcome slides about 1° in over the globe's edge,
     * and the 420 dp steps still clear it.
     */
    const val TOUR_MAX_DEG = 38.0

    /** Step 4's card sits this far right of the dock's right end, on its plane. */
    const val TOUR_DOCK_GAP_M = 0.02

    /** The last card sits in front of the globe's upper right: its right edge this far inside the silhouette… */
    const val TOUR_DONE_INSET_DEG = 2.0

    /**
     * …and its middle this far above the globe's center, so it sits in the upper right as board 29 draws it, clear of
     * the route's label at the globe's center (at 5° the card covered it on the emulator, at 10° its top line).
     */
    const val TOUR_DONE_UP_DEG = 11.0
}
