package com.androidaccelerator.p03.ch03.printer

import android.os.Process
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.androidaccelerator.p03.ch03.printer.PrintResult.Printed
import com.androidaccelerator.p03.ch03.printer.PrintResult.PrinterGone
import com.androidaccelerator.p03.ch03.printer.PrintResult.TooLarge
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit.SECONDS
import kotlin.random.Random
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PrinterTest {
    private val ready = Semaphore(0)
    private val client = PrinterClient(InstrumentationRegistry.getInstrumentation().targetContext)
    private fun awaitPrinter() = assertTrue("The printer didn't connect", ready.tryAcquire(10, SECONDS))

    @Before fun connect() { client.connect { ready.release() }; awaitPrinter() }
    @After fun disconnect() = client.disconnect()

    @Test fun step1_the_printer_lives_in_another_process() {
        assertNotEquals(Process.myPid(), client.printerPid())
    }

    @Test fun step2_a_small_photo_is_printed() {
        val photo = Random.nextBytes(50_000)
        assertEquals(Printed(checksum(photo)), client.print(photo))
    }

    @Test fun step2_a_2_MB_photo_is_too_large_but_nobody_crashes() {
        assertEquals(TooLarge, client.print(ByteArray(2 * 1024 * 1024)))
        assertEquals(Printed(checksum(ByteArray(10))), client.print(ByteArray(10)))
    }

    @Test fun step3_a_20_MB_photo_takes_the_other_way() {
        val photo = Random.nextBytes(20 * 1024 * 1024)
        assertEquals(Printed(checksum(photo)), client.printBig(photo))
    }

    @Test fun step4_the_printer_burns_down_and_comes_back() {
        val before = client.printerPid()
        client.catchFire()
        Thread.sleep(200)
        assertTrue(client.print(ByteArray(10)).let { it == PrinterGone || it is Printed })
        awaitPrinter()
        assertNotEquals(before, client.printerPid())
        assertEquals(Printed(checksum(ByteArray(10))), client.print(ByteArray(10)))
    }
}
