package com.uaybalam.worldhop.core.landmarks

import com.uaybalam.worldhop.core.config.PreviewConfig
import kotlin.math.hypot
import kotlin.math.min

/** A model's box in its own units and space, from the SDK's `getVisualBounds(relativeTo = model)`. */
data class ModelBox(val minX: Double, val minY: Double, val minZ: Double, val maxX: Double, val maxY: Double, val maxZ: Double)

/**
 * How the landmark preview stands a model on its stand (D43), pure: [scale] fits its turned extent (the half-diagonal
 * of its footprint about its middle) within FIT_RADIUS_M and its height within FIT_HEIGHT_M, and [offsetX], [offsetY]
 * and [offsetZ] (meters, the model's position under the turning pivot) put the middle of its base on the pivot. That
 * also stands right a model whose origin isn't under its middle, or whose lowest point isn't its origin (the Anne Frank
 * House sits 10 cm below its own). [height] and [radius] are its size on the stand, for its collider.
 */
data class PreviewFit(
    val scale: Double,
    val offsetX: Double,
    val offsetY: Double,
    val offsetZ: Double,
    val height: Double,
    val radius: Double,
) {
    companion object {
        /** The fit for [box], or null when it has no size to fit. */
        fun of(box: ModelBox, fitRadius: Double = PreviewConfig.FIT_RADIUS_M, fitHeight: Double = PreviewConfig.FIT_HEIGHT_M): PreviewFit? {
            val height = box.maxY - box.minY
            val reach = hypot((box.maxX - box.minX) / 2, (box.maxZ - box.minZ) / 2)
            val scale =
                when {
                    !height.isFinite() || !reach.isFinite() -> return null
                    height > 0 && reach > 0 -> min(fitRadius / reach, fitHeight / height)
                    height > 0 -> fitHeight / height
                    reach > 0 -> fitRadius / reach
                    else -> return null
                }
            val centerX = (box.minX + box.maxX) / 2
            val centerZ = (box.minZ + box.maxZ) / 2
            return PreviewFit(scale, -centerX * scale, -box.minY * scale, -centerZ * scale, height * scale, reach * scale)
        }
    }
}
