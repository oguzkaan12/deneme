package com.example.meshviewer.io

import com.example.meshviewer.Mesh
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader

object ObjParser {
    fun parse(input: InputStream): Mesh {
        val vertices = mutableListOf<FloatArray>()
        val faces = mutableListOf<IntArray>()
        BufferedReader(InputStreamReader(input)).useLines { lines ->
            lines.forEach { line ->
                val trimmed = line.trim()
                if (trimmed.startsWith("v ")) {
                    val parts = trimmed.split(Regex("\\s+"))
                    if (parts.size >= 4) {
                        vertices.add(
                            floatArrayOf(
                                parts[1].toFloat(),
                                parts[2].toFloat(),
                                parts[3].toFloat()
                            )
                        )
                    }
                } else if (trimmed.startsWith("f ")) {
                    val parts = trimmed.split(Regex("\\s+"))
                    if (parts.size >= 4) {
                        val indices = parts.drop(1).mapNotNull { token ->
                            val idx = token.split("/").firstOrNull()?.toIntOrNull()
                            idx?.let { if (it < 0) vertices.size + it else it - 1 }
                        }
                        if (indices.size >= 3) {
                            for (i in 1 until indices.size - 1) {
                                faces.add(intArrayOf(indices[0], indices[i], indices[i + 1]))
                            }
                        }
                    }
                }
            }
        }

        val out = FloatArray(faces.size * 9)
        var outIndex = 0
        faces.forEach { face ->
            face.forEach { idx ->
                val v = vertices[idx]
                out[outIndex++] = v[0]
                out[outIndex++] = v[1]
                out[outIndex++] = v[2]
            }
        }
        return Mesh(out)
    }
}
