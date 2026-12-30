package com.androidaccelerator.p10.ch09.loader

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** TODO 1: the largest power of two that still leaves enough pixels for the view. */
fun sampleSize(source: Pair<Int, Int>, width: Int, height: Int): Int = 1

class ImageLoader(
    private val scope: CoroutineScope,            // main thread, with a SupervisorJob
    private val io: CoroutineDispatcher,
    private val decoding: CoroutineDispatcher,
    private val network: Network,
    private val decoder: Decoder,
    private val memory: MemoryCache,
    private val disk: DiskCache,
) {
    /** TODO 5: slots are reused. Who's still working for them? */
    fun into(slot: Slot, request: ImageRequest?) {
        if (request != null) scope.launch { slot.show(load(request)) }
    }

    /** TODO 4: memory, disk, network. And ten views with one address? */
    suspend fun load(request: ImageRequest): Picture = decoder.decode(request.url, network.fetch(request.url), sampleSize = 1)
}
