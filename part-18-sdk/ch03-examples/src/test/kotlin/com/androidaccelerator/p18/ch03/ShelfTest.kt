package com.androidaccelerator.p18.ch03

import java.io.File
import java.util.zip.ZipFile
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** 18.3: we open the parcel before we send it. */
class ShelfTest {
    private val shelf = File(System.getProperty("shelf"))
    private fun inAar(name: String) = ZipFile(File(shelf, "parcel-2.4.0.aar")).use { zip -> zip.getInputStream(zip.getEntry(name)).reader().readText() }
    private fun manifest(flavor: String) = File(System.getProperty(flavor)).walk().first { it.name == "AndroidManifest.xml" }.readText()

    @Test
    fun `what's in the AAR`() {
        val names = ZipFile(File(shelf, "parcel-2.4.0.aar")).use { zip -> zip.entries().asSequence().map { "${it.name} ${it.size}" }.toList() }
        println(names.joinToString("\n"))
        assertContains(inAar("proguard.txt"), "ParcelJson")
        assertContains(inAar("public.txt"), "parcel_on_its_way")
        assertFalse("parcel_internal_debug" in inAar("public.txt"))
        println(inAar("META-INF/com/android/build/gradle/aar-metadata.properties"))
        assertContains(inAar("META-INF/com/android/build/gradle/aar-metadata.properties"), "minCompileSdk=35")
    }

    @Test
    fun `what lies next to it`() {
        println(shelf.list()!!.filterNot { it.endsWith("sha1") || it.endsWith("md5") || it.endsWith("sha256") || it.endsWith("sha512") }.sorted())
        assertTrue(File(shelf, "parcel-2.4.0-sources.jar").exists())
    }

    @Test
    fun `api is compile, and implementation is runtime`() {
        val pom = File(shelf, "parcel-2.4.0.pom").readText().replace(Regex("\\s+"), "")
        println(Regex("<artifactId>([^<]+)</artifactId><version>([^<]+)</version><scope>([^<]+)</scope>").findAll(pom).map { it.groupValues.drop(1) }.toList())
        assertContains(pom, "<artifactId>gson</artifactId><version>2.15.0</version><scope>runtime</scope>")
        assertTrue(Regex("<artifactId>kotlinx-coroutines-core[^<]*</artifactId><version>[^<]+</version><scope>compile</scope>").containsMatchIn(pom))
    }

    @Test
    fun `the module file knows variants`() {
        val module = File(shelf, "parcel-2.4.0.module").readText()
        println(Regex("\"name\": \"(release[^\"]+)\"").findAll(module).map { it.groupValues[1] }.toList())
        assertContains(module, "org.gradle.usage")
    }

    @Test
    fun `a BOM is only a list`() {
        assertEquals(listOf("parcel-bom-2027.01.00.module", "parcel-bom-2027.01.00.pom"),
            File(System.getProperty("bom")).list()!!.filter { it.endsWith("pom") || it.endsWith("module") || it.endsWith("jar") }.sorted())
    }

    @Test
    fun `our manifest moves into every app`() {
        for (surprise in listOf("ACCESS_COARSE_LOCATION", "ParcelStarter")) {
            assertContains(manifest("trusting"), surprise)
            assertFalse(surprise in manifest("careful"))
        }
        assertContains(manifest("careful"), "android.permission.INTERNET")
    }
}
