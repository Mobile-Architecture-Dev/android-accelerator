package com.androidaccelerator.p16.gradle

import com.androidaccelerator.p16.testkit.SampleBuild
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.gradle.testkit.runner.TaskOutcome.FROM_CACHE
import org.gradle.testkit.runner.TaskOutcome.SUCCESS
import org.gradle.testkit.runner.TaskOutcome.UP_TO_DATE
import org.junit.jupiter.api.io.TempDir

/** 16.1.3: promises instead of values, and tasks that say what they read and write. */
class LazyTest {
    @TempDir lateinit var dir: File

    private val stamp = """
        abstract class VersionFile : DefaultTask() {
            @get:Input abstract val version: Property<String>
            @get:OutputFile abstract val output: RegularFileProperty
            @TaskAction fun write() = output.get().asFile.writeText("version=" + version.get())
        }
        val shopVersion = objects.property<String>().convention("1.0")
        val versionFile = tasks.register<VersionFile>("versionFile") {
            version = shopVersion
            output = layout.buildDirectory.file("version.txt")
        }
    """

    @Test
    fun `get asks too early, a provider asks at the end`() {
        val build = SampleBuild(dir)
        build.file(
            "build.gradle.kts",
            """
            val shopVersion = objects.property<String>().convention("1.0")
            val early = shopVersion.get()
            val late = shopVersion.map { "v" + it }
            shopVersion = "2.0"
            tasks.register("show") { val e = early; val l = late; doLast { println("early=" + e + " late=" + l.get()) } }
            """,
        )
        assertContains(build.run("show", "-q").output, "early=1.0 late=v2.0")
    }

    @Test
    fun `nothing changed, nothing to do`() {
        val build = SampleBuild(dir).apply { file("build.gradle.kts", stamp) }
        fun outcome() = build.run("versionFile").task(":versionFile")!!.outcome

        assertEquals(SUCCESS, outcome())
        assertEquals(UP_TO_DATE, outcome())
        build.file("build.gradle.kts", stamp.replace("1.0", "1.1")) // The input has changed.
        assertEquals(SUCCESS, outcome())
        dir.resolve("build/version.txt").writeText("somebody was here") // The output has changed.
        assertEquals(SUCCESS, outcome())
        assertEquals("version=1.1", build.read("build/version.txt"))
    }

    @Test
    fun `a task without declared outputs never rests`() {
        val build = SampleBuild(dir)
        build.file("build.gradle.kts", """tasks.register("stamp") { val f = file("s.txt"); doLast { f.writeText("same") } }""")
        repeat(2) { assertEquals(SUCCESS, build.run("stamp").task(":stamp")!!.outcome) }
    }

    @Test
    fun `an undeclared input makes the build lie`() {
        val build = SampleBuild(dir)
        build.file("price.txt", "10")
        build.file(
            "build.gradle.kts",
            """
            tasks.register("receipt") {
                val price = file("price.txt")              // 🐛 Read, but never declared
                val receipt = file("build/receipt.txt")
                outputs.file(receipt)
                doLast { receipt.writeText("total " + price.readText()) }
            }
            """,
        )
        build.run("receipt")
        build.file("price.txt", "99")
        assertEquals(UP_TO_DATE, build.run("receipt").task(":receipt")!!.outcome)
        assertContains(build.read("build/receipt.txt"), "total 10") // Old price. And the build is green.
    }

    @Test
    fun `an output that becomes an input is also a dependency`() {
        val build = SampleBuild(dir)
        build.file(
            "build.gradle.kts",
            stamp + """
            tasks.register<Copy>("pack") {
                from(versionFile)      // No dependsOn
                into(layout.buildDirectory.dir("package"))
            }
            """,
        )
        val result = build.run("pack")
        assertEquals(SUCCESS, result.task(":versionFile")!!.outcome)
        assertEquals("version=1.0", build.read("build/package/version.txt"))
    }

    @Test
    fun `mustRunAfter sorts, but doesn't invite`() {
        val build = SampleBuild(dir)
        build.file("build.gradle.kts", """tasks.register("lint"); tasks.register("test") { mustRunAfter("lint") }""")
        assertNull(build.run("test").task(":lint"))
        assertEquals(listOf(":lint", ":test"), build.run("test", "lint").tasks.map { it.path })
    }

    @Test
    fun `the cache remembers what up-to-date forgets`() {
        val build = SampleBuild(dir)
        build.file("settings.gradle.kts", """buildCache { local { directory = file("my-cache") } }""")
        build.file("build.gradle.kts", "@CacheableTask\n" + stamp.trimIndent())
        fun outcome(vararg more: String) = build.run("versionFile", "--build-cache", *more).task(":versionFile")!!.outcome

        assertEquals(SUCCESS, outcome())
        assertEquals(UP_TO_DATE, outcome())
        dir.resolve("build").deleteRecursively()
        assertEquals(FROM_CACHE, outcome())
    }
}
