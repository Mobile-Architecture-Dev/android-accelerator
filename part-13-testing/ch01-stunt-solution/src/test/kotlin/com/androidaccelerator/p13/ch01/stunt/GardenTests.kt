package com.androidaccelerator.p13.ch01.stunt

import java.io.File
import java.io.IOException
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class FileGardenTest : GardenContract() {
    private val file = File.createTempFile("garden", ".txt")
    override val garden = FileGarden(file)
    @AfterTest fun clean() { file.delete() }
}

class FakeGardenTest : GardenContract() {
    override val garden = FakeGarden()

    @Test fun `8 - only the fake can break on command`() = runTest {
        val fake = FakeGarden("Fern")
        fake.diskFull = true
        assertFailsWith<IOException> { fake.add("Moss") }
        assertEquals(listOf("Fern"), fake.plants.first().map { it.name })
    }
}
