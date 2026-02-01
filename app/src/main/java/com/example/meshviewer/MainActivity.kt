package com.example.meshviewer

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.meshviewer.io.ObjParser
import com.example.meshviewer.io.StlParser
import java.io.InputStream
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    private lateinit var meshView: MeshSurfaceView

    private val openDocument = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { loadMesh(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        meshView = findViewById(R.id.meshView)

        findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(
            R.id.openFileFab
        ).setOnClickListener {
            openDocument.launch(arrayOf("application/octet-stream", "model/*", "*/*"))
        }
    }

    private fun loadMesh(uri: Uri) {
        thread {
            try {
                contentResolver.openInputStream(uri)?.use { input ->
                    val mesh = when (uri.lastPathSegment?.lowercase()) {
                        null -> null
                        else -> parseByExtension(uri, input)
                    }
                    if (mesh != null) {
                        val normalized = MeshUtils.normalize(mesh)
                        runOnUiThread {
                            meshView.updateMesh(normalized)
                        }
                    } else {
                        showToast(R.string.unsupported_file)
                    }
                } ?: showToast(R.string.load_failed)
            } catch (ex: Exception) {
                showToast(R.string.load_failed)
            }
        }
    }

    private fun parseByExtension(uri: Uri, input: InputStream): Mesh? {
        val name = uri.lastPathSegment?.lowercase() ?: return null
        return when {
            name.endsWith(".obj") -> ObjParser.parse(input)
            name.endsWith(".stl") -> StlParser.parseAscii(input)
            else -> null
        }
    }

    private fun showToast(messageRes: Int) {
        runOnUiThread {
            Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show()
        }
    }
}
