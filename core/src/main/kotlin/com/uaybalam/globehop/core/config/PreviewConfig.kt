package com.uaybalam.globehop.core.config

import kotlin.math.min

/**
 * The landmark preview (D43, boards 22–23): a fixed-scale volume beside the globe, in meters, with the model standing
 * on a translucent stand STAND_CLEAR_M above its floor. A model fits a cylinder FIT_RADIUS_M wide and FIT_HEIGHT_M
 * tall, so no turn takes it out of the volume (a model across its walls would be clipped, at a cost: knowledge base,
 * "avoid leaving objects partially outside volumetric WindowContainer bounds"). A drag turns it TURN_DEG_PER_M per
 * meter of hand travel across the view.
 */
object PreviewConfig {
    const val VOLUME_W_M = 0.48f
    const val VOLUME_H_M = 0.54f
    const val VOLUME_D_M = 0.48f

    /** The stand's top above the volume's floor, the room kept at the sides and the room kept at the top. */
    const val STAND_CLEAR_M = 0.03
    const val SIDE_CLEAR_M = 0.03
    const val TOP_CLEAR_M = 0.06

    /** The stand: wider than the fit by STAND_MARGIN_M, STAND_HEIGHT_M thick. */
    const val STAND_MARGIN_M = 0.02
    const val STAND_HEIGHT_M = 0.008

    /** Where the stand's top is, from the volume's center (+y up). */
    const val FLOOR_Y_M = -VOLUME_H_M / 2.0 + STAND_CLEAR_M

    val FIT_RADIUS_M: Double = min(VOLUME_W_M, VOLUME_D_M) / 2.0 - SIDE_CLEAR_M
    const val FIT_HEIGHT_M = VOLUME_H_M - STAND_CLEAR_M - TOP_CLEAR_M

    /** Each landmark starts turned this far (three-quarters on, its front toward the user's left), and turns with a drag. */
    const val START_YAW_DEG = -30.0
    const val TURN_DEG_PER_M = 360.0

    /** Models kept loaded, disabled, so "More in …" switches back without loading again. */
    const val KEPT_MODELS = 3
}
