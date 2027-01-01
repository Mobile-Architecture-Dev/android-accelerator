package com.androidaccelerator.p18.stowaway

import java.io.File
import java.net.URLClassLoader
import java.util.zip.ZipFile
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** 18.3.4: what relocation does to a JAR. */
class StowawayTest {
    private val fat = File(System.getProperty("fat"))
    private val thin = File(System.getProperty("thin"))
    private fun classes(jar: File) = ZipFile(jar).use { zip -> zip.entries().asSequence().map { it.name }.filter { it.endsWith(".class") }.toList() }

    @Test
    fun `the copy has another name, and our code uses it`() {
        val names = classes(fat)
        println("thin ${thin.length() / 1024} KB, fat ${fat.length() / 1024} KB, ${names.count { "shaded" in it }} classes of Gson")
        assertTrue(names.none { it.startsWith("com/google/gson/") })
        assertContains(names, "com/androidaccelerator/p18/stowaway/shaded/gson/Gson.class")
        // No Gson in sight, apart from the one on board.
        val kotlin = Unit::class.java.protectionDomain.codeSource.location
        URLClassLoader(arrayOf(fat.toURI().toURL(), kotlin), ClassLoader.getPlatformClassLoader()).use { loader ->
            val labels = loader.loadClass("com.androidaccelerator.p18.stowaway.Labels")
            assertEquals("Oslo", labels.getMethod("city", String::class.java).invoke(labels.getField("INSTANCE").get(null), """{"city":"Oslo"}"""))
        }
    }

    @Test
    fun `the keep rules of the copy still talk about the old name`() {
        val rules = ZipFile(fat).use { zip ->
            zip.entries().asSequence().filter { it.name.startsWith("META-INF/proguard") }.joinToString("\n") { zip.getInputStream(it).reader().readText() }
        }
        println("rules on board: " + rules.lines().filter { "class" in it && "gson" in it }.take(2))
        assertFalse("shaded" in rules)
    }
}
