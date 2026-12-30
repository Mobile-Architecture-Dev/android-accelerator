package com.androidaccelerator.p16.guarded

import android.app.Activity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TrackingActivity : Activity()

/** From 2021. Its sin is in `lint-baseline.xml`. */
class OldRepository {
    suspend fun load(): Int = withContext(Dispatchers.IO) { 1 }
}

class NewRepository(private val io: CoroutineDispatcher = Dispatchers.IO) {
    suspend fun load(): Int = withContext(io) { 1 }
}
