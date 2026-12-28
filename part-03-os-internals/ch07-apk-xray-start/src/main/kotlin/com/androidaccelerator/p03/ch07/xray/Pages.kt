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
    // TODO Part B: the header says where the table of segments is (byte 32, a long),
    //  how large an entry is (byte 54, a short), and how many there are (byte 56, a short).
    //  In an entry, the type is at byte 0 (an int), and the alignment at byte 48 (a long).
    return emptyList()
}

/** Everything that stops this APK from running on a device with 16 KB pages. */
fun pageProblems(entries: List<Entry>): List<String> {
    // TODO Part C: check every 64-bit library in lib/, twice. Is the library built for 16 KB?
    //  And if it's stored without compression: does it start at a multiple of 16 KB in the APK?
    return emptyList()
}
