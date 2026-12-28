package com.androidaccelerator.p03.ch07.xray

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder.LITTLE_ENDIAN
import java.util.zip.ZipFile

/** One file in the APK. [dataOffset] is the position of its first byte in the APK. */
class Entry(val name: String, val size: Long, val packedSize: Long, val stored: Boolean, val dataOffset: Long, val bytes: () -> ByteArray)

/** Reads the list of files. `ZipFile` doesn't tell us the offsets, so we read those from the ZIP directory ourselves. */
fun <T> readApk(apk: File, block: (List<Entry>) -> T): T = ZipFile(apk).use { zip ->
    val offsets = dataOffsets(apk)
    block(zip.entries().asSequence().filterNot { it.isDirectory }.map { e ->
        Entry(e.name, e.size, e.compressedSize, e.method == 0, offsets.getValue(e.name)) { zip.getInputStream(e).readBytes() }
    }.toList())
}

private fun dataOffsets(apk: File): Map<String, Long> {
    val b = ByteBuffer.wrap(apk.readBytes()).order(LITTLE_ENDIAN)
    val end = (b.limit() - 22 downTo 0).first { b.getInt(it) == 0x06054b50 }      // "end of central directory"
    var at = b.getInt(end + 16)
    return (1..b.getShort(end + 10).toInt()).associate {
        val nameLength = b.getShort(at + 28).toInt()
        val name = String(b.array(), at + 46, nameLength)
        val local = b.getInt(at + 42)
        at += 46 + nameLength + b.getShort(at + 30) + b.getShort(at + 32)
        name to local + 30L + b.getShort(local + 26) + b.getShort(local + 28)      // skip the local header, its name and the padding
    }
}
