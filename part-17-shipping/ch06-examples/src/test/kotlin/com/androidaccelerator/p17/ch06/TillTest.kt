package com.androidaccelerator.p17.ch06

import com.android.billingclient.api.Purchase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TillTest {
    private val redeemed = mutableListOf<String>()
    private val told = mutableListOf<TillEvent>()
    private var serverSays = true
    private val desk = PurchaseDesk({ redeemed += it; serverSays }, { told += it })

    /** A real `Purchase` of the library, made from the text that Play sends. 4 means "pending". */
    private fun purchase(state: Int, acknowledged: Boolean = false) = Purchase(
        """{"orderId":"GPA.1","packageName":"shop","productId":"club","purchaseTime":1,"purchaseState":$state,"purchaseToken":"t1","acknowledged":$acknowledged}""",
        "signature",
    )

    @Test fun `paid - the server decides`() = runTest {
        desk.handle(purchase(state = 0))
        assertEquals(listOf("t1"), redeemed)
        assertEquals(listOf(TillEvent.Welcome), told)
    }

    @Test fun `the server says no`() = runTest {
        serverSays = false
        desk.handle(purchase(state = 0))
        assertEquals(listOf(TillEvent.NotVerified), told)
    }

    @Test fun `pending isn't paid`() = runTest {
        desk.handle(purchase(state = 4))
        assertEquals(emptyList<String>(), redeemed)
        assertEquals(listOf(TillEvent.WaitingForMoney), told)
    }

    @Test fun `what's been acknowledged isn't sent again at each start`() = runTest {
        desk.handle(purchase(state = 0, acknowledged = true))
        assertEquals(emptyList<String>(), redeemed)
    }

    @Test fun `without a Play Store, the shop still opens`() = runTest {
        val till = Till(RuntimeEnvironment.getApplication(), CoroutineScope(Dispatchers.Unconfined), desk) { told += it }
        assertEquals(false, till.connect())
        till.catchUp()
        assertEquals(emptyList<TillEvent>(), told)
    }
}
