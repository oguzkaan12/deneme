package com.example.meshviewer

import android.content.Context
import android.opengl.GLSurfaceView
import android.util.AttributeSet
import android.view.MotionEvent
import com.example.meshviewer.gl.GLRenderer
import kotlin.math.abs
import kotlin.math.sqrt

class MeshSurfaceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : GLSurfaceView(context, attrs) {

    private val renderer = GLRenderer()
    private var previousX = 0f
    private var previousY = 0f
    private var previousDistance = 0f

    init {
        setEGLContextClientVersion(2)
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    fun updateMesh(mesh: Mesh) {
        queueEvent {
            renderer.setMesh(mesh)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.pointerCount) {
            1 -> handleRotation(event)
            2 -> handleZoom(event)
        }
        return true
    }

    private fun handleRotation(event: MotionEvent) {
        val x = event.x
        val y = event.y
        when (event.action) {
            MotionEvent.ACTION_MOVE -> {
                val dx = x - previousX
                val dy = y - previousY
                renderer.rotationY += dx * 0.5f
                renderer.rotationX += dy * 0.5f
            }
        }
        previousX = x
        previousY = y
    }

    private fun handleZoom(event: MotionEvent) {
        if (event.action == MotionEvent.ACTION_MOVE) {
            val dx = event.getX(0) - event.getX(1)
            val dy = event.getY(0) - event.getY(1)
            val distance = sqrt(dx * dx + dy * dy)
            if (previousDistance != 0f) {
                val scale = distance / previousDistance
                if (abs(scale - 1f) > 0.01f) {
                    renderer.distance = (renderer.distance / scale).coerceIn(1.2f, 10f)
                }
            }
            previousDistance = distance
        } else if (event.action == MotionEvent.ACTION_POINTER_UP) {
            previousDistance = 0f
        }
    }
}
