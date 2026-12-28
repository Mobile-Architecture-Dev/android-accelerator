package com.androidaccelerator.p03.ch07.xray

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder.LITTLE_ENDIAN
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class XrayTest {
    /** A tiny 64-bit library: a header and one table entry per segment. A segment is a type and an alignment. */
    private fun library(vararg segments: Pair<Int, Long>): ByteArray {
        val b = ByteBuffer.allocate(64 + 56 * segments.size).order(LITTLE_ENDIAN)
        b.putInt(0, 0x464c457f).put(4, 2).putLong(32, 64).putShort(54, 56).putShort(56, segments.size.toShort())
        segments.forEachIndexed { i, (type, alignment) -> b.putInt(64 + i * 56, type).putLong(64 + i * 56 + 48, alignment) }
        return b.array()
    }

    private val good = library(6 to 8L, 1 to 0x4000L, 1 to 0x4000L)
    private val old = library(6 to 8L, 1 to 0x4000L, 1 to 0x1000L)

    private fun entry(name: String, bytes: ByteArray = ByteArray(0), packedSize: Long = 10, stored: Boolean = true, offset: Long = 0) =
        Entry(name, bytes.size.toLong(), packedSize, stored, offset) { bytes }

    @Test fun partA_every_file_has_its_place() {
        val expected = mapOf(
            "classes.dex" to Content.CODE, "classes12.dex" to Content.CODE, "assets/plugin/classes.dex" to Content.ASSETS,
            "lib/arm64-v8a/libmap.so" to Content.NATIVE, "resources.arsc" to Content.RESOURCE_TABLE, "res/drawable/icon.png" to Content.RESOURCES,
            "AndroidManifest.xml" to Content.MANIFEST, "META-INF/MANIFEST.MF" to Content.SIGNATURE_V1, "META-INF/CERT.RSA" to Content.SIGNATURE_V1,
            "META-INF/services/some.Factory" to Content.OTHER, "kotlin/kotlin.kotlin_builtins" to Content.OTHER,
        )
        assertEquals(expected, expected.mapValues { contentOf(it.key) })
    }

    @Test fun partA_sizes_are_added_up() =
        assertEquals(mapOf(Content.CODE to 30L, Content.MANIFEST to 10L), weigh(listOf(entry("classes.dex"), entry("classes2.dex", packedSize = 20), entry("AndroidManifest.xml"))))

    @Test fun partB_only_LOAD_segments_count() {
        assertEquals(listOf(0x4000L, 0x4000L), loadAlignments(good))
        assertEquals(listOf(0x4000L, 0x1000L), loadAlignments(old))
    }

    @Test fun partC_a_good_library_is_fine() = assertEquals(emptyList(), pageProblems(listOf(entry("lib/arm64-v8a/libmap.so", good, offset = 0x8000), entry("classes.dex"))))

    @Test fun partC_an_old_library_has_to_be_rebuilt() {
        val problem = pageProblems(listOf(entry("lib/x86_64/libmap.so", old))).single()
        assertContains(problem, "lib/x86_64/libmap.so")
        assertContains(problem, "4096")
    }

    @Test fun partC_the_position_in_the_APK_counts_only_without_compression() {
        assertContains(pageProblems(listOf(entry("lib/arm64-v8a/libmap.so", good, offset = 0x1000))).single(), "zipalign")
        assertEquals(emptyList(), pageProblems(listOf(entry("lib/arm64-v8a/libmap.so", good, offset = 0x1001, stored = false))))
    }

    @Test fun partC_32_bit_libraries_are_not_affected() = assertEquals(emptyList(), pageProblems(listOf(entry("lib/armeabi-v7a/libmap.so", "32 bit".toByteArray(), offset = 1))))

    @Test fun it_works_with_a_real_zip() {
        val apk = File.createTempFile("xray", ".apk").apply { deleteOnExit() }
        ZipOutputStream(apk.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("classes.dex")); zip.write(ByteArray(5000)); zip.closeEntry()
            zip.putNextEntry(ZipEntry("lib/arm64-v8a/libmap.so").apply {
                method = ZipEntry.STORED; size = old.size.toLong(); crc = CRC32().apply { update(old) }.value
            })
            zip.write(old); zip.closeEntry()
        }
        val problems = readApk(apk) { entries ->
            val library = entries.single { it.name.endsWith(".so") }
            assertEquals(old.toList(), apk.readBytes().drop(library.dataOffset.toInt()).take(old.size))
            pageProblems(entries)
        }
        assertEquals(2, problems.size)      // built for 4 KB, and in the wrong position
    }
}
