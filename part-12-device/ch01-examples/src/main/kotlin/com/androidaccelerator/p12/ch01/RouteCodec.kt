package com.androidaccelerator.p12.ch01

import java.io.ByteArrayOutputStream
import kotlin.math.roundToLong

data class Stop(val latitude: Double, val longitude: Double, val atMs: Long)

/** Only the difference to the position before. Small numbers need few bytes. */
fun List<Stop>.toBytes(): ByteArray {
    val out = ByteArrayOutputStream()
    var lat = 0L; var lon = 0L; var time = 0L
    for (stop in this) {
        val newLat = (stop.latitude * 100_000).roundToLong() // 👈 5 decimals are about 1 meter
        val newLon = (stop.longitude * 100_000).roundToLong()
        val newTime = stop.atMs / 1000
        out.number(newLat - lat); out.number(newLon - lon); out.number(newTime - time)
        lat = newLat; lon = newLon; time = newTime
    }
    return out.toByteArray()
}

/** 7 bits per byte. The 8th says "there is more". Zigzag: small negative numbers stay small. */
private fun ByteArrayOutputStream.number(value: Long) {
    var rest = (value shl 1) xor (value shr 63)
    while (rest > 0x7F) { write((rest and 0x7F or 0x80).toInt()); rest = rest ushr 7 }
    write(rest.toInt())
}
