package com.androidaccelerator.p10.ch09.pictures

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.os.Debug
import android.util.Log
import androidx.activity.ComponentActivity
import java.io.File
import kotlin.concurrent.thread
import kotlin.time.measureTimedValue

/** What does one 12-megapixel photo cost? adb logcat -s PICTURES */
class MeasureActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        thread { measure(File(cacheDir, "photo.jpg").also(::paint)) }
    }

    private fun measure(photo: File) {
        Log.i("PICTURES", "file: ${photo.length() / 1024} KB")
        report("ARGB_8888", photo) { }
        report("RGB_565", photo) { inPreferredConfig = Bitmap.Config.RGB_565 }
        report("HARDWARE", photo) { inPreferredConfig = Bitmap.Config.HARDWARE }
        report("RGBA_F16", photo) { inPreferredConfig = Bitmap.Config.RGBA_F16 }
        report("sample 4", photo) { inSampleSize = 4 }
        report("sample 16", photo) { inSampleSize = 16 }
        val reused = BitmapFactory.decodeFile(photo.path, BitmapFactory.Options().apply { inMutable = true })
        report("inBitmap", photo) { inMutable = true; inBitmap = reused }
    }

    private fun report(name: String, photo: File, options: BitmapFactory.Options.() -> Unit) {
        val before = Debug.getNativeHeapAllocatedSize()
        val (bitmap, time) = measureTimedValue { BitmapFactory.decodeFile(photo.path, BitmapFactory.Options().apply(options))!! }
        val heap = (Debug.getNativeHeapAllocatedSize() - before) / 1024
        Log.i("PICTURES", "$name: ${bitmap.width}x${bitmap.height}, ${bitmap.allocationByteCount} bytes, native heap +$heap KB, $time")
    }

    private fun paint(file: File) {
        val bitmap = Bitmap.createBitmap(4000, 3000, Bitmap.Config.ARGB_8888); val canvas = Canvas(bitmap); val paint = Paint()
        repeat(4_000) { paint.color = Color.HSVToColor(floatArrayOf(it % 360f, .6f, .9f)); canvas.drawCircle(it * 37 % 4000f, it * 91 % 3000f, 20f + it % 90, paint) }
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        bitmap.recycle()
    }
}
