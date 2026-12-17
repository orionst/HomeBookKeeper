package com.orionst.homebookkeeper.feature.photos.presentation

import android.content.Context
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner

internal class CameraPreviewSession(private val context: Context, lens: Int) : AutoCloseable {
    private val executor = ContextCompat.getMainExecutor(context)
    private val selector = CameraSelector.Builder().requireLensFacing(lens).build()
    private val preview = Preview.Builder().build()
    val imageCapture =
        ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
    private var provider: ProcessCameraProvider? = null
    private var closed = false

    fun attach(surface: Preview.SurfaceProvider) {
        preview.setSurfaceProvider(surface)
    }

    fun bind(owner: LifecycleOwner, onReady: () -> Unit, onError: (Throwable) -> Unit) {
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener(
            {
                if (!closed) {
                    try {
                        val camera = future.get()
                        camera.bindToLifecycle(owner, selector, preview, imageCapture)
                        provider = camera
                        onReady()
                    } catch (error: Exception) {
                        Log.e("CameraPreviewSession", "Camera binding failed", error)
                        onError(error)
                    }
                }
            },
            executor,
        )
    }

    override fun close() {
        closed = true
        provider?.unbind(preview, imageCapture)
        preview.setSurfaceProvider(null)
    }
}
