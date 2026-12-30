package com.androidaccelerator.p12.ch05

import android.nfc.cardemulation.HostApduService
import android.os.Bundle

/** The phone pretends to be a plastic card. The reader asks, and we answer. */
class LibraryCardService : HostApduService() {
    private val card = LibraryCard(number = { "LC-2048" })

    /** On the main thread, and the reader is waiting. So answer quickly. */
    override fun processCommandApdu(command: ByteArray, extras: Bundle?): ByteArray = card.answer(command)

    override fun onDeactivated(reason: Int) = card.reset()
}

/** The conversation, without Android. So it can be tested without a reader. */
class LibraryCard(private val number: () -> String) {
    private var selected = false

    fun answer(command: ByteArray): ByteArray = when {
        command.startsWith(SELECT) -> { selected = true; OK }
        !selected -> NOT_ALLOWED
        command.startsWith(READ_NUMBER) -> number().encodeToByteArray() + OK
        else -> UNKNOWN
    }

    fun reset() { selected = false }

    private fun ByteArray.startsWith(other: ByteArray) =
        size >= other.size && other.indices.all { this[it] == other[it] }

    companion object {
        val SELECT = bytes(0x00, 0xA4, 0x04, 0x00)
        val READ_NUMBER = bytes(0x80, 0x10)
        val OK = bytes(0x90, 0x00)          // every answer ends with two bytes for the status
        val NOT_ALLOWED = bytes(0x69, 0x85)
        val UNKNOWN = bytes(0x6D, 0x00)

        private fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }
    }
}
