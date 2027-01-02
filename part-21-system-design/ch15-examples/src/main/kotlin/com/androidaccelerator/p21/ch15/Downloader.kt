package com.androidaccelerator.p21.ch15

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

enum class Priority { LOW, NORMAL, HIGH }
enum class State { WAITING, RUNNING, PAUSED, DONE, FAILED }

/** Who may go now? A few at a time, the important ones first, and never all for one server. */
class Downloader(
    private val scope: CoroutineScope,
    private val maxRunning: Int,
    private val maxPerHost: Int,
    private val transfer: suspend (url: String) -> Unit,
) {
    private class Item(val url: String, val priority: Priority, val order: Int, var state: State = State.WAITING, var job: Job? = null) {
        val host = url.substringAfter("://").substringBefore('/')
    }

    private val items = linkedMapOf<String, Item>()

    fun state(url: String): State? = items[url]?.state

    fun enqueue(url: String, priority: Priority = Priority.NORMAL) {
        items.getOrPut(url) { Item(url, priority, items.size) }
        startWhatFits()
    }

    fun pause(url: String) {
        val item = items[url]?.takeIf { it.state == State.WAITING || it.state == State.RUNNING } ?: return
        item.state = State.PAUSED
        item.job?.cancel()
        startWhatFits()
    }

    fun resume(url: String) {
        val item = items[url]?.takeIf { it.state == State.PAUSED || it.state == State.FAILED } ?: return
        item.state = State.WAITING
        startWhatFits()
    }

    private fun startWhatFits() {
        val waiting = items.values.filter { it.state == State.WAITING }
            .sortedWith(compareByDescending<Item> { it.priority }.thenBy { it.order })
        for (item in waiting) {
            val running = items.values.filter { it.state == State.RUNNING }
            if (running.size >= maxRunning) return
            if (running.count { it.host == item.host } < maxPerHost) start(item)
        }
    }

    private fun start(item: Item) {
        item.state = State.RUNNING
        item.job = scope.launch {
            val end = try {
                transfer(item.url)
                State.DONE
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                State.FAILED
            }
            item.state = end
            startWhatFits()
        }
    }
}
