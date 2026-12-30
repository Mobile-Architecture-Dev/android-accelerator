package com.androidaccelerator.p12.ch02

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL
import android.net.NetworkCapabilities.NET_CAPABILITY_NOT_METERED
import android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowNetworkCapabilities

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ConnectionTest {
    private val manager = RuntimeEnvironment.getApplication()
        .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private fun capabilities(vararg has: Int): NetworkCapabilities =
        ShadowNetworkCapabilities.newInstance().also { caps -> has.forEach { shadowOf(caps).addCapability(it) } }

    @Test fun `follows the network from the sign-in page to the internet`() = runTest {
        val seen = mutableListOf<Connection?>()
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { manager.connection().collect { seen += it } }
        val callback = shadowOf(manager).networkCallbacks.single()
        val network = manager.activeNetwork!!

        callback.onCapabilitiesChanged(network, capabilities(NET_CAPABILITY_CAPTIVE_PORTAL, NET_CAPABILITY_NOT_METERED))
        assertTrue(seen.last()!!.signInPage)
        callback.onCapabilitiesChanged(network, capabilities(NET_CAPABILITY_VALIDATED, NET_CAPABILITY_NOT_METERED))
        assertEquals(Connection(network, validated = true, signInPage = false, metered = false), seen.last())
        callback.onLost(network)
        assertNull(seen.last())

        job.cancel()
        assertTrue(shadowOf(manager).networkCallbacks.isEmpty())
    }
}
