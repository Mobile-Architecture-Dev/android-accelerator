package com.androidaccelerator.p03.ch05

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.Log
import android.view.View
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.lang.ref.WeakReference
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArtClaimsTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private fun say(text: String) { Log.i("CLAIM", text) }

    @Test fun it_is_art_and_not_dalvik() {
        say("vm ${System.getProperty("java.vm.name")} ${System.getProperty("java.vm.version")}, max heap ${Runtime.getRuntime().maxMemory() / 1048576} MB")
        assertTrue(System.getProperty("java.vm.version")!!.first() >= '2')
    }

    @Test fun every_dex_file_has_at_most_64k_methods() {
        val files = dexFiles(File(context.applicationInfo.sourceDir)); files.forEach { say("$it") }
        assertTrue(files.isNotEmpty()); assertTrue(files.values.all { it.methods <= 65_536 })
    }

    private fun draw(view: View, frames: Int): GcStats {
        view.layout(0, 0, 1000, 400)
        val canvas = Canvas(Bitmap.createBitmap(1000, 400, Bitmap.Config.ARGB_8888))
        return gcDuring { repeat(frames) { view.draw(canvas) } }
    }

    @Test fun allocating_in_onDraw_makes_garbage() = instrumentation.runOnMainSync {
        val beats = List(250) { 60 + it % 40 }
        val bad = draw(com.androidaccelerator.p03.ch05.buggy.HeartRateView(context).apply { this.beats = beats }, 3_600)
        val good = draw(com.androidaccelerator.p03.ch05.fixed.HeartRateView(context).apply { this.beats = beats.toIntArray() }, 3_600)
        say("3600 frames, buggy: $bad"); say("3600 frames, fixed: $good")
        assertTrue(bad.allocatedKb > good.allocatedKb * 20)
    }

    @Test fun a_lot_of_short_lived_garbage() {
        val stats = gcDuring { repeat(1_000_000) { sink = "beat number $it" } }
        say("1,000,000 short strings: $stats"); assertTrue(stats.collections > 0)
    }
    @Volatile private var sink: Any = ""

    @Test fun system_gc_works_but_costs() {
        val weak = WeakReference(ByteArray(1_000_000))
        val times = List(5) { val t = System.nanoTime(); Runtime.getRuntime().gc(); (System.nanoTime() - t) / 1000 }
        say("Runtime.gc(): $times us, object gone: ${weak.get() == null}")
        val before = gcStats(); System.gc(); say("System.gc() alone: ${gcStats() - before}")
    }

    @Test fun reflection_costs() {
        fun first(work: () -> Any): Long { val t = System.nanoTime(); work(); return (System.nanoTime() - t) / 1000 }
        val a = first(::direct); val b = first(::withJavaReflection); val c = first(::withKotlinReflection); val d = first(::propertyNames)
        say("first call: direct $a us, java reflection $b us, kotlin reflection $c us, then memberProperties $d us")
        fun many(work: () -> Any): Long { repeat(20_000) { work() }; val t = System.nanoTime(); repeat(20_000) { work() }; return (System.nanoTime() - t) / 20_000 }
        say("warm: direct ${many(::direct)} ns, java ${many(::withJavaReflection)} ns, kotlin ${many(::withKotlinReflection)} ns")
        assertEquals(direct(), withKotlinReflection()); assertTrue(c > b)
    }

    @Test fun same_class_other_loader_is_another_class() {
        val twin = cakeFromAnotherLoader(context.applicationInfo.sourceDir)
        assertEquals(Cake::class.java.name, twin.name); assertNotSame(Cake::class.java, twin)
        val cake = twin.getConstructor(String::class.java, Int::class.java).newInstance("plum", 2)
        val error = assertThrows(ClassCastException::class.java) { cake as Cake }; say("${error.message}")
        say("mine: ${Cake::class.java.classLoader!!.javaClass.simpleName}, parent ${Cake::class.java.classLoader!!.parent.javaClass.simpleName}")
    }
}
