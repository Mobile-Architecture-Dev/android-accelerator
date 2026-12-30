package com.androidaccelerator.p12.ch04

import android.Manifest.permission.RECORD_AUDIO
import android.content.Context
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.core.content.ContextCompat
import java.io.File

fun videoUseCase(): VideoCapture<Recorder> = VideoCapture.withOutput(
    Recorder.Builder()
        .setQualitySelector(
            QualitySelector.from(Quality.FHD, FallbackStrategy.lowerQualityOrHigherThan(Quality.FHD)),
        )
        .build(),
)

/** Keep the result. stop() ends the film, and Finalize says how it went. */
@RequiresPermission(RECORD_AUDIO)
fun VideoCapture<Recorder>.record(context: Context, file: File, onDone: (Boolean) -> Unit): Recording =
    output.prepareRecording(context, FileOutputOptions.Builder(file).build())
        .withAudioEnabled()
        .start(ContextCompat.getMainExecutor(context)) { event ->
            if (event is VideoRecordEvent.Finalize) {
                if (event.hasError()) Log.w("Video", "error ${event.error}", event.cause)
                onDone(!event.hasError())
            }
        }
