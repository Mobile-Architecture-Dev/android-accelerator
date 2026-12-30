package com.androidaccelerator.p16.fast

import com.androidaccelerator.p16.testkit.SampleBuild
import java.io.File
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import org.gradle.testkit.runner.TaskOutcome
import org.gradle.testkit.runner.TaskOutcome.SUCCESS
import org.gradle.testkit.runner.TaskOutcome.UP_TO_DATE
import org.junit.jupiter.api.io.TempDir

/** 16.4.4: app → checkout → core. Who has to compile again if core changes? */
class AvoidanceTest {
    @TempDir lateinit var dir: File
    private lateinit var build: SampleBuild

    private fun core(body: String, more: String = "") =
        build.file("core/src/main/java/core/Price.java", "package core; public class Price { public static int tax(int cents) { $body } $more }")

    private fun setUp(checkoutGetsCoreWith: String) {
        build = SampleBuild(dir)
        build.file("settings.gradle.kts", """include("app", "checkout", "core")""")
        listOf("app", "checkout", "core").forEach { build.file("$it/build.gradle.kts", "plugins { `java-library` }") }
        build.file("checkout/build.gradle.kts", """plugins { `java-library` }; dependencies { $checkoutGetsCoreWith(project(":core")) }""")
        build.file("app/build.gradle.kts", """plugins { `java-library` }; dependencies { implementation(project(":checkout")) }""")
        core("return cents / 5;")
        build.file("checkout/src/main/java/checkout/Basket.java", "package checkout; public class Basket { public int total() { return core.Price.tax(100); } }")
        build.file("app/src/main/java/app/App.java", "package app; public class App { int total = new checkout.Basket().total(); }")
        build.run("classes")
    }

    /** What happened in core, checkout, and app? */
    private fun compile(): List<TaskOutcome> = build.run("classes").let { result ->
        listOf("core", "checkout", "app").map { result.task(":$it:compileJava")!!.outcome }
    }

    @Test
    fun `a new body is nobody else's business`() {
        setUp("implementation")
        core("return cents / 4;")
        assertEquals(listOf(SUCCESS, UP_TO_DATE, UP_TO_DATE), compile())
    }

    @Test
    fun `a new private method isn't either`() {
        setUp("implementation")
        core("return cents / 5;", "private static void log() {}")
        assertEquals(listOf(SUCCESS, UP_TO_DATE, UP_TO_DATE), compile())
    }

    @Test
    fun `a new public method wakes up the direct neighbor`() {
        setUp("implementation")
        core("return cents / 5;", "public static void log() {}")
        assertEquals(listOf(SUCCESS, SUCCESS, UP_TO_DATE), compile())
    }

    @Test
    fun `with api, it wakes up the neighbor's neighbor as well`() {
        setUp("api")
        // The app can see core now. So sooner or later, somebody uses it.
        build.file("app/src/main/java/app/App.java", "package app; public class App { int tax = core.Price.tax(100); }")
        build.run("classes")
        core("return cents / 5;", "public static void log() {}")
        assertEquals(listOf(SUCCESS, SUCCESS, SUCCESS), compile())
    }
}
