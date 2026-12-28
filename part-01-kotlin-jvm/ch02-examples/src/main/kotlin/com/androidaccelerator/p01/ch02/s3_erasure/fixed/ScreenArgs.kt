package com.androidaccelerator.p01.ch02.s3_erasure.fixed

class ScreenArgs(private val values: Map<String, Any?>) {
    fun stringList(key: String): List<String>? {
        val raw = values[key] ?: return null
        require(raw is List<*>) { "$key: expected a list, got ${raw::class.simpleName}" }
        return raw.map { item ->
            requireNotNull(item as? String) { "$key: expected strings, found $item" }
        }
    }
}
