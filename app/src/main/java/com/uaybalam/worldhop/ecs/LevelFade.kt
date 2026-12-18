package com.uaybalam.worldhop.ecs

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.OpacityControllerComponent
import com.uaybalam.worldhop.core.config.GlobeConfig

/**
 * A level crossfade (FR-12): every [incoming] group goes from transparent to opaque and every [outgoing] one the other
 * way over LEVEL_FADE_MS from [startMs], through OpacityControllerComponents whose `opacity` changes in place each
 * frame, so the fade allocates nothing (FADE_IN_PLACE, Phase 4's probe). Opacity multiplies through each group's
 * descendants, the fade material's included (D42's probe). Since D42 a level brings its patch and its marker root in
 * together. Created before [incoming] is attached or enabled, so it never shows a frame at full opacity. Main thread.
 */
class LevelFade(private val incoming: List<Entity>, private val outgoing: List<Entity>, private val startMs: Long) {
    private val incomingOpacity = incoming.map { OpacityControllerComponent(0f).also(it.components::set) }
    private val outgoingOpacity = outgoing.map { OpacityControllerComponent(1f).also(it.components::set) }
    private var ended = false

    /**
     * Sets every opacity for [nowMs]. True on the frame after the last values were set: the SDK syncs a changed
     * component after the frame's systems run, so one removed in the frame its opacity changed comes back (Phase 4's
     * Scene Inspector trace).
     */
    fun tick(nowMs: Long): Boolean {
        if (ended) return true
        val t = ((nowMs - startMs).toFloat() / GlobeConfig.LEVEL_FADE_MS).coerceIn(0f, 1f)
        incomingOpacity.forEach { it.opacity = t }
        outgoingOpacity.forEach { it.opacity = 1f - t }
        ended = t >= 1f
        return false
    }

    /** Removes the opacity components; disable [outgoing] first, so it doesn't flash back to opaque. */
    fun finish() {
        (incoming + outgoing).forEach { it.components.remove(OpacityControllerComponent::class.java) }
    }
}
