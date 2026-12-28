package com.androidaccelerator.p01.ch06.watcher

import kotlin.test.Test
import kotlin.test.assertEquals

class LeakWatcherTest {
    class Screen(val name: String) { val views = ByteArray(1_000_000) }
    data class Dialog(val title: String)

    private val watcher = LeakWatcher()
    private val leakyList = mutableListOf<Any>()

    private fun closeScreen(name: String, leak: Boolean) {
        val screen = Screen(name)
        if (leak) leakyList += screen
        watcher.watch(screen, name)
    }

    @Test
    fun `a screen that is really gone is not reported`() {
        closeScreen("Home", leak = false)
        assertEquals(emptyList(), watcher.retained())
    }

    @Test
    fun `a screen that something still holds is reported`() {
        closeScreen("Home", leak = false)
        closeScreen("Cart", leak = true)
        assertEquals(listOf("Cart"), watcher.retained())
    }

    @Test
    fun `a screen that is released later disappears from the report`() {
        closeScreen("Cart", leak = true)
        assertEquals(listOf("Cart"), watcher.retained())
        leakyList.clear()
        assertEquals(emptyList(), watcher.retained())
    }

    @Test
    fun `equal objects are still two objects`() {
        repeat(2) { Dialog("Pay?").also { leakyList += it; watcher.watch(it, "Dialog") } }
        assertEquals(listOf("Dialog", "Dialog"), watcher.retained())
    }
}
