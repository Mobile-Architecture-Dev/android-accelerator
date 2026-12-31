package com.androidaccelerator.p17.ch03.fusebox

import kotlin.test.Test
import kotlin.test.assertEquals

class FuseBoxTest {
    private val disk = object : Disk {
        override var values = emptyMap<String, String>()
        override var failedStarts = 0
    }
    private val checkout = Flag("new_checkout", default = false, Kind.RELEASE)
    private val maps = Flag("maps", default = true, Kind.KILL_SWITCH)

    private fun start(success: Boolean = true): FuseBox =
        MyFuseBox(disk).also { it.startSession(); if (success) it.startSucceeded() }

    @Test fun `1 the very first start works without a server`() {
        val box = start()
        assertEquals(false, box[checkout]); assertEquals(true, box[maps])
    }

    @Test fun `2 a new feature waits for the next start`() {
        val box = start()
        box.onFetched(mapOf("new_checkout" to "true"))
        assertEquals(false, box[checkout])
        assertEquals(true, start()[checkout])
    }

    @Test fun `3 a kill switch works at once`() {
        val box = start()
        box.onFetched(mapOf("maps" to "false"))
        assertEquals(false, box[maps])
    }

    @Test fun `4 and it doesn't flicker`() {
        val box = start()
        box.onFetched(mapOf("maps" to "false")); box[maps]
        box.onFetched(mapOf("maps" to "true"))
        assertEquals(false, box[maps])
        assertEquals(true, start()[maps])
    }

    @Test fun `5 nonsense becomes the default, also for a kill switch`() {
        start().onFetched(mapOf("maps" to "ture", "new_checkout" to "1"))
        val box = start()
        assertEquals(true, box[maps]); assertEquals(false, box[checkout])
    }

    @Test fun `6 a flag that was deleted on the server is really gone`() {
        start().onFetched(mapOf("new_checkout" to "true"))
        start().onFetched(emptyMap())
        assertEquals(false, start()[checkout])
    }

    @Test fun `7 after two failed starts, it goes without the values`() {
        start().onFetched(mapOf("new_checkout" to "true"))
        assertEquals(true, start(success = false)[checkout])
        assertEquals(true, start(success = false)[checkout])
        assertEquals(false, start()[checkout]) // Safe mode: the app starts, and can fetch again.
    }

    @Test fun `8 one failed start isn't a pattern`() {
        start().onFetched(mapOf("new_checkout" to "true"))
        start(success = false)
        assertEquals(true, start()[checkout])
        start(success = false)
        assertEquals(true, start()[checkout])
    }
}
