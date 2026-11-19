package com.uaybalam.globehop.ecs

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.Material
import com.pico.spatial.core.ecs.resource.ShaderGraphMaterial
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial

/**
 * Which material a globe surface wears (D45): its GlobeSurface instance [shaded] while the relief is on and the material
 * loaded, else an unlit one over [albedo] (no GlobeSurface or terrain, or DBG `relief off`). The SDK closes a material a
 * ModelComponent stops using unless it's global (D42), so an unlit material is never reused: each switch to unlit makes
 * a fresh one, and the switch back lets the SDK close it. Reusing one crashed the second `relief off` (2026-11-19).
 * [shaded] comes from SurfaceMaterial's pool, which made it global. Main thread.
 */
class SurfaceLook(
    private val albedo: TextureResource,
    private val shaded: ShaderGraphMaterial?,
) {
    /** The unlit material the surface wears now, or null while it wears [shaded]. */
    private var unlit: UnlitMaterial? = null

    /** The material a new surface starts in for [reliefOn]. */
    fun first(reliefOn: Boolean): Material = if (reliefOn && shaded != null) shaded else newUnlit()

    /** Switches [models] to the material for [reliefOn]; nothing when they already wear it. */
    fun set(
        reliefOn: Boolean,
        models: List<Entity>,
    ) {
        val material: Material =
            if (reliefOn && shaded != null) {
                if (unlit == null) return
                unlit = null
                shaded
            } else {
                if (unlit != null) return
                newUnlit()
            }
        models.forEach { it.components[ModelComponent::class.java]?.materials?.set(0, material) }
    }

    private fun newUnlit(): UnlitMaterial =
        UnlitMaterial.create(BlendingMode.OPAQUE).apply { setBaseColorTexture(albedo) }.also { unlit = it }
}
