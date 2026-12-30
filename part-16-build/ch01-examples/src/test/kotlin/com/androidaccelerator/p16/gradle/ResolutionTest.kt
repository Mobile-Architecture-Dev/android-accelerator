package com.androidaccelerator.p16.gradle

import com.androidaccelerator.p16.testkit.FakeMaven
import com.androidaccelerator.p16.testkit.SampleBuild
import java.io.File
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import org.junit.jupiter.api.io.TempDir

/** 16.1.2 and 16.1.4: who decides which version ends up in the app? */
class ResolutionTest {
    @TempDir lateinit var dir: File
    private lateinit var build: SampleBuild

    @BeforeTest
    fun setUp() {
        FakeMaven(dir.resolve("repo"))
            .library("http", "4.0").library("http", "5.0").library("http", "5.1")
            .library("images", "1.0", "http:5.0")   // The image library brings http 5.0 along.
            .library("login", "1.0", "http:4.0")
            .bom("bom", "2026.12", "http:5.1", "images:1.0")
        build = SampleBuild(dir)
    }

    private fun script(dependencies: String, more: String = "") = build.file(
        "build.gradle.kts",
        """
plugins { `java-library` }
repositories { maven(file("repo")) }
dependencies { $dependencies }
$more
tasks.register("versions") {
    val files = configurations.runtimeClasspath.get().incoming.files
    doLast { println("runtime: " + files.map { it.name }.sorted()) }
}
        """,
    )

    private fun versions() = build.run("versions", "-q").output.lines().first { "runtime: " in it }

    @Test
    fun `the highest version wins, not the nearest`() {
        script("""implementation("shop:http:4.0"); implementation("shop:images:1.0")""")
        assertContains(versions(), "http-5.0.jar")
        assertFalse("http-4.0" in versions())
    }

    @Test
    fun `insight tells who wanted what`() {
        script("""implementation("shop:http:4.0"); implementation("shop:images:1.0")""")
        val insight = build.run("dependencyInsight", "--dependency", "http", "--configuration", "runtimeClasspath").output
        assertContains(insight, "By conflict resolution: between versions 5.0 and 4.0")
        assertContains(insight, "shop:http:4.0 -> 5.0")
        println(insight)
    }

    @Test
    fun `a constraint only speaks if somebody else brings the library`() {
        script("""constraints { implementation("shop:http:5.1") { because("5.0 leaks connections") } }""")
        assertFalse("http" in versions())
        script("""implementation("shop:images:1.0"); constraints { implementation("shop:http:5.1") }""")
        assertContains(versions(), "http-5.1.jar")
    }

    @Test
    fun `a BOM is a table of versions`() {
        script("""implementation(platform("shop:bom:2026.12")); implementation("shop:http")""")
        assertContains(versions(), "http-5.1.jar")
        assertFalse("images" in versions()) // In the table, but nobody asked for it.
    }

    @Test
    fun `strictly can go down, a normal version can't`() {
        script("""implementation("shop:images:1.0"); implementation("shop:http") { version { strictly("4.0") } }""")
        assertContains(versions(), "http-4.0.jar")
    }

    @Test
    fun `force also goes down, and gives no reason`() {
        script("""implementation("shop:images:1.0")""", """configurations.all { resolutionStrategy.force("shop:http:4.0") }""")
        assertContains(versions(), "http-4.0.jar")
        println(build.run("dependencyInsight", "--dependency", "http", "--configuration", "runtimeClasspath").output)
    }

    @Test
    fun `failOnVersionConflict makes you decide`() {
        script(
            """implementation("shop:http:4.0"); implementation("shop:images:1.0")""",
            "configurations.all { resolutionStrategy.failOnVersionConflict() }",
        )
        assertContains(build.fail("versions").output, "Conflict found for module 'shop:http'")
    }

    @Test
    fun `implementation stays inside, api goes through`() {
        fun compileClasspathOfApp(configuration: String): String {
            build.file("settings.gradle.kts", """include("app", "login")""")
            build.file("build.gradle.kts", "")
            build.file("login/build.gradle.kts", """plugins { `java-library` }; dependencies { $configuration("shop:http:5.1") }""")
            build.file(
                "app/build.gradle.kts",
                """
                plugins { `java-library` }
                allprojects { repositories { maven(rootDir.resolve("repo")) } }
                dependencies { implementation(project(":login")) }
                tasks.register("compileSees") {
                    val files = configurations.compileClasspath.get().incoming.files
                    doLast { println(files.map { it.name }) }
                }
                """,
            )
            build.file("login/build.gradle.kts", build.read("login/build.gradle.kts") + """repositories { maven(rootDir.resolve("repo")) }""")
            return build.run(":app:compileSees", "-q").output
        }
        assertFalse("http" in compileClasspathOfApp("implementation"))
        assertContains(compileClasspathOfApp("api"), "http-5.1.jar")
    }

    @Test
    fun `a version catalog writes accessors`() {
        build.file("gradle/libs.versions.toml", "[versions]\nhttp = \"5.1\"\n[libraries]\nshop-http = { module = \"shop:http\", version.ref = \"http\" }")
        script("implementation(libs.shop.http)")
        assertContains(versions(), "http-5.1.jar")
        assertEquals(1, versions().split(",").size)
    }
}
