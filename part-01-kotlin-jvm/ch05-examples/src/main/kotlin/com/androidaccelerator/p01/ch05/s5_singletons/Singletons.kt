package com.androidaccelerator.p01.ch05.s5_singletons

object FeatureFlags {
    private val overrides = java.util.concurrent.ConcurrentHashMap<String, Boolean>()
    fun isOn(name: String): Boolean = overrides[name] ?: false
    fun override(name: String, value: Boolean) { overrides[name] = value }
}

class ImageCache private constructor() {
    companion object {
        val shared: ImageCache by lazy { ImageCache() }
    }
}

class OrderDatabase private constructor(val path: String) {
    companion object {
        @Volatile private var instance: OrderDatabase? = null      // 👈 @Volatile is part of the pattern

        fun get(path: String): OrderDatabase =
            instance ?: synchronized(this) {
                instance ?: OrderDatabase(path).also { instance = it }
            }
    }
}
