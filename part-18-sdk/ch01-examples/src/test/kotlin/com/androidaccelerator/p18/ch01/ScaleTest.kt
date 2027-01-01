package com.androidaccelerator.p18.ch01

import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.extension
import kotlin.streams.asSequence
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** 18.1.1: the number on the website, and the number in your app. */
class ScaleTest {
    private fun all(name: String) = System.getProperty("candidate.$name").split(File.pathSeparator).map(Path::of)
    private fun isKotlin(jar: Path) = "kotlin-stdlib" in jar.toString()
    /** Without Kotlin's standard library. An app has that one anyway. */
    private fun jars(name: String) = all(name).filterNot(::isKotlin)
    private val classes = Files.walk(Path.of(WithGson::class.java.protectionDomain.codeSource.location.toURI()))
        .use { all -> all.asSequence().filter { it.extension == "class" && it.toString().contains("p18") && "Scale" !in it.toString() }.toList() }
    private val kotlin = all("serialization").filter(::isKotlin)

    private fun show(name: String, w: Weight) =
        println("%-26s %2d files  %5d KB jar  %5d KB dex  %6d methods".format(name, w.files, w.jarBytes / 1024, w.dexBytes / 1024, w.methodReferences))

    @Test
    fun `all of them do the same job`() {
        listOf(WithGson.run(), WithMoshi.run(), WithSerialization.run(), WithNothing.run()).forEach { assertEquals("no onions", it) }
    }

    @Test
    fun `the whole library, without shrinking`() {
        val weights = listOf("gson", "moshi", "serialization", "okhttp", "ktor").associateWith { Scale.whole(jars(it)) }
        weights.forEach { (name, w) -> show("$name, whole", w) }
        assertTrue(weights.getValue("ktor").files > weights.getValue("okhttp").files)
    }

    @Test
    fun `what one call costs after R8`() {
        val p = "com.androidaccelerator.p18.ch01"
        val zero = Scale.used(kotlin, classes.filter { "WithNothing" in it.toString() }, "$p.WithNothing")
        show("nothing", zero)
        fun cost(name: String, entry: String, model: String) =
            Scale.used(jars(name) + kotlin, classes.filter { entry in it.toString() || model in it.toString() }, "$p.$entry").also { show("$name, one call", it) }
        val gson = cost("gson", "WithGson", "GsonOrder")
        val moshi = cost("moshi", "WithMoshi", "MoshiOrder")
        val serialization = cost("serialization", "WithSerialization", "PlainOrder")
        assertTrue(zero.dexBytes < 2_000)
        assertTrue(gson.dexBytes < moshi.dexBytes) // Moshi with reflection brings kotlin-reflect.
        assertTrue(serialization.dexBytes < moshi.dexBytes)
    }
}
