package com.androidaccelerator.p01.ch03.s1_functions

fun <T> retry(times: Int, shouldRetry: (Exception) -> Boolean = { true }, block: (attempt: Int) -> T): T {
    for (attempt in 1 until times) {
        try {
            return block(attempt)
        } catch (e: Exception) {
            if (!shouldRetry(e)) throw e
        }
    }
    return block(times)                 // last try: let the exception out
}
