package com.androidaccelerator.p10.ch09.pictures

import android.content.Context
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache
import coil3.request.crossfade

@Composable
fun Avatar(url: String?, name: String, modifier: Modifier = Modifier) {
    val gray = ColorPainter(MaterialTheme.colorScheme.surfaceVariant)
    AsyncImage(
        model = url,
        contentDescription = "Photo of $name",
        placeholder = gray,
        error = gray,
        contentScale = ContentScale.Crop,
        modifier = modifier.size(48.dp).clip(CircleShape), // 👈 a fixed size: Coil decodes for 48 dp, not for the file
    )
}

/** One per app, shared by everybody: one memory cache, one disk cache. */
fun imageLoader(context: Context): ImageLoader = ImageLoader.Builder(context)
    .memoryCache { MemoryCache.Builder().maxSizePercent(context, 0.20).build() }
    .diskCache { DiskCache.Builder().directory(context.cacheDir.resolve("images")).maxSizeBytes(100L * 1024 * 1024).build() }
    .crossfade(true)
    .build()
