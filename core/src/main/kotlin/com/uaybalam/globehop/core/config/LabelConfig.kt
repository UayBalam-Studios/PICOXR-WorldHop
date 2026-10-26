package com.uaybalam.globehop.core.config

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

    /** IATA labels (Phase 4): the gap from the dot's center to the label's left edge, the lift above the surface. */
    const val LABEL_OFFSET_M = 0.005
    const val LABEL_LIFT_M = 0.002
    const val MAX_LABELS = 40

    /** A cap's labels stay within |x|, |y| ≤ its detail patch's half width + this (zoom-3d). */
    const val LABEL_BOX_MARGIN_M = 0.02

    /** Beyond this latitude a label's axes are the view's +x and +y projected onto the tangent plane (FR-14). */
    const val POLE_BASIS_LAT_DEG = 85.0

    const val ATLAS_PX = 1024
    const val TEXT_PX = 40
    const val CELL_HEIGHT_PX = 64
    const val CELL_PAD_PX = 12
    const val PLATE_ALPHA = 0.55
}
