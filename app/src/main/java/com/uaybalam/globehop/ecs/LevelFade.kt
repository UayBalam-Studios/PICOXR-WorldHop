package com.uaybalam.globehop.ecs

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.OpacityControllerComponent
import com.uaybalam.globehop.core.config.GlobeConfig

/**
 * A level crossfade (FR-12): [incoming] goes from transparent to opaque and [outgoing] the other way over
 * LEVEL_FADE_MS from [startMs], through OpacityControllerComponents whose `opacity` changes in place each frame, so
 * the fade allocates nothing (FADE_IN_PLACE, Phase 4's probe). Opacity multiplies through each group's
 * descendants. Created before [incoming] is attached or enabled, so it never shows a frame at full opacity. Main
 * thread.
 */
class LevelFade(private val incoming: Entity, private val outgoing: Entity, private val startMs: Long) {
    private val incomingOpacity = OpacityControllerComponent(0f)
    private val outgoingOpacity = OpacityControllerComponent(1f)
    private var ended = false

    init {
        incoming.components.set(incomingOpacity)
        outgoing.components.set(outgoingOpacity)
    }

    /**
     * Sets both opacities for [nowMs]. True on the frame after the last values were set: the SDK syncs a changed
     * component after the frame's systems run, so one removed in the frame its opacity changed comes back (Phase 4's
     * Scene Inspector trace).
     */
    fun tick(nowMs: Long): Boolean {
        if (ended) return true
        val t = ((nowMs - startMs).toFloat() / GlobeConfig.LEVEL_FADE_MS).coerceIn(0f, 1f)
        incomingOpacity.opacity = t
        outgoingOpacity.opacity = 1f - t
        ended = t >= 1f
        return false
    }

    /** Removes the opacity components; disable [outgoing] first, so it doesn't flash back to opaque. */
    fun finish() {
        incoming.components.remove(OpacityControllerComponent::class.java)
        outgoing.components.remove(OpacityControllerComponent::class.java)
    }
}
