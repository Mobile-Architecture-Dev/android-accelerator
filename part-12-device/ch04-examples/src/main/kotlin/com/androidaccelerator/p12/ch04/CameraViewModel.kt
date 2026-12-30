package com.androidaccelerator.p12.ch04

import android.app.Application
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.core.SessionConfig
import androidx.camera.core.SurfaceRequest
import androidx.camera.core.takePicture
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LifecycleOwner
import java.io.File
import java.util.concurrent.Executors
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CameraViewModel(application: Application) : AndroidViewModel(application) {
    private val _surface = MutableStateFlow<SurfaceRequest?>(null)
    /** The camera says: "I need something to draw on." The screen gives it. */
    val surface: StateFlow<SurfaceRequest?> = _surface.asStateFlow()

    private val _ticket = MutableStateFlow<String?>(null)
    val ticket: StateFlow<String?> = _ticket.asStateFlow()

    private val analysisThread = Executors.newSingleThreadExecutor()
    private val reader = TicketAnalyzer { _ticket.value = it }

    private val preview = Preview.Builder().build().apply {
        setSurfaceProvider { request -> _surface.value = request }
    }
    private val capture = ImageCapture.Builder()
        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
        .build()
    private val analysis = ImageAnalysis.Builder()
        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST) // 👈 old pictures are worthless
        .build()
        .apply { setAnalyzer(analysisThread, reader) }

    /** Runs as long as the screen is there. The lifecycle opens and closes the camera. */
    suspend fun run(owner: LifecycleOwner) {
        val provider = ProcessCameraProvider.awaitInstance(getApplication())
        val session = SessionConfig.Builder(listOf(preview, capture, analysis)).build()
        provider.bindToLifecycle(owner, CameraSelector.DEFAULT_BACK_CAMERA, session)
        try { awaitCancellation() } finally { provider.unbind(session) }
    }

    /** Suspends until the file is written. */
    suspend fun takePicture(folder: File): File {
        val file = File.createTempFile("photo", ".jpg", folder)
        capture.takePicture(ImageCapture.OutputFileOptions.Builder(file).build())
        return file
    }

    override fun onCleared() {
        reader.close()
        analysisThread.shutdown()
    }
}
