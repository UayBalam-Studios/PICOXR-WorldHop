package com.uaybalam.worldhop.ecs

import android.os.SystemClock
import com.pico.spatial.core.ecs.Entity
import com.uaybalam.worldhop.log.GhLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads the route's plane, `models/narrowbody_airliner.glb` (FR-17, D32), with the SDK's model loader. The 6.1 knowledge base
 * documents `asset://` URIs for `.glb`, and its sample calls `Entity.load` on Dispatchers.IO; when that fails,
 * `Entity.loadSuspend` runs the load from Main. `plane_loaded ms thread` records which worked, and
 * `plane_load_failed reason` that neither did (the route then shows without the plane). Main thread.
 */
object PlaneLoader {
    private const val URI = "asset://models/narrowbody_airliner.glb"

    suspend fun load(): Entity? {
        val start = SystemClock.elapsedRealtime()
        val offMain = withContext(Dispatchers.IO) { runCatching { Entity.load(URI) } }
        val loaded = offMain.getOrNull() ?: runCatching { Entity.loadSuspend(URI) }.getOrNull()
        if (loaded == null) {
            GhLog.evt("plane_load_failed", "reason" to offMain.exceptionOrNull()?.javaClass?.simpleName)
            return null
        }
        GhLog.evt("plane_loaded", "ms" to SystemClock.elapsedRealtime() - start, "thread" to if (offMain.isSuccess) "io" else "main")
        return loaded
    }
}
