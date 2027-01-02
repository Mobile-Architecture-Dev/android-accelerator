package com.androidaccelerator.p20.ch01

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.time.measureTimedValue

@RunWith(AndroidJUnit4::class)
class RealLibrariesTest {

    private fun runTestOnPhone(block: suspend () -> Unit) = runBlocking { block() }

    private fun sign(vararg lines: String, size: Float = 64f): Bitmap {
        val bitmap = Bitmap.createBitmap(1000, 160 + lines.size * 110, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap).apply { drawColor(Color.WHITE) }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = size }
        lines.forEachIndexed { i, line -> canvas.drawText(line, 60f, 120f + i * 110, paint) }
        return bitmap
    }

    @Test fun reads_a_sign() = runTestOnPhone {
        SignReader().use { reader ->
            repeat(3) {
                val (lines, time) = measureTimedValue { reader.read(sign("Museum closed", "Opens at 10:30")) }
                Log.i("P20", "sign: $lines in $time")
                assertEquals(listOf("Museum closed", "Opens at 10:30"), lines)
            }
        }
    }

    @Test fun tiny_letters_are_the_limit() = runTestOnPhone {
        SignReader().use { reader ->
            for (size in listOf(40f, 24f, 16f, 12f, 8f)) {
                Log.i("P20", "size $size: ${reader.read(sign("Museum closed", "Opens at 10:30", size = size))}")
            }
        }
    }

    @Test fun says_whether_gemini_nano_is_here() = runTestOnPhone {
        val state = runCatching { PocketModel().use { it.state() } }
        Log.i("P20", "Gemini Nano: $state")
    }
}
