package com.uaybalam.worldhop.core.config

/**
 * Globe labels (FR-14, D-17). Meter values are for a 0.70 m volume and scale with [GlobeGeometry.scale]; the
 * atlas values are pixels in the 1024² label atlas.
 */
object LabelConfig {
    /** Text height; a quad is 1.6 × this tall and (widthEm + 0.6) × this wide, both × labelScale. */
    const val LABEL_TEXT_M = 0.011
    const val QUAD_HEIGHT_EM = 1.6
    const val QUAD_PAD_EM = 0.6

    /** Minimum clearance between labels; also the step added when the To label moves up. */
    const val LABEL_GAP_M = 0.002

    /** From/To labels sit north of their pin by half their height plus this. */
    const val PIN_LABEL_NORTH_M = 0.004

    /** How many times the To label may move up to clear the From label. */
    const val MAX_TO_MOVES = 3

    /**
     * How many times the route's label may move north (and the fare's south) to clear the From and To labels
     * (2026-11-27): on a short trip all four sit within a label's width, and To may already sit a step up from From.
     */
    const val MAX_ROUTE_MOVES = 6

    /** IATA labels (Phase 4): the gap from the dot's center to the label's left edge, the lift above the surface. */
    const val LABEL_OFFSET_M = 0.005
    const val LABEL_LIFT_M = 0.002

    /**
     * D42: a level's IATA labels cover the whole sphere and MarkerFade decides which show, so no label box or 40-label
     * cap; this only bounds the mesh (Close-up keeps 660 of its 4,131 requests at the default label size).
     */
    const val MAX_GLOBE_LABELS = 3000

    /** The trip labels' atlas (From, To, the route, the fare, the ring's chip): ATLAS_PX wide, this tall. */
    const val ATLAS_PX = 1024
    const val TRIP_ATLAS_HEIGHT_PX = 256
    const val TEXT_PX = 40
    const val CELL_HEIGHT_PX = 64
    const val CELL_PAD_PX = 12
    const val PLATE_ALPHA = 0.55
}
