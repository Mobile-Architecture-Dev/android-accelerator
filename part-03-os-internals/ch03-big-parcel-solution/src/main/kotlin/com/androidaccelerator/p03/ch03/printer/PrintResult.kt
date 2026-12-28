package com.androidaccelerator.p03.ch03.printer

import java.util.zip.CRC32

sealed interface PrintResult {
    data class Printed(val checksum: Long) : PrintResult
    data object TooLarge : PrintResult
    data object PrinterGone : PrintResult
}

fun checksum(photo: ByteArray): Long = CRC32().apply { update(photo) }.value
