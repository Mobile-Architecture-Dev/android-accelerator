package com.androidaccelerator.p13.ch03.hilt

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import java.time.LocalTime
import javax.inject.Inject
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.coroutines.executeAsync

/** Only what's different in a test lives in here. */
@Module
@InstallIn(SingletonComponent::class)
object ServerModule {
    @Provides fun address(): HttpUrl = "https://tea.example.com/".toHttpUrl()
}

@Module
@InstallIn(SingletonComponent::class)
object ClockModule {
    @Provides fun clock(): Clock = Clock.systemDefaultZone()
}

class TeaShop @Inject constructor(private val address: HttpUrl, private val clock: Clock) {
    private val client = OkHttpClient()

    /** The menu comes from the server, but only while the shop is open. */
    suspend fun menu(): List<String> {
        if (LocalTime.now(clock).hour !in 9..17) return emptyList()
        return client.newCall(Request(address.resolve("menu")!!)).executeAsync().use { it.body.string().lines() }
    }
}
