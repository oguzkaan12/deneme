package com.example.deneme

import android.content.ContentResolver
import android.net.Uri
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.widget.Button
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.io.IOException

class MainActivity : AppCompatActivity() {
    private lateinit var glSurfaceView: GLSurfaceView
    private lateinit var renderer: SimpleRenderer

    private val openDocument = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { handleSelectedUri(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        renderer = SimpleRenderer()
        glSurfaceView = GLSurfaceView(this).apply {
            setEGLContextClientVersion(2)
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }

        findViewById<FrameLayout>(R.id.gl_container).addView(glSurfaceView, 0)
        findViewById<Button>(R.id.button_open).setOnClickListener {
            openDocument.launch(arrayOf(\"*/*\"))
        }
    }

    override fun onResume() {
        super.onResume()
        glSurfaceView.onResume()
    }

    override fun onPause() {
        glSurfaceView.onPause()
        super.onPause()
    }

    private fun handleSelectedUri(uri: Uri) {
        val fileName = queryDisplayName(contentResolver, uri)
        val extension = fileName?.substringAfterLast('.', \"\")?.lowercase()

        when (extension) {
            \"step\", \"stp\" -> {
                Toast.makeText(this, getString(R.string.step_not_supported), Toast.LENGTH_LONG).show()
            }
            \"obj\" -> {
                loadObj(uri)
            }
            else -> {
                Toast.makeText(this, getString(R.string.model_load_failed), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadObj(uri: Uri) {
        Thread {
            try {
                val mesh = contentResolver.openInputStream(uri)?.use { input ->
                    ObjParser().parse(input)
                } ?: throw IOException(\"Unable to open file.\")

                glSurfaceView.queueEvent { renderer.setMesh(mesh) }
                runOnUiThread {
                    Toast.makeText(this, getString(R.string.model_loaded), Toast.LENGTH_SHORT).show()
                }
            } catch (exception: Exception) {
                runOnUiThread {
                    Toast.makeText(this, getString(R.string.model_load_failed), Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun queryDisplayName(contentResolver: ContentResolver, uri: Uri): String? {
        val projection = arrayOf(android.provider.OpenableColumns.DISPLAY_NAME)
        contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex >= 0) {
                return cursor.getString(nameIndex)
            }
        }
        return null
    }
}
