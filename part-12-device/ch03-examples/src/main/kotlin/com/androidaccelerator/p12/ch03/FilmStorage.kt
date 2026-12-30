package com.androidaccelerator.p12.ch03

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.NoOpCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File

/** Two boxes: one throws old things away, the other one never does. One object each per process. */
@OptIn(UnstableApi::class)
object FilmStorage {
    private var streaming: Cache? = null
    private var downloads: Cache? = null

    /** What was watched a moment ago. The system may delete it. */
    @Synchronized fun streaming(context: Context): Cache = streaming ?: SimpleCache(
        File(context.cacheDir, "films"),
        LeastRecentlyUsedCacheEvictor(200L * 1024 * 1024),
        StandaloneDatabaseProvider(context.applicationContext),
    ).also { streaming = it }

    /** What the user downloaded. Only the user deletes it. */
    @Synchronized fun downloads(context: Context): Cache = downloads ?: SimpleCache(
        File(context.filesDir, "downloads"),
        NoOpCacheEvictor(),
        StandaloneDatabaseProvider(context.applicationContext),
    ).also { downloads = it }

    /** Looks into the downloads first, then into the cache, and only then into the network. */
    fun source(context: Context): CacheDataSource.Factory {
        val cached = CacheDataSource.Factory()
            .setCache(streaming(context))
            .setUpstreamDataSourceFactory(DefaultDataSource.Factory(context))
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
        return CacheDataSource.Factory()
            .setCache(downloads(context))
            .setUpstreamDataSourceFactory(cached)
            .setCacheWriteDataSinkFactory(null) // 👈 playing never writes into the downloads
    }
}
