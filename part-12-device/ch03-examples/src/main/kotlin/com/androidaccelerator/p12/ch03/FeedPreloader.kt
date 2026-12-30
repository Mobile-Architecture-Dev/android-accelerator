package com.androidaccelerator.p12.ch03

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.preload.DefaultPreloadManager
import androidx.media3.exoplayer.source.preload.DefaultPreloadManager.PreloadStatus
import androidx.media3.exoplayer.source.preload.TargetPreloadStatusControl
import kotlin.math.abs

/** Loads the beginning of the neighbors, so that the next film starts at once. */
@OptIn(UnstableApi::class)
class FeedPreloader(context: Context, films: List<MediaItem>) {
    private var page = 0

    private val howMuch = TargetPreloadStatusControl<Int, PreloadStatus> { index ->
        when (index - page) {
            1 -> PreloadStatus.specifiedRangeLoaded(3_000)   // next: 3 seconds in memory
            -1 -> PreloadStatus.specifiedRangeLoaded(1_000)  // the way back
            2, 3 -> PreloadStatus.specifiedRangeCached(3_000) // later: only on the disk
            else -> PreloadStatus.PRELOAD_STATUS_NOT_PRELOADED
        }
    }

    private val builder = DefaultPreloadManager.Builder(context, howMuch)
        .setCache(FilmStorage.streaming(context))

    /** 👈 From the same builder, so that players and preloader share threads and memory. */
    val player: ExoPlayer = builder.buildExoPlayer()
    private val manager = builder.build()

    init {
        manager.addMediaItems(films, films.indices.toList())
        manager.invalidate()
    }

    fun show(film: MediaItem, index: Int) {
        page = index
        manager.setCurrentPlayingIndex(index)
        manager.invalidate()
        manager.getMediaSource(film)?.let(player::setMediaSource) ?: player.setMediaItem(film)
        player.prepare()
        player.play()
    }

    fun close() {
        player.release()
        manager.release()
    }
}

/** How many players can be alive? The decoder says less than you hope. */
internal fun neighbors(page: Int, count: Int, radius: Int): List<Int> =
    (0 until count).filter { abs(it - page) <= radius }.sortedBy { abs(it - page) }
