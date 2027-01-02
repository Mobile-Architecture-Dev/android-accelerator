package com.androidaccelerator.p20.ch01

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

/** ML Kit's text recognition. The model is inside the app, so it works without a network. */
class SignReader : AutoCloseable {
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    suspend fun read(photo: Bitmap, rotationDegrees: Int = 0): List<String> {
        val result = recognizer.process(InputImage.fromBitmap(photo, rotationDegrees)).await()
        return result.textBlocks.flatMap { block -> block.lines.map { it.text } }
    }

    override fun close() = recognizer.close()
}
