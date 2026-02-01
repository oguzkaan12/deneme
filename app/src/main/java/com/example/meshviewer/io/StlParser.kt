package com.example.meshviewer.io

import com.example.meshviewer.Mesh
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader

object StlParser {
    fun parseAscii(input: InputStream): Mesh {
        val vertices = mutableListOf<Float>()
        BufferedReader(InputStreamReader(input)).useLines { lines ->
            lines.forEach { line ->
                val trimmed = line.trim()
                if (trimmed.startsWith("vertex ")) {
                    val parts = trimmed.split(Regex("\\s+"))
                    if (parts.size >= 4) {
                        vertices.add(parts[1].toFloat())
                        vertices.add(parts[2].toFloat())
                        vertices.add(parts[3].toFloat())
                    }
                }
            }
        }
        return Mesh(vertices.toFloatArray())
    }
}
