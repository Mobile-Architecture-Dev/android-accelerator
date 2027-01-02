package com.androidaccelerator.p22.ch06.gauntlet.pr03

import java.io.File
import java.util.concurrent.Executors
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class Pr03Test {
    @Test fun `the file is read on the io thread`() = Executors.newSingleThreadExecutor { Thread(it, "io") }.asCoroutineDispatcher().use { io ->
        val file = File.createTempFile("notes", null).apply { writeText("a\nb") }
        var thread = ""
        val notes = runBlocking { Notes(file, io).load { thread = Thread.currentThread().name.substringBefore(" @") } }
        assertEquals(listOf("a", "b") to "io", notes to thread)
    }
}
