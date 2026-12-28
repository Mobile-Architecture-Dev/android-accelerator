package com.androidaccelerator.p02.ch04.s7_callback.buggy

import com.androidaccelerator.p02.ch04.s7_callback.PriceListener
import com.androidaccelerator.p02.ch04.s7_callback.PriceSdk
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

fun PriceSdk.prices(): Flow<Int> = callbackFlow {
    val listener = PriceListener { cents -> trySendBlocking(cents) }
    register(listener)
    awaitCancellation()
}
