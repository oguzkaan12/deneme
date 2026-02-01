package com.example.deneme

import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader

class ObjParser {
    fun parse(inputStream: InputStream): MeshData {
        val vertices = mutableListOf<FloatArray>()
        val indices = mutableListOf<Short>()

        BufferedReader(InputStreamReader(inputStream)).useLines { lines ->
            lines.forEach { line ->
                val trimmed = line.trim()
                when {
                    trimmed.startsWith("v ") -> {
                        val parts = trimmed.split(Regex("\\s+")).drop(1)
                        if (parts.size >= 3) {
                            vertices.add(
                                floatArrayOf(
                                    parts[0].toFloat(),
                                    parts[1].toFloat(),
                                    parts[2].toFloat()
                                )
                            )
                        }
                    }
                    trimmed.startsWith("f ") -> {
                        val parts = trimmed.split(Regex("\\s+")).drop(1)
                        if (parts.size >= 3) {
                            val faceIndices = parts.mapNotNull { part ->
                                val indexString = part.split("/").firstOrNull() ?: return@mapNotNull null
                                val index = indexString.toIntOrNull() ?: return@mapNotNull null
                                resolveIndex(index, vertices.size)
                            }
                            if (faceIndices.size >= 3) {
                                for (i in 1 until faceIndices.size - 1) {
                                    indices.add(faceIndices[0])
                                    indices.add(faceIndices[i])
                                    indices.add(faceIndices[i + 1])
                                }
                            }
                        }
                    }
                }
            }
        }

        require(vertices.isNotEmpty()) { "No vertices found in OBJ file." }
        require(indices.isNotEmpty()) { "No faces found in OBJ file." }
        require(indices.size <= Short.MAX_VALUE) { "OBJ too large for 16-bit indices." }

        val vertexArray = FloatArray(vertices.size * 3)
        vertices.forEachIndexed { index, vertex ->
            val base = index * 3
            vertexArray[base] = vertex[0]
            vertexArray[base + 1] = vertex[1]
            vertexArray[base + 2] = vertex[2]
        }

        val indexArray = ShortArray(indices.size)
        indices.forEachIndexed { index, value ->
            indexArray[index] = value
        }

        return MeshData.fromArrays(vertexArray, indexArray)
    }

    private fun resolveIndex(index: Int, vertexCount: Int): Short {
        val resolved = if (index < 0) {
            vertexCount + index
        } else {
            index - 1
        }
        require(resolved >= 0) { "Invalid vertex index in OBJ." }
        return resolved.toShort()
    }
}
