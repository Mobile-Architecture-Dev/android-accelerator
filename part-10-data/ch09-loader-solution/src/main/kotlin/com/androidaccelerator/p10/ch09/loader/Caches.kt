package com.androidaccelerator.p10.ch09.loader

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest

/** Decoded pictures, limited in bytes and not in pieces. */
class MemoryCache(private val maxBytes: Long) {
    private val map = LinkedHashMap<ImageRequest, Picture>(16, 0.75f, true) // 👈 true: in the order of use
    private var bytes = 0L

    @Synchronized fun get(key: ImageRequest): Picture? = map[key]
    @Synchronized fun put(key: ImageRequest, picture: Picture) {
        map.put(key, picture)?.let { bytes -= it.bytes }
        bytes += picture.bytes
        val oldest = map.entries.iterator()
        while (bytes > maxBytes && oldest.hasNext()) { bytes -= oldest.next().value.bytes; oldest.remove() }
    }
}

/** The files as they came. A file is there completely, or not at all. */
class DiskCache(private val folder: File) {
    init { folder.mkdirs() }

    fun get(url: String): ByteArray? = file(url).takeIf { it.exists() }?.readBytes()
    fun put(url: String, bytes: ByteArray) {
        val half = File.createTempFile("half", null, folder)
        half.writeBytes(bytes)
        Files.move(half.toPath(), file(url).toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING) // 👈
    }
    private fun file(url: String) = File(folder, MessageDigest.getInstance("SHA-256").digest(url.encodeToByteArray()).toHexString())
}
