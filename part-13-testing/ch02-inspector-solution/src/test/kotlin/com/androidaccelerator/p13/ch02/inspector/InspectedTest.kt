package com.androidaccelerator.p13.ch02.inspector

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

/** The setup for both test classes: a main dispatcher with virtual time, and an empty folder. */
@OptIn(ExperimentalCoroutinesApi::class, ExperimentalPathApi::class)
abstract class InspectedTest {
    protected lateinit var folder: Path

    @BeforeTest fun before() {
        Dispatchers.setMain(StandardTestDispatcher())
        folder = Files.createTempDirectory("shelf")
    }

    @AfterTest fun after() {
        Dispatchers.resetMain()
        folder.deleteRecursively()
    }
}
