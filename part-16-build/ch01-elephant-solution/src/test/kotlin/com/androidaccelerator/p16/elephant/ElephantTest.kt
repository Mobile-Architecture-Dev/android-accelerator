package com.androidaccelerator.p16.elephant

import com.androidaccelerator.p16.testkit.SampleBuild
import java.io.File
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import org.gradle.testkit.runner.TaskOutcome.FROM_CACHE
import org.gradle.testkit.runner.TaskOutcome.SUCCESS
import org.gradle.testkit.runner.TaskOutcome.UP_TO_DATE
import org.junit.jupiter.api.io.TempDir

class ElephantTest {
    @TempDir lateinit var dir: File
    private lateinit var build: SampleBuild

    @BeforeTest
    fun setUp() {
        build = shop(dir.resolve("shop"))
    }

    private fun shop(home: File): SampleBuild = SampleBuild(home, withPlugin = true).apply {
        val cache = this@ElephantTest.dir.resolve("cache").invariantSeparatorsPath // One cache for the whole team
        file("settings.gradle.kts", """rootProject.name = "shop"; buildCache { local { directory = file("$cache") } }""")
        file("build.gradle.kts", """plugins { id("com.androidaccelerator.release-notes") }; version = "2.0"""")
        file("changes/101-search.txt", "Search finds typos")
        file("changes/102-dark.txt", "Dark mode")
    }

    private fun SampleBuild.outcome(task: String, vararg more: String) = run(task, *more).task(":$task")!!.outcome

    @Test
    fun `1 the notes contain the version and all changes, in order`() {
        build.run("releaseNotes")
        assertContains(build.read("build/release-notes.md"), "# Version 2.0\n- Search finds typos\n- Dark mode\n")
    }

    @Test
    fun `2 a build that doesn't need the notes doesn't notice the plugin`() {
        assertFalse("release notes" in build.run("help").output)
    }

    @Test
    fun `3 the second time, there's nothing to do`() {
        assertEquals(SUCCESS, build.outcome("releaseNotes"))
        assertEquals(UP_TO_DATE, build.outcome("releaseNotes"))
    }

    @Test
    fun `4 a new change wakes the elephant up`() {
        build.run("releaseNotes")
        build.file("changes/103-fast.txt", "Faster start")
        assertEquals(SUCCESS, build.outcome("releaseNotes"))
        assertContains(build.read("build/release-notes.md"), "- Dark mode\n- Faster start\n")
        assertEquals(UP_TO_DATE, build.outcome("releaseNotes"))
    }

    @Test
    fun `5 the check brings the notes along`() {
        val result = build.run("checkReleaseNotes")
        assertEquals(SUCCESS, result.task(":releaseNotes")?.outcome)
        assertEquals(UP_TO_DATE, build.outcome("checkReleaseNotes"))
    }

    @Test
    fun `6 too long is too long`() {
        build.file("changes/999-essay.txt", "blah ".repeat(200))
        assertContains(build.fail("releaseNotes", "checkReleaseNotes").output, "The store allows 500 characters")
    }

    @Test
    fun `7 a colleague gets your result from the cache`() {
        build.run("releaseNotes", "--build-cache")
        val colleague = shop(dir.resolve("a/completely/different/folder"))
        assertEquals(FROM_CACHE, colleague.outcome("releaseNotes", "--build-cache"))
    }

    @Test
    fun `8 the configuration cache likes it`() {
        build.run("checkReleaseNotes", "--configuration-cache")
        assertContains(build.run("checkReleaseNotes", "--configuration-cache").output, "Reusing configuration cache.")
        build.file("changes/103-fast.txt", "Faster start")
        build.run("checkReleaseNotes", "--configuration-cache")
        assertContains(build.read("build/release-notes.md"), "Faster start")
    }
}
