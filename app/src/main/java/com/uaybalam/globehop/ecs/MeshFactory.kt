package com.uaybalam.globehop.ecs

import com.pico.spatial.core.ecs.resource.MeshModel
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.math.Vector2
import com.pico.spatial.core.math.Vector3
import com.uaybalam.globehop.core.mesh.MeshData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Turns `:core` [MeshData] into SDK meshes (TECH-07). */
object MeshFactory {
    /** The SDK's MeshModel for [mesh]. Plain data, so it can be built off the main thread. */
    fun model(mesh: MeshData): MeshModel {
        val count = mesh.vertexCount
        val positions = ArrayList<Vector3>(count)
        val normals = ArrayList<Vector3>(count)
        val uvs = ArrayList<Vector2>(count)
        for (i in 0 until count) {
            positions += Vector3(mesh.positions[i * 3], mesh.positions[i * 3 + 1], mesh.positions[i * 3 + 2])
            normals += Vector3(mesh.normals[i * 3], mesh.normals[i * 3 + 1], mesh.normals[i * 3 + 2])
            uvs += Vector2(mesh.uvs[i * 2], mesh.uvs[i * 2 + 1])
        }
        return MeshModel(positions = positions, triangleIndices = mesh.indices.asList(), normals = normals, uv0 = uvs)
    }

    /** The renderable mesh. Phase 1 found it can be created off the main thread (CLAUDE.md, mesh threading). */
    fun resource(model: MeshModel, name: String): MeshResource =
        MeshResource.createWithMeshModel(model = model, bounds = null, name = name)

    /**
     * Runs [block] (mesh and texture creation) on Dispatchers.Default, or on the calling thread when the SDK refuses
     * it there, the pattern Phase 1's `probe_mesh_thread` measured (TECH-07).
     */
    suspend fun <T> offMain(block: () -> T): T =
        withContext(Dispatchers.Default) { runCatching(block) }.getOrElse { block() }
}
