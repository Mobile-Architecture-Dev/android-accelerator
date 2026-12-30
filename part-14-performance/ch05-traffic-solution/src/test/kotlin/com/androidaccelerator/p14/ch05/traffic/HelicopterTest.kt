package com.androidaccelerator.p14.ch05.traffic

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertContains
import kotlin.test.assertNull

/** The dumps in `resources` are real. They come from the ANRs of the playground app, on an emulator with Android 17. */
class HelicopterTest {
    private val helicopter: TrafficHelicopter = Helicopter()
    private val ours = "com.androidaccelerator"
    private fun dump(name: String) = javaClass.getResource("/$name.txt")!!.readText()
    private fun diagnose(name: String) = helicopter.diagnose(helicopter.look(dump(name)), ours)

    @Test fun `all cars, not only main`() {
        val cars = helicopter.look(dump("lock"))
        assertTrue(cars.size > 10, "only ${cars.size}")
        assertEquals("Blocked", cars.first { it.name == "main" }.state)
        assertEquals("Sleeping", cars.first { it.name == "sync-worker" }.state)
    }

    @Test fun `who wants the lock, and who has it`() {
        val cars = helicopter.look(dump("lock"))
        val main = cars.first { it.name == "main" }
        val worker = cars.first { it.name == "sync-worker" }
        assertEquals(worker.tid, main.waitsFor!!.heldBy)
        assertContains(worker.holds, main.waitsFor.lock)
    }

    @Test fun `main is innocent, the worker sleeps with the key in its pocket`() {
        val it = diagnose("lock")
        assertEquals(Cause.LOCK, it.cause)
        assertEquals(listOf("main", "sync-worker"), it.road)
        assertContains(it.where!!, "Database.uploadEverything")
    }

    @Test fun `two cars in a narrow street`() {
        val it = diagnose("deadlock")
        assertEquals(Cause.DEADLOCK, it.cause)
        assertEquals(listOf("main", "payout", "main"), it.road)
    }

    @Test fun `parked in the middle of the road`() {
        val it = diagnose("sleep")
        assertEquals(Cause.SLEEPING, it.cause)
        assertContains(it.where!!, "AnrActivity.freeze")
    }

    @Test fun `driving in circles`() = assertEquals(Cause.BUSY, diagnose("busy").cause)

    @Test fun `too late, the jam is gone`() {
        val main = Car("main", 1, "Native", listOf("android.os.MessageQueue.nativePollOnce(Native method)", "android.os.Looper.loop(Looper.java:387)"))
        val it = helicopter.diagnose(listOf(main), ours)
        assertEquals(Cause.ALREADY_IDLE, it.cause); assertNull(it.where)
    }

    @Test fun `waiting for another process, or for the disk`() {
        fun cause(vararg frames: String) = helicopter.diagnose(listOf(Car("main", 1, "Native", frames.toList() + "$ours.Shop.open(Shop.kt:9)")), ours).cause
        assertEquals(Cause.OTHER_PROCESS, cause("android.os.BinderProxy.transactNative(Native method)", "android.os.BinderProxy.transact(BinderProxy.java:655)"))
        assertEquals(Cause.DISK, cause("libcore.io.Linux.fdatasync(Native method)", "java.io.FileDescriptor.sync(Native method)"))
    }

    @Test fun `a chain of three`() {
        val cars = listOf(
            Car("main", 1, "Blocked", listOf("$ours.A.a(A.kt:1)"), Wanted("0x1", 2)),
            Car("db", 2, "Blocked", listOf("$ours.B.b(B.kt:2)"), Wanted("0x2", 3), setOf("0x1")),
            Car("net", 3, "Native", listOf("java.net.SocketInputStream.read(Native method)", "$ours.C.c(C.kt:3)"), null, setOf("0x2")),
        )
        assertEquals(Diagnosis(Cause.LOCK, listOf("main", "db", "net"), "$ours.C.c(C.kt:3)"), helicopter.diagnose(cars, ours))
    }
}
