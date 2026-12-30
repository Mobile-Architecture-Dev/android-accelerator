package com.androidaccelerator.p13.ch03.hilt

import dagger.Module
import dagger.Provides
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.HttpUrl
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** For all tests in this module: the shop talks to a server on this computer. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [ServerModule::class])
object LocalServerModule {
    @Provides @Singleton fun server() = MockWebServer().apply { start() }
    @Provides fun address(server: MockWebServer): HttpUrl = server.url("/")
}

@HiltAndroidTest
@UninstallModules(ClockModule::class) // 👈 only for this class
@RunWith(RobolectricTestRunner::class)
class TeaShopTest {
    @get:Rule val hilt = HiltAndroidRule(this)

    @BindValue @JvmField var clock: Clock = Clock.fixed(Instant.parse("2027-03-05T10:00:00Z"), ZoneOffset.UTC)
    @Inject lateinit var server: MockWebServer
    @Inject lateinit var shop: TeaShop

    @Before fun setUp() = hilt.inject()

    @Test fun `the real shop, the real HTTP client, and a server of our own`() = runBlocking {
        server.enqueue(MockResponse(body = "Assam\nOolong"))
        assertEquals(listOf("Assam", "Oolong"), shop.menu())
        assertEquals("/menu", server.takeRequest().target)
    }

    @Test fun `every test gets its own server`() = runBlocking {
        server.enqueue(MockResponse(body = "Mint"))
        assertEquals(listOf("Mint"), shop.menu())
        assertEquals(1, server.requestCount)
    }
}
