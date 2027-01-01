package com.example.city.net

class Net {
    /** Version 2.0: with a timeout. The old function is gone. */
    fun get(path: String, seconds: Int): String = "200 $path in ${seconds}s"
}
