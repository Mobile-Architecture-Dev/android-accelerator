package com.androidaccelerator.p03.ch03

import android.content.Intent
import android.os.Binder
import android.os.DeadObjectException
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Parcel
import android.os.Process
import android.os.SharedMemory
import android.os.TransactionTooLargeException
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit.SECONDS
import kotlin.system.measureTimeMillis
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BinderClaimsTest {
    @Test fun the_other_side_is_a_different_process_with_its_own_singletons(): Unit = remote { probe ->
        assertNotEquals(Process.myPid(), probe.pid())
        assertEquals(Process.myPid(), probe.callingPid()); assertEquals(Process.myUid(), probe.callingUid())
        Singleton.counter = 100
        assertTrue(probe.counter() < 100)
        assertEquals(1, probe.applicationsCreated())             // created there, too
        assertEquals(1, Singleton.applications)                  // and here
    }

    @Test fun aidl_methods_run_on_binder_threads(): Unit = remote { probe ->
        val names = (1..20).map { probe.thread() }.toSet()
        say("remote threads: $names"); assertTrue(names.all { it.startsWith("binder:") })
    }

    @Test fun in_the_same_process_its_a_normal_call_on_the_same_thread(): Unit = bound(LocalProbeService::class.java) { binder ->
        val probe = IProbe.Stub.asInterface(binder)
        assertTrue(probe is IProbe.Stub)
        assertEquals(Thread.currentThread().name, probe.thread())
        assertEquals(3_000_000, probe.size(ByteArray(3_000_000)))      // no Parcel, no limit
    }

    @Test fun how_many_calls_run_at_the_same_time(): Unit = remote { probe ->
        val pool = Executors.newFixedThreadPool(64)
        fun time(calls: Int) = measureTimeMillis { (1..calls).map { pool.submit { probe.sleep(500) } }.forEach { it.get() } }
        time(64)                                                        // warm up: the pool grows on demand
        val result = listOf(1, 14, 15, 16, 17, 18, 32).associateWith(::time)
        say("time for n parallel calls of 500 ms: $result"); pool.shutdown()
    }

    @Test fun the_largest_parcel(): Unit = remote { probe ->
        fun works(size: Int) = try { probe.size(ByteArray(size)); true } catch (e: Exception) { false }
        var ok = 500_000; var bad = 1_100_000
        while (bad - ok > 100) { val mid = (ok + bad) / 2; if (works(mid)) ok = mid else bad = mid }
        say("largest request: $ok bytes, page size ${android.system.Os.sysconf(android.system.OsConstants._SC_PAGESIZE)}")
        assertTrue(ok in 900_000..1_048_576)
        assertThrows(TransactionTooLargeException::class.java) { probe.size(ByteArray(2_000_000)) }
            .also { say("2 MB: $it") }
        val reply = runCatching { probe.make(2_000_000) }.exceptionOrNull(); say("2 MB reply: $reply"); assertNotNull(reply)
        assertEquals(10, probe.size(ByteArray(10)))                    // the connection survives
    }

    @Test fun the_buffer_is_shared_by_all_calls_that_are_running(): Unit = remote { probe ->
        // 6 calls with 300 KB each. Alone, each one is fine.
        assertEquals(300_000, probe.size(ByteArray(300_000)))
        val pool = Executors.newFixedThreadPool(6)
        val errors = (1..6).map { pool.submit<Throwable?> { runCatching { probe.keep(ByteArray(300_000), 500) }.exceptionOrNull() } }.mapNotNull { it.get() }
        say("6 x 300 KB at the same time: ${errors.size} failed: ${errors.firstOrNull()}"); assertTrue(errors.isNotEmpty())
        val small = (1..12).map { pool.submit<Throwable?> { runCatching { probe.keep(ByteArray(190_000), 500) }.exceptionOrNull() } }.mapNotNull { it.get() }
        say("190 KB, 6 at a time: ${small.size} failed: ${small.firstOrNull()}"); pool.shutdown()
    }

    @Test fun shared_memory_has_no_such_limit(): Unit = remote { probe ->
        SharedMemory.create("cakes", 20_000_000).use { assertEquals(20_000_000, probe.sizeOf(it)) }
    }

    @Test fun some_exceptions_travel_and_some_dont(): Unit = remote { probe ->
        assertEquals("closed on Mondays", assertThrows(IllegalStateException::class.java) { probe.fail(0) }.message)
        assertThrows(SecurityException::class.java) { probe.fail(1) }
        val other = runCatching { probe.fail(2) }.exceptionOrNull()
        say("ArithmeticException arrives as: $other")
        assertNull(other)
        assertEquals(7, probe.stockOf("plum")); assertEquals(0, probe.stockOf("dragon"))   // 0, and no exception!
        assertTrue(probe.pid() > 0); say("service still alive")
    }

    @Test fun oneway_doesnt_wait_but_keeps_the_order(): Unit = remote { probe ->
        probe.notes()
        val sent = measureTimeMillis { repeat(10) { probe.note(it, 50) } }
        say("10 oneway calls of 50 ms sent in $sent ms"); assertTrue(sent < 300)
        Thread.sleep(1_000)
        assertEquals((0..9).toList(), probe.notes().toList())
    }

    @Test fun death_is_reported(): Unit = remote { probe ->
        val died = CompletableFuture<String>()
        probe.asBinder().linkToDeath({ died.complete(Thread.currentThread().name) }, 0)
        probe.die()
        say("binderDied on thread ${died.get(5, SECONDS)}")
        assertThrows(DeadObjectException::class.java) { probe.pid() }
    }

    @Test fun messenger_uses_one_looper_thread(): Unit = bound(LoopService::class.java) { binder ->
        val answer = CompletableFuture<String>()
        val reply = Messenger(object : Handler(Looper.getMainLooper()) {
            override fun handleMessage(msg: Message) { answer.complete(msg.data.getString("thread")!! + " -> " + Thread.currentThread().name) }
        })
        Messenger(binder).send(Message.obtain(null, 1).apply { replyTo = reply })
        assertEquals("orders -> main", answer.get(5, SECONDS))
    }

    @Test fun a_callback_arrives_on_a_binder_thread(): Unit = bound(BakeryService::class.java) { binder ->
        val thread = CompletableFuture<String>()
        IBakery.Stub.asInterface(binder).orderLater("plum", object : IBakeryCallback.Stub() {
            override fun onReady(cake: String) { thread.complete(Thread.currentThread().name) }
        })
        say("callback on ${thread.get(5, SECONDS)}"); assertTrue(thread.get().startsWith("binder:"))
        val main = CompletableFuture<Boolean>()
        IBakery.Stub.asInterface(binder).orderLater("plum", MainThreadCallback { main.complete(Looper.getMainLooper().isCurrentThread) })
        assertTrue(main.get(5, SECONDS))
    }

    @Test fun the_cart_loses_orders() {
        fun lost(service: Class<out android.app.Service>) = bound(service) { binder ->
            val bakery = IBakery.Stub.asInterface(binder); val start = bakery.order("x", 0); val pool = Executors.newFixedThreadPool(8)
            (1..8).map { pool.submit { repeat(5_000) { bakery.order("plum", 1) } } }.forEach { it.get() }; pool.shutdown()
            40_000 - (bakery.order("x", 0) - start)
        }
        say("buggy cart lost ${lost(com.androidaccelerator.p03.ch03.buggy.CartService::class.java)} of 40000")
        assertEquals(0, lost(com.androidaccelerator.p03.ch03.fixed.CartService::class.java))
    }

    @Test fun parcelable_vs_serializable() {
        val toppings = List(10) { "topping $it" }
        val a = Cake("plum", 3, toppings); val b = SerializableCake("plum", 3, toppings); var sizeA = 0; var sizeB = 0
        fun parcel() { val p = Parcel.obtain(); p.writeParcelable(a, 0); sizeA = p.dataSize(); p.setDataPosition(0)
            assertEquals(a, p.readParcelable(Cake::class.java.classLoader, Cake::class.java)); p.recycle() }
        fun serial() { val out = ByteArrayOutputStream(); ObjectOutputStream(out).use { it.writeObject(b) }; sizeB = out.size()
            assertEquals(b, ObjectInputStream(ByteArrayInputStream(out.toByteArray())).readObject()) }
        repeat(2_000) { parcel(); serial() }
        val rounds = (1..7).map { fun t(f: () -> Unit): Long { val s = System.nanoTime(); repeat(2_000) { f() }; return (System.nanoTime() - s) / 2_000 }; t(::parcel) to t(::serial) }
        say("parcelable ${rounds.map { it.first }.sorted()[3]} ns, $sizeA bytes; serializable ${rounds.map { it.second }.sorted()[3]} ns, $sizeB bytes")
    }

    @Test fun the_price_of_a_call(): Unit = remote { probe ->
        bound(LocalProbeService::class.java) { b ->
            val local = IProbe.Stub.asInterface(b)
            fun t(p: IProbe): Double { repeat(3_000) { p.callingUid() }; val s = System.nanoTime(); repeat(5_000) { p.callingUid() }; return (System.nanoTime() - s) / 5_000 / 1_000.0 }
            say("remote call ${t(probe)} us, local call ${t(local)} us")
        }
    }

    @Test fun a_big_saved_state_kills_the_app_when_the_user_leaves(): Unit {
        if (android.os.Build.VERSION.SDK_INT < 30) return                      // ApplicationExitInfo
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        val manager = context.getSystemService(android.app.ActivityManager::class.java)
        fun exits() = manager.getHistoricalProcessExitReasons(null, 0, 20).filter { it.processName.endsWith(":photo") && it.reason == android.app.ApplicationExitInfo.REASON_CRASH }
        val before = exits().size
        automation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_HOME); Thread.sleep(500)
        context.startActivity(Intent(context, com.androidaccelerator.p03.ch03.buggy.PhotoActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        Thread.sleep(2_000); assertEquals(before, exits().size)                // on the screen: all fine
        automation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_HOME)
        Thread.sleep(3_000); say("exits after leaving: ${exits().map { it.description }}"); assertEquals(before + 1, exits().size)
    }

    @Test fun a_big_intent_fails_right_away() {
        val e = assertThrows(RuntimeException::class.java) {
            context.startService(Intent(context, BakeryService::class.java).putExtra("photo", ByteArray(2_000_000)))
        }
        say("big intent: $e, cause ${e.cause}")
    }
}
