package com.androidaccelerator.p16.testkit

import java.io.File
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner

/** A small Gradle build in a temporary folder. The tests of Part 16 write one, run it, and look at what happened. */
class SampleBuild(val dir: File, private val withPlugin: Boolean = false) {

    init {
        file("settings.gradle.kts", """rootProject.name = "sample"""")
    }

    fun file(path: String, text: String): File =
        dir.resolve(path).apply { parentFile.mkdirs(); writeText(text.trimIndent() + "\n") }

    fun read(path: String): String = dir.resolve(path).readText()

    fun run(vararg args: String): BuildResult = runner(args).build()

    fun fail(vararg args: String): BuildResult = runner(args).buildAndFail()

    private fun runner(args: Array<out String>) = GradleRunner.create()
        .withProjectDir(dir)
        .withTestKitDir(File(System.getProperty("java.io.tmpdir"), "android-accelerator-testkit"))
        .withArguments(args.toList() + "--stacktrace")
        .apply { if (withPlugin) withPluginClasspath() }
}

/** A Maven repository in a folder: enough to play with versions, without a network. */
class FakeMaven(private val dir: File) {
    fun library(name: String, version: String, vararg dependsOn: String) = apply {
        val home = dir.resolve("shop/$name/$version").apply { mkdirs() }
        home.resolve("$name-$version.jar").writeBytes(EMPTY_ZIP)
        val dependencies = dependsOn.joinToString("") {
            val (artifact, wanted) = it.split(":")
            "<dependency><groupId>shop</groupId><artifactId>$artifact</artifactId><version>$wanted</version><scope>compile</scope></dependency>"
        }
        home.resolve("$name-$version.pom").writeText(
            "<project><modelVersion>4.0.0</modelVersion><groupId>shop</groupId><artifactId>$name</artifactId>" +
                "<version>$version</version><dependencies>$dependencies</dependencies></project>",
        )
    }

    /** A BOM is a pom without code: only a table of versions. */
    fun bom(name: String, version: String, vararg versions: String) = apply {
        val home = dir.resolve("shop/$name/$version").apply { mkdirs() }
        val managed = versions.joinToString("") {
            val (artifact, wanted) = it.split(":")
            "<dependency><groupId>shop</groupId><artifactId>$artifact</artifactId><version>$wanted</version></dependency>"
        }
        home.resolve("$name-$version.pom").writeText(
            "<project><modelVersion>4.0.0</modelVersion><groupId>shop</groupId><artifactId>$name</artifactId>" +
                "<version>$version</version><packaging>pom</packaging>" +
                "<dependencyManagement><dependencies>$managed</dependencies></dependencyManagement></project>",
        )
    }

    private companion object {
        val EMPTY_ZIP = byteArrayOf(0x50, 0x4b, 5, 6) + ByteArray(18)
    }
}
