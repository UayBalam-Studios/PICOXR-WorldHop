package com.uaybalam.globehop.ecs

import android.os.SystemClock
import com.pico.spatial.core.ecs.SceneUpdateContext
import com.pico.spatial.core.ecs.System
import com.pico.spatial.ui.foundation.dsl.registerSystem
import com.pico.spatial.ui.foundation.dsl.unregisterSystem

/**
 * The one per-frame driver (TECH-08): an ECS System registered while GlobeVolume is open. The runtime keeps one
 * instance per scene, so [ticker] must be idempotent within a frame: it works from absolute time, not from the
 * frame delta. Phase 1 drives DBG `frame_probe`; fly-to, spin, arc growth and the plane join later.
 */
class FrameDriver : System() {
    override fun update(context: SceneUpdateContext) {
        ticker?.tick(SystemClock.uptimeMillis())
    }

    /** Per-frame work. Main thread. */
    fun interface Ticker {
        fun tick(nowMs: Long)
    }

    companion object {
        private var users = 0

        /** Set while something animates; null otherwise. Main thread. */
        var ticker: Ticker? = null

        /** Registers the System for its first user. Main thread. */
        fun acquire() {
            if (users++ == 0) registerSystem<FrameDriver>()
        }

        /** Unregisters the System when its last user leaves. Main thread. */
        fun release() {
            if (users > 0 && --users == 0) unregisterSystem<FrameDriver>()
        }
    }
}
