package com.example.deneme

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer

class MeshData(
    val vertexBuffer: FloatBuffer,
    val indexBuffer: ShortBuffer
) {
    companion object {
        fun fromArrays(vertices: FloatArray, indices: ShortArray): MeshData {
            val vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer()
                .apply {
                    put(vertices)
                    position(0)
                }

            val indexBuffer = ByteBuffer.allocateDirect(indices.size * 2)
                .order(ByteOrder.nativeOrder())
                .asShortBuffer()
                .apply {
                    put(indices)
                    position(0)
                }

            return MeshData(vertexBuffer, indexBuffer)
        }

        fun defaultCube(): MeshData {
            val vertices = floatArrayOf(
                // Front face
                -1f, 1f, 1f,
                -1f, -1f, 1f,
                1f, -1f, 1f,
                1f, 1f, 1f,
                // Back face
                -1f, 1f, -1f,
                -1f, -1f, -1f,
                1f, -1f, -1f,
                1f, 1f, -1f
            )

            val indices = shortArrayOf(
                0, 1, 2, 0, 2, 3,
                3, 2, 6, 3, 6, 7,
                7, 6, 5, 7, 5, 4,
                4, 5, 1, 4, 1, 0,
                4, 0, 3, 4, 3, 7,
                1, 5, 6, 1, 6, 2
            )

            return fromArrays(vertices, indices)
        }
    }
}
