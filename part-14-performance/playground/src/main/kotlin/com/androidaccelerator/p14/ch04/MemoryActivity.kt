package com.androidaccelerator.p14.ch04

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.os.Debug
import android.util.Log
import android.widget.TextView
import java.io.File
import java.nio.ByteBuffer

/** `--es do leak --es how listener` or `--es do count`. */
class MemoryActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply { text = "Memory" })
        when (intent.getStringExtra("do")) {
            "leak" -> startActivity(Intent(this, LeakyActivity::class.java).putExtras(intent))
            "count" -> count()
        }
    }

    private fun count() {
        log("at the start")
        val arrays = List(20) { ByteArray(1_000_000) { it.toByte() } }
        log("20 MB in arrays")
        val photo = Bitmap.createBitmap(2_500, 2_000, Bitmap.Config.ARGB_8888).apply { eraseColor(0xff00ff00.toInt()) }
        log("a bitmap of ${photo.allocationByteCount / 1_000_000} MB")
        val native = ByteBuffer.allocateDirect(20_000_000).also { for (i in 0 until 20_000_000 step 1024) it.put(i, 1) }
        log("a buffer of 20 MB")
        check(arrays.size + native.capacity() > 0)
    }

    private fun log(what: String) = Log.i("Memory", "$what: ${memoryNow()}")
}

/** In MB. What Android vitals measures is the last one. */
data class MemoryNow(val javaHeap: Int, val nativeHeap: Int, val graphics: Int, val pss: Int, val rss: Int, val anonAndSwap: Int)

fun memoryNow(): MemoryNow {
    val info = Debug.MemoryInfo().also { Debug.getMemoryInfo(it) }
    fun stat(name: String) = info.getMemoryStat("summary.$name").toInt() / 1024
    val status = File("/proc/self/status").readLines()
    fun kb(name: String) = status.first { it.startsWith("$name:") }.filter { it.isDigit() }.toInt()
    return MemoryNow(
        javaHeap = stat("java-heap"), nativeHeap = stat("native-heap"), graphics = stat("graphics"),
        pss = stat("total-pss"), rss = kb("VmRSS") / 1024, anonAndSwap = (kb("RssAnon") + kb("VmSwap")) / 1024,
    )
}
