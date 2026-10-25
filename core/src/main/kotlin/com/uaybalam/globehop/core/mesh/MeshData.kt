package com.uaybalam.globehop.core.mesh

/**
 * Mesh buffers built in `:core` (TECH-04, TECH-07): xyz [positions] and [normals], uv pairs in [uvs] (top-left
 * origin), and triangle [indices]. `:app` converts them into the SDK's MeshModel.
 */
class MeshData(
    val positions: FloatArray,
    val normals: FloatArray,
    val uvs: FloatArray,
    val indices: IntArray,
) {
    val vertexCount: Int get() = positions.size / 3
    val triangleCount: Int get() = indices.size / 3
}
