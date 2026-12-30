package com.androidaccelerator.p16.snail

import com.androidaccelerator.p16.testkit.SampleBuild
import java.io.File
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.gradle.testkit.runner.TaskOutcome.FROM_CACHE
import org.gradle.testkit.runner.TaskOutcome.SUCCESS
import org.gradle.testkit.runner.TaskOutcome.UP_TO_DATE
import org.junit.jupiter.api.io.TempDir

/** Copies the build in `snail/` into a temporary folder, and uses it like a developer would. */
class SnailTest {
    @TempDir lateinit var dir: File
    private lateinit var build: SampleBuild

    @BeforeTest
    fun setUp() {
        build = copy("anna")
    }

    private fun copy(person: String) = SampleBuild(dir.resolve(person)).also { sample ->
        File("snail").walk().onEnter { it.name !in listOf("build", ".gradle", ".kotlin") }.filter { it.isFile }
            .forEach { it.copyTo(sample.dir.resolve(it.relativeTo(File("snail"))), overwrite = true) }
    }

    private val modules = listOf("core", "network", "profile", "checkout", "app")

    private fun edit(path: String, old: String, new: String) {
        val text = build.read(path)
        check(old in text)
        build.dir.resolve(path).writeText(text.replace(old, new))
    }

    @Test
    fun `1 it still builds, and the app still says what it said`() {
        assertContains(build.run(":app:run", "-q").output, "Ada pays 12.00 (tax 2.00)")
    }

    @Test
    fun `2 the configuration cache is on, and it's reused`() {
        build.run("assemble")
        assertContains(build.run("assemble").output, "Reusing configuration cache.")
    }

    @Test
    fun `3 the second build has nothing to do`() {
        build.run("assemble")
        val again = build.run("assemble")
        assertEquals(emptyList(), again.tasks(SUCCESS).map { it.path }.filter { "build-logic" !in it })
    }

    @Test
    fun `4 a colleague gets everything from the cache`() {
        build.run("assemble")
        val result = copy("ben").run("assemble")
        modules.forEach { assertEquals(FROM_CACHE, result.task(":$it:compileJava")?.outcome, it) }
        assertEquals(FROM_CACHE, result.task(":app:buildInfo")?.outcome)
    }

    @Test
    fun `5 the app doesn't see core, so a change in core doesn't wake it up`() {
        listOf("app", "profile").forEach {
            assertFalse(":core" in build.run(":$it:dependencies", "--configuration", "compileClasspath").output, "$it sees core")
        }
        build.run("assemble")
        edit("core/src/main/java/snail/core/Money.java", "public final class Money {", "public final class Money {\n    public static int zero() { return 0; }")
        val result = build.run("assemble")
        assertEquals(SUCCESS, result.task(":core:compileJava")!!.outcome)
        assertEquals(UP_TO_DATE, result.task(":profile:compileJava")!!.outcome)
        assertEquals(UP_TO_DATE, result.task(":app:compileJava")!!.outcome)
    }

    @Test
    fun `6 no module configures another one`() {
        val scripts = (modules.map { "$it/build.gradle.kts" } + "build.gradle.kts").filter { build.dir.resolve(it).exists() }
        scripts.forEach { path ->
            val text = build.read(path)
            listOf("subprojects", "allprojects", "evaluationDependsOn").forEach { assertFalse(it in text, "$it in $path") }
        }
        assertTrue(build.run("assemble", "-Dorg.gradle.unsafe.isolated-projects=true").tasks.isNotEmpty())
    }

    @Test
    fun `7 what all modules share is written down once`() {
        val copies = modules.count { "Xlint" in build.read("$it/build.gradle.kts") }
        assertEquals(0, copies)
        assertContains(build.run(":core:options", "-q").output, "-Xlint:all") // But it still applies.
    }
}
