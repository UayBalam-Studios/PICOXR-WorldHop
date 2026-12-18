package com.uaybalam.worldhop.core.terrain

import com.uaybalam.worldhop.core.config.ReliefConfig
import com.uaybalam.worldhop.core.math.Quat
import com.uaybalam.worldhop.core.math.Vec3

/**
 * The relief's light (D45, pure). It's fixed to the viewer, upper left (ReliefConfig.LIGHT_VIEW_*), and the
 * GlobeSurface material wants it in the globe frame, where the sphere's and the patches' normals are: conj(O) · L for
 * the globe's orientation O, so as the globe turns, its slopes catch it. The same conversion as MarkerFade's focus.
 */
object ReliefLight {
    val VIEW: Vec3 = Vec3(ReliefConfig.LIGHT_VIEW_X, ReliefConfig.LIGHT_VIEW_Y, ReliefConfig.LIGHT_VIEW_Z).normalized()

    /** The light in the globe frame for the globe's orientation [q]. */
    fun globeDir(q: Quat): Vec3 = q.conjugate().rotate(VIEW)

    /**
     * [globeDir] for the orientation (x, y, z, w) in [q], into [out] without allocating (FrameDriver's path, TECH-08):
     * Rᵀ · L, R being q's rotation matrix; [view] is the light in the view frame (DBG `relief_light` changes it).
     */
    fun globeDirInto(
        q: DoubleArray,
        out: DoubleArray,
        view: Vec3 = VIEW,
    ) {
        val x = q[0]
        val y = q[1]
        val z = q[2]
        val w = q[3]
        val lx = view.x
        val ly = view.y
        val lz = view.z
        out[0] = (1 - 2 * (y * y + z * z)) * lx + 2 * (x * y + w * z) * ly + 2 * (x * z - w * y) * lz
        out[1] = 2 * (x * y - w * z) * lx + (1 - 2 * (x * x + z * z)) * ly + 2 * (y * z + w * x) * lz
        out[2] = 2 * (x * z + w * y) * lx + 2 * (y * z - w * x) * ly + (1 - 2 * (x * x + y * y)) * lz
    }
}
