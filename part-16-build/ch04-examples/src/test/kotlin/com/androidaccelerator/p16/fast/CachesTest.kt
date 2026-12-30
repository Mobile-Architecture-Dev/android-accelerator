package com.androidaccelerator.p16.fast

import com.androidaccelerator.p16.testkit.SampleBuild
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.gradle.testkit.runner.TaskOutcome.FROM_CACHE
import org.gradle.testkit.runner.TaskOutcome.SUCCESS
import org.junit.jupiter.api.io.TempDir

/** 16.4.2: the four engines: configuration cache, build cache, parallel projects, and workers. */
class CachesTest {
    @TempDir lateinit var dir: File

    @Test
    fun `the configuration cache skips the build files completely`() {
        val build = SampleBuild(dir)
        build.file("build.gradle.kts", """println("reading the build file"); tasks.register("hello") { doLast { println("hello") } }""")
        assertContains(build.run("hello", "--configuration-cache").output, "reading the build file")

        val second = build.run("hello", "--configuration-cache").output
        assertFalse("reading the build file" in second)
        assertContains(second, "hello")
    }

    @Test
    fun `what a build file reads becomes part of the key`() {
        val build = SampleBuild(dir)
        build.file("version.txt", "1")
        build.file("build.gradle.kts", """val v = providers.fileContents(layout.projectDirectory.file("version.txt")).asText.get().trim(); tasks.register("show") { val x = v; doLast { println("v" + x) } }""")
        build.run("show", "--configuration-cache")
        build.file("version.txt", "2")
        val output = build.run("show", "--configuration-cache").output
        assertContains(output, "file 'version.txt' has changed")
        assertContains(output, "v2")
    }

    @Test
    fun `a task that uses the project while it runs is refused`() {
        val build = SampleBuild(dir)
        build.file("build.gradle.kts", """tasks.register("name") { doLast { println(project.name) } }""")
        assertContains(build.fail("name", "--configuration-cache").output, "invocation of 'Task.project' at execution time is unsupported")
    }

    private fun stamped(input: String) = """
        @CacheableTask
        abstract class Report : DefaultTask() {
            $input
            @get:OutputFile abstract val out: RegularFileProperty
            @TaskAction fun write() = out.get().asFile.writeText(source.get().asFile.readText())
        }
        tasks.register<Report>("report") {
            source = file("data.txt")
            out = layout.buildDirectory.file("report.txt")
        }
    """

    private fun twoComputers(input: String) = listOf("anna", "ben").map { person ->
        SampleBuild(dir.resolve(person)).apply {
            file("settings.gradle.kts", """buildCache { local { directory = file("../shared-cache") } }""")
            file("data.txt", "42")
            file("build.gradle.kts", stamped(input))
        }.run("report", "--build-cache").task(":report")!!.outcome
    }

    @Test
    fun `what Anna has built, Ben doesn't have to build`() =
        assertEquals(listOf(SUCCESS, FROM_CACHE), twoComputers("@get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val source: RegularFileProperty"))

    @Test
    fun `an absolute path in the key, and the cache never hits`() =
        assertEquals(listOf(SUCCESS, SUCCESS), twoComputers("@get:InputFile @get:PathSensitive(PathSensitivity.ABSOLUTE) abstract val source: RegularFileProperty"))

    @Test
    fun `workers do the parts of one task at the same time`() {
        val build = SampleBuild(dir)
        fun script(isolation: String) = """
            interface Photo : WorkParameters { val name: Property<String> }
            abstract class Shrink : WorkAction<Photo> { override fun execute() { Thread.sleep(400); println("shrunk " + parameters.name.get()) } }
            abstract class ShrinkAll : DefaultTask() {
                @get:Inject abstract val workers: WorkerExecutor
                @TaskAction fun run() {
                    val start = System.nanoTime()
                    $isolation
                    println("took " + (System.nanoTime() - start) / 1_000_000)
                }
            }
            tasks.register<ShrinkAll>("shrink")
        """
        fun millis(isolation: String): Int {
            build.file("build.gradle.kts", script(isolation))
            return Regex("took (\\d+)").find(build.run("shrink", "--max-workers=4").output)!!.groupValues[1].toInt()
        }
        val oneByOne = millis("repeat(4) { Thread.sleep(400) }")
        val together = millis("val q = workers.noIsolation(); repeat(4) { i -> q.submit(Shrink::class) { name = \"photo\" + i } }; q.await()")
        assertTrue(oneByOne >= 1600, "$oneByOne")
        assertTrue(together < 1200, "$together") // About 400 ms, plus a lot of room for a busy computer.
    }

    @Test
    fun `isolated projects forbid reaching into the neighbor`() {
        val build = SampleBuild(dir)
        build.file("settings.gradle.kts", """include("app")""")
        build.file("build.gradle.kts", """subprojects { version = "1.0" }""")
        build.file("app/build.gradle.kts", "")
        assertContains(build.fail("help", "-Dorg.gradle.unsafe.isolated-projects=true" /* from Gradle 9.7 on: --isolated-projects */).output, "cannot access")
    }
}
