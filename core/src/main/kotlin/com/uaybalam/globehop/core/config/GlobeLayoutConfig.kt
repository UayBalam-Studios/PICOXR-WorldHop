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
}
