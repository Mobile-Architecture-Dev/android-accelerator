package com.androidaccelerator.p10.ch09.loader

import java.util.WeakHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** The largest power of two that still leaves enough pixels for the view. */
fun sampleSize(source: Pair<Int, Int>, width: Int, height: Int): Int {
    var size = 1
    while (source.first / (size * 2) >= width && source.second / (size * 2) >= height) size *= 2
    return size
}

class ImageLoader(
    private val scope: CoroutineScope,            // main thread, with a SupervisorJob
    private val io: CoroutineDispatcher,
    private val decoding: CoroutineDispatcher,    // e.g. Dispatchers.Default.limitedParallelism(4)
    private val network: Network,
    private val decoder: Decoder,
    private val memory: MemoryCache,
    private val disk: DiskCache,
) {
    private val slots = WeakHashMap<Slot, Job>()  // main thread only
    private val downloads = mutableMapOf<String, Deferred<ByteArray>>()
    private val mutex = Mutex()

    /** For lists: call it as often as the slot is reused. null: nothing to show any more. */
    fun into(slot: Slot, request: ImageRequest?) {
        slots.remove(slot)?.cancel()              // 👈 first the old one. Otherwise, the wrong face
        val hit = request?.let(memory::get)
        slot.show(hit)                            // same frame: no flicker, and no old picture
        if (request == null || hit != null) return
        slots[slot] = scope.launch {
            try { slot.show(load(request)) } catch (e: CancellationException) { throw e } catch (e: Exception) { slot.show(null) }
        }
    }

    suspend fun load(request: ImageRequest): Picture {
        memory.get(request)?.let { return it }
        val file = withContext(io) { disk.get(request.url) } ?: download(request.url)
        return withContext(decoding) {
            decoder.decode(request.url, file, sampleSize(decoder.size(file), request.width, request.height))
        }.also { memory.put(request, it) }
    }

    /** One per address, no matter how many want it. It goes on if one of them leaves, so the bytes aren't wasted. */
    private suspend fun download(url: String): ByteArray = mutex.withLock {
        downloads.getOrPut(url) {
            scope.async(io, CoroutineStart.LAZY) {
                try { network.fetch(url).also { disk.put(url, it) } } finally { withContext(NonCancellable) { mutex.withLock { downloads -= url } } }
            }
        }
    }.await()
}
