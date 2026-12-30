package com.androidaccelerator.p16.gradle

import com.androidaccelerator.p16.testkit.SampleBuild
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import org.junit.jupiter.api.io.TempDir

/** 16.1.1: three phases, and which line of a build file runs in which one. */
class LifecycleTest {
    @TempDir lateinit var dir: File

    private fun build() = SampleBuild(dir).apply {
        file("settings.gradle.kts", """println("1 settings")""")
        file(
            "build.gradle.kts",
            """
            println("2 build file")

            tasks.register("bake") {
                println("3 configure bake")
                doLast { println("4 bake") }
            }
            tasks.register("washUp") {
                println("? configure washUp")
                doLast { println("? wash up") }
            }
            """,
        )
    }

    private fun numbered(output: String) = output.lines().filter { it.matches(Regex("[1-9?] .*")) && "actionable" !in it }

    @Test
    fun `settings, then build files, then the tasks that are needed`() {
        assertEquals(
            listOf("1 settings", "2 build file", "3 configure bake", "4 bake"),
            numbered(build().run("bake").output),
        )
    }

    @Test
    fun `asking for help still configures, but bakes nothing`() {
        assertEquals(listOf("1 settings", "2 build file"), numbered(build().run("help").output))
    }

    @Test
    fun `create configures a task that nobody asked for`() {
        val build = build()
        build.file(
            "build.gradle.kts",
            """
            tasks.create("washUp") { println("1 configure washUp") }
            tasks.register("bake")
            """,
        )
        assertContains(numbered(build.run("bake").output), "1 configure washUp")
    }

    @Test
    fun `tasks all makes every lazy task eager again`() {
        val build = build()
        build.file("build.gradle.kts", build.read("build.gradle.kts") + "\ntasks.all { }\n")
        assertContains(numbered(build.run("help").output), "? configure washUp")

        build.file("build.gradle.kts", build.read("build.gradle.kts").replace("tasks.all { }", "tasks.configureEach { }"))
        assertFalse("washUp" in build.run("help").output)
    }

    @Test
    fun `work outside of doLast runs in every build`() {
        val build = SampleBuild(dir)
        build.file("build.gradle.kts", """tasks.named("help") { }; tasks.register("upload") { file("uploaded.txt").writeText("oops") }""")
        build.run("help")
        assertFalse(dir.resolve("uploaded.txt").exists())
        // Listing the tasks is enough: Gradle has to create each one, to read its description.
        build.run("tasks", "--all")
        assertEquals("oops", dir.resolve("uploaded.txt").readText())
    }
}
