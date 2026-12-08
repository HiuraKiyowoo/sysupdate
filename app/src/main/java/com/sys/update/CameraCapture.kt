package com.sys.update

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import java.io.File

/**
 * Headless photo capture: ImageCapture is bound alone to a synthetic
 * LifecycleOwner, no preview surface required. Everything that touches
 * the lifecycle runs on the main thread - LifecycleRegistry enforces it.
 */
class CameraCapture(private val ctx: Context) {

    private val owner = object : LifecycleOwner {
        val registry = LifecycleRegistry(this)
        override val lifecycle: Lifecycle get() = registry
    }

    fun capture(lens: Int, cb: (File?) -> Unit) {
        val main = ContextCompat.getMainExecutor(ctx)
        main.execute {
            try {
                owner.registry.currentState = Lifecycle.State.RESUMED
                val future = ProcessCameraProvider.getInstance(ctx)
                future.addListener({
                    try {
                        val provider = future.get()
                        val capture = ImageCapture.Builder()
                            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                            .build()
                        provider.unbindAll()
                        val selector = CameraSelector.Builder().requireLensFacing(lens).build()
                        provider.bindToLifecycle(owner, selector, capture)
                        val file = File(ctx.cacheDir, "cam_${System.currentTimeMillis()}.jpg")
                        val opts = ImageCapture.OutputFileOptions.Builder(file).build()
                        capture.takePicture(opts, main,
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(out: ImageCapture.OutputFileResults) {
                                    cb(file)
                                }

                                override fun onError(e: ImageCaptureException) {
                                    cb(null)
                                }
                            })
                    } catch (_: Throwable) {
                        cb(null)
                    }
                }, main)
            } catch (_: Throwable) {
                cb(null)
            }
        }
    }
}
