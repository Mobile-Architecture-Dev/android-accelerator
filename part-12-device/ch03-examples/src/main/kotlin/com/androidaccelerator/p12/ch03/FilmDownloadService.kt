package com.androidaccelerator.p12.ch03

import android.app.Notification
import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadNotificationHelper
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import androidx.media3.exoplayer.scheduler.Requirements
import androidx.media3.exoplayer.scheduler.Scheduler
import java.util.concurrent.Executors

@OptIn(UnstableApi::class)
class FilmDownloadService : DownloadService(
    /* foregroundNotificationId = */ 12, DEFAULT_FOREGROUND_NOTIFICATION_UPDATE_INTERVAL, "downloads", R.string.p12_downloads, 0,
) {
    override fun getDownloadManager(): DownloadManager = manager(this)

    override fun getScheduler(): Scheduler? = null

    override fun getForegroundNotification(downloads: List<Download>, notMetRequirements: Int): Notification =
        DownloadNotificationHelper(this, "downloads")
            .buildProgressNotification(this, R.drawable.p12_ic_film, null, null, downloads, notMetRequirements)

    companion object {
        private var manager: DownloadManager? = null

        @Synchronized private fun manager(context: Context): DownloadManager = manager ?: DownloadManager(
            context.applicationContext,
            StandaloneDatabaseProvider(context.applicationContext),
            FilmStorage.downloads(context),
            DefaultHttpDataSource.Factory(),
            Executors.newFixedThreadPool(3),
        ).apply {
            requirements = Requirements(Requirements.NETWORK_UNMETERED)
            maxParallelDownloads = 2
        }.also { manager = it }

        fun download(context: Context, filmId: String, uri: Uri) = sendAddDownload(
            context, FilmDownloadService::class.java, DownloadRequest.Builder(filmId, uri).build(), /* foreground = */ true,
        )
    }
}
