package com.androidaccelerator.p16.testdata

import com.androidaccelerator.p16.testkit.SampleBuild
import java.io.File
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.jupiter.api.io.TempDir

/** Which classes does the processor look at again after a change? The generated file decides, by its `Dependencies`. */
class IncrementalTest {
    @TempDir lateinit var folder: Path

    private val build by lazy { SampleBuild(folder.toFile()) }
    private val head = "package shop\nimport com.androidaccelerator.p16.testdata.TestData\n"

    private fun shop(withList: Boolean) {
        build.file("settings.gradle.kts", """
            pluginManagement { repositories { gradlePluginPortal(); mavenCentral() } }
            dependencyResolutionManagement { repositories { mavenCentral() } }
        """)
        val tools = System.getProperty("tools").split(File.pathSeparator).joinToString { "\"$it\"" }
        build.file("build.gradle.kts", """
            plugins {
                kotlin("jvm") version "${System.getProperty("kotlinVersion")}"
                id("com.google.devtools.ksp") version "${System.getProperty("kspVersion")}"
            }
            dependencies {
                compileOnly(files($tools))
                ksp(files($tools))
            }
            ksp { arg("testdata.list", "$withList") }
        """)
        build.file("src/main/kotlin/Order.kt", head + "@TestData data class Order(val id: String)")
        build.file("src/main/kotlin/Buyer.kt", head + "@TestData data class Buyer(val name: String)")
        build.file("src/main/kotlin/Plain.kt", "package shop\nclass Plain")
        assertEquals(setOf("Order", "Buyer"), looksAt())
    }

    private fun looksAt() = build.run("kspKotlin", "--info").output.lines()
        .filter { "TestData looks at" in it }.map { it.substringAfter("looks at ").trim() }.toSet()

    private fun changeOrder() = build.file("src/main/kotlin/Order.kt", head + "@TestData data class Order(val id: String, val items: Int)")
    private fun changePlain() = build.file("src/main/kotlin/Plain.kt", "package shop\nclass Plain { val x = 1 }")

    @Test fun `isolating, only the changed file`() {
        shop(withList = false)
        changeOrder(); assertEquals(setOf("Order"), looksAt())
        changePlain(); assertEquals(emptySet(), looksAt())
    }

    @Test fun `one aggregating file, and everybody is looked at again`() {
        shop(withList = true)
        changeOrder(); assertEquals(setOf("Order", "Buyer"), looksAt())
        changePlain(); assertEquals(setOf("Order", "Buyer"), looksAt())
    }
}
