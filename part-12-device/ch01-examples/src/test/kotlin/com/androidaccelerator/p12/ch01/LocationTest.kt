package com.androidaccelerator.p12.ch01

import java.io.ByteArrayOutputStream
import java.util.zip.GZIPOutputStream
import kotlin.math.cos
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationTest {
    @Test fun `the arrow turns the short way`() {
        assertEquals(0.0, turn(350.0, 10.0, 0.5), 0.001)
        assertEquals(0.0, turn(10.0, 350.0, 0.5), 0.001)
        assertEquals(135.0, turn(90.0, 180.0, 0.5), 0.001)
    }

    @Test fun `a car next to the road is put on the road`() {
        val route = listOf(Point(0.0, 0.0), Point(100.0, 0.0), Point(100.0, 100.0))
        assertEquals(Point(40.0, 0.0), snap(Point(40.0, 9.0), route, maxMeters = 20.0))
        assertEquals(Point(100.0, 50.0), snap(Point(95.0, 50.0), route, maxMeters = 20.0))
        assertNull(snap(Point(40.0, 70.0), route, maxMeters = 20.0))
    }

    /** The numbers in chapter 12.1 come from here. */
    @Test fun `differences are much smaller than JSON`() {
        val hour = List(720) { i -> // one position every 5 seconds
            Stop(48.0 + i * 0.0004 + sin(i / 9.0) * 0.001, 11.0 + i * 0.0003 + cos(i / 7.0) * 0.001, 1_798_600_000_000 + i * 5_000L)
        }
        val json = hour.joinToString(",", "[", "]") {
            """{"latitude":${it.latitude},"longitude":${it.longitude},"timestamp":${it.atMs}}"""
        }.toByteArray()
        val zipped = json.gzip()
        val bytes = hour.toBytes()
        println("SIZES json=${json.size} gzip=${zipped.size} differences=${bytes.size} both=${bytes.gzip().size}")
        assertTrue(bytes.size * 10 < json.size)
        assertTrue(bytes.size < zipped.size)
    }

    private fun ByteArray.gzip() = ByteArrayOutputStream().also { out -> GZIPOutputStream(out).use { it.write(this) } }.toByteArray()
}
