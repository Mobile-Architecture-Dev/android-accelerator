package com.androidaccelerator.p04.ch05.night

import android.annotation.SuppressLint
import android.content.Context
import androidx.startup.AppInitializer
import androidx.startup.Initializer

class CrashInitializer : Initializer<Crash> {
    override fun create(context: Context) = Crash.apply { start() }
    override fun dependencies() = emptyList<Class<out Initializer<*>>>()
}

/** Analytics needs crash reports. The dependency says so, and not a number in the manifest. */
class AnalyticsInitializer : Initializer<Analytics> {
    override fun create(context: Context) = Analytics.apply { start() }
    override fun dependencies() = listOf(CrashInitializer::class.java)
}

/** Not in the manifest on purpose, so it only runs when the map is opened. */
@SuppressLint("EnsureInitializerMetadata")
class MapInitializer : Initializer<MapSdk> {
    override fun create(context: Context) = MapSdk.apply { start() }
    override fun dependencies() = emptyList<Class<out Initializer<*>>>()
}

fun openMap(context: Context): MapSdk = AppInitializer.getInstance(context).initializeComponent(MapInitializer::class.java)
