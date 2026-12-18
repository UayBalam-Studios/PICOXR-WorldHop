package com.uaybalam.worldhop.core.mesh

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

    companion object {
        /**
         * [parts] in order as one mesh, their indices shifted past the vertices before them, so one transparent draw
         * keeps their order (D42: a level's dots, then its labels on top).
         */
        fun concat(vararg parts: MeshData): MeshData {
            val positions = FloatArray(parts.sumOf { it.positions.size })
            val normals = FloatArray(positions.size)
            val uvs = FloatArray(parts.sumOf { it.uvs.size })
            val indices = IntArray(parts.sumOf { it.indices.size })
            var p = 0
            var t = 0
            var i = 0
            var vertices = 0
            for (part in parts) {
                part.positions.copyInto(positions, p)
                part.normals.copyInto(normals, p)
                part.uvs.copyInto(uvs, t)
                for (index in part.indices) indices[i++] = index + vertices
                p += part.positions.size
                t += part.uvs.size
                vertices += part.vertexCount
            }
            return MeshData(positions, normals, uvs, indices)
        }
    }
}
