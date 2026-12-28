package com.androidaccelerator.p02.ch04.s7_callback.fixed

import com.androidaccelerator.p02.ch04.s7_callback.PriceListener
import com.androidaccelerator.p02.ch04.s7_callback.PriceSdk
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

fun PriceSdk.prices(): Flow<Int> = callbackFlow {
    val listener = PriceListener { cents -> trySend(cents) }
    register(listener)
    awaitClose { unregister(listener) }
}.conflate()                                 // only the newest price matters
