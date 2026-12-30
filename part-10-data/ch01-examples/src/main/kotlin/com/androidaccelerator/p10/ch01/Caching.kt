package com.androidaccelerator.p10.ch01

import java.io.File
import okhttp3.Cache
import okhttp3.OkHttpClient

/** One line switches on everything that 10.1.3 describes. */
fun cachingClient(directory: File) = OkHttpClient.Builder()
    .cache(Cache(directory, maxSize = 20L * 1024 * 1024)) // 👈 without it, OkHttp caches nothing
    .build()
