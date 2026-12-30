package com.androidaccelerator.p14.ch08.scale

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ScaleTest {
    private val scale: Scale = SuitcaseScale()
    private val roomy = Budget(allowedGrowth = 1_000_000, max = 100_000_000)
    private fun apk(vararg files: Pair<String, ByteArray>): File = File.createTempFile("app", ".apk").apply {
        deleteOnExit()
        ZipOutputStream(outputStream()).use { zip -> files.forEach { (name, bytes) -> zip.putNextEntry(ZipEntry(name)); zip.write(bytes); zip.closeEntry() } }
    }
    private fun items(vararg sizes: Pair<String, Long>, kind: Kind = Kind.CODE) = sizes.map { Item(it.first, kind, it.second) }

    @Test fun `everything has its compartment`() {
        val kinds = scale.unpack(apk(*listOf("classes.dex", "classes2.dex", "lib/arm64-v8a/libcam.so", "res/a.webp", "resources.arsc", "assets/font.ttf", "AndroidManifest.xml").map { it to ByteArray(9) }.toTypedArray()))
        assertEquals(listOf(Kind.CODE, Kind.CODE, Kind.NATIVE, Kind.RESOURCES, Kind.RESOURCES, Kind.ASSETS, Kind.OTHER), kinds.map { it.kind })
    }

    @Test fun `what counts is the size in the suitcase`() =
        assertTrue(scale.unpack(apk("assets/zeros.bin" to ByteArray(1_000_000))).single().packed < 5_000)

    @Test fun `a small change is fine`() {
        val verdict = scale.compare(items("classes.dex" to 5_000), items("classes.dex" to 5_100), roomy)
        assertTrue(verdict.ok); assertEquals(5_100, verdict.after)
    }

    @Test fun `too much at once, with the culprit first`() {
        val before = items("classes.dex" to 5_000L)
        val after = items("classes.dex" to 5_100L) + items("lib/arm64-v8a/libpdf.so" to 9_000L, kind = Kind.NATIVE)
        val verdict = scale.compare(before, after, Budget(allowedGrowth = 2_000, max = 1_000_000))
        assertEquals(false, verdict.ok)
        assertEquals("lib/arm64-v8a/libpdf.so", verdict.biggest.first().path)
        assertEquals(mapOf(Kind.CODE to 100L, Kind.NATIVE to 9_000L), verdict.byKind)
        assertTrue("9100" in verdict.reasons.single())
    }

    @Test fun `many small steps end at the same wall`() {
        val verdict = scale.compare(items("classes.dex" to 9_990), items("classes.dex" to 10_010), Budget(allowedGrowth = 100, max = 10_000))
        assertEquals(false, verdict.ok); assertTrue("10000" in verdict.reasons.single())
    }

    @Test fun `whoever makes it smaller never gets a red light`() =
        assertTrue(scale.compare(items("classes.dex" to 20_000), items("classes.dex" to 15_000), Budget(allowedGrowth = 100, max = 10_000)).ok)

    @Test fun `what's gone isn't among the biggest`() {
        val verdict = scale.compare(items("old.bin" to 900, "a.bin" to 10), items("a.bin" to 30), roomy)
        assertEquals(listOf(Change("a.bin", 10, 30)), verdict.biggest); assertEquals(30, verdict.after)
    }

    @Test fun `twins`() {
        val logo = ByteArray(500) { it.toByte() }
        val apk = apk("res/logo.png" to logo, "assets/icon.png" to logo, "res/other.png" to logo.reversedArray(), "a.empty" to ByteArray(0), "b.empty" to ByteArray(0))
        assertEquals(listOf(listOf("assets/icon.png", "res/logo.png")), scale.twins(apk))
    }
}
