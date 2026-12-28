package com.androidaccelerator.p03.ch05

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder.LITTLE_ENDIAN
import java.util.zip.ZipFile

/** The first bytes of a DEX file say how many of everything there are. */
data class DexHeader(val version: String, val strings: Int, val types: Int, val fields: Int, val methods: Int, val classes: Int)

fun readDexHeader(dex: ByteArray): DexHeader {
    require(String(dex, 0, 4) == "dex\n") { "Not a DEX file" }
    val header = ByteBuffer.wrap(dex).order(LITTLE_ENDIAN)
    return DexHeader(
        version = String(dex, 4, 3),
        strings = header.getInt(0x38),
        types = header.getInt(0x40),
        fields = header.getInt(0x50),
        methods = header.getInt(0x58),        // at most 65,536 of them can be called
        classes = header.getInt(0x60),
    )
}

fun dexFiles(apk: File): Map<String, DexHeader> = ZipFile(apk).use { zip ->
    zip.entries().asSequence()
        .filter { it.name.matches(Regex("classes\\d*\\.dex")) }
        .associate { it.name to readDexHeader(zip.getInputStream(it).readBytes()) }
}
