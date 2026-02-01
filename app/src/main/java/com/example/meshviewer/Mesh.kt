package com.example.meshviewer

data class Mesh(
    val vertices: FloatArray
)

object MeshUtils {
    fun normalize(mesh: Mesh): Mesh {
        val verts = mesh.vertices.copyOf()
        if (verts.isEmpty()) {
            return mesh
        }
        var minX = Float.POSITIVE_INFINITY
        var minY = Float.POSITIVE_INFINITY
        var minZ = Float.POSITIVE_INFINITY
        var maxX = Float.NEGATIVE_INFINITY
        var maxY = Float.NEGATIVE_INFINITY
        var maxZ = Float.NEGATIVE_INFINITY
        var i = 0
        while (i < verts.size) {
            val x = verts[i]
            val y = verts[i + 1]
            val z = verts[i + 2]
            minX = minOf(minX, x)
            minY = minOf(minY, y)
            minZ = minOf(minZ, z)
            maxX = maxOf(maxX, x)
            maxY = maxOf(maxY, y)
            maxZ = maxOf(maxZ, z)
            i += 3
        }
        val centerX = (minX + maxX) / 2f
        val centerY = (minY + maxY) / 2f
        val centerZ = (minZ + maxZ) / 2f
        val extentX = maxX - minX
        val extentY = maxY - minY
        val extentZ = maxZ - minZ
        val scale = 1f / maxOf(extentX, maxOf(extentY, extentZ)).coerceAtLeast(1e-6f)
        i = 0
        while (i < verts.size) {
            verts[i] = (verts[i] - centerX) * scale
            verts[i + 1] = (verts[i + 1] - centerY) * scale
            verts[i + 2] = (verts[i + 2] - centerZ) * scale
            i += 3
        }
        return Mesh(verts)
    }
}
