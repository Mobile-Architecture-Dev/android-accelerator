package com.androidaccelerator.p03.ch07.xray

import java.nio.ByteBuffer
import java.nio.ByteOrder.LITTLE_ENDIAN

const val PAGE_16_KB = 16 * 1024L
private const val PT_LOAD = 1

/** The alignment of each LOAD segment in a 64-bit library: 4096 is too small, 16384 is fine. */
fun loadAlignments(library: ByteArray): List<Long> {
    val b = ByteBuffer.wrap(library).order(LITTLE_ENDIAN)
    require(b.getInt(0) == 0x464c457f) { "not an ELF file" }      // 0x7f, 'E', 'L', 'F'
    require(b.get(4).toInt() == 2) { "not a 64-bit library" }
    val table = b.getLong(32).toInt()
    val entrySize = b.getShort(54).toInt()
    val count = b.getShort(56).toInt()
    return (0 until count).map { table + it * entrySize }
        .filter { b.getInt(it) == PT_LOAD }
        .map { b.getLong(it + 48) }
}

/** Everything that stops this APK from running on a device with 16 KB pages. */
fun pageProblems(entries: List<Entry>): List<String> = entries
    .filter { it.name.endsWith(".so") && (it.name.startsWith("lib/arm64-v8a/") || it.name.startsWith("lib/x86_64/")) }
    .flatMap { library ->
        buildList {
            val smallest = loadAlignments(library.bytes()).min()
            if (smallest < PAGE_16_KB) add("${library.name}: LOAD segment aligned to $smallest, rebuild the library")
            if (library.stored && library.dataOffset % PAGE_16_KB != 0L) add("${library.name}: wrong position in the APK, run zipalign -P 16")
        }
    }
