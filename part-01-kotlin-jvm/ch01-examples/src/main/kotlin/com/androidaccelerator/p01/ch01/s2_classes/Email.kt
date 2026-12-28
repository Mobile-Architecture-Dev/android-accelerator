package com.androidaccelerator.p01.ch01.s2_classes

class Email private constructor(val value: String) {
    companion object {
        const val MAX_LENGTH = 254

        fun parse(raw: String): Email? {           // 👈 the only way in
            val trimmed = raw.trim()
            return if ('@' in trimmed && trimmed.length <= MAX_LENGTH) Email(trimmed) else null
        }
    }
}
