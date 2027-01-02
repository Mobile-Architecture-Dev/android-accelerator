package com.androidaccelerator.p21.ch15

/** What we know about the half file on the disk. */
data class Part(val bytes: Long, val etag: String?)

fun headersFor(part: Part): Map<String, String> = when {
    part.bytes == 0L -> emptyMap()
    part.etag == null -> emptyMap() // nobody knows if it's still the same file: from the beginning
    else -> mapOf("Range" to "bytes=${part.bytes}-", "If-Range" to part.etag)
}

enum class Write { APPEND, START_OVER, ALREADY_COMPLETE, ERROR }

/** 206: here's the rest. 200: the file has changed, here's all of it. */
fun whatToDo(status: Int, part: Part, rangeStart: Long?, totalBytes: Long?): Write = when {
    status == 206 && rangeStart == part.bytes -> Write.APPEND
    status == 200 -> Write.START_OVER
    status == 416 && totalBytes == part.bytes -> Write.ALREADY_COMPLETE
    status == 416 -> Write.START_OVER
    else -> Write.ERROR
}
