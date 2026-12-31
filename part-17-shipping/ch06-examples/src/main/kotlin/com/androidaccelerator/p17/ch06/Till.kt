package com.androidaccelerator.p17.ch06

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClient.ProductType
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/** Our server. It asks Google, writes down who may come in, and acknowledges the purchase. */
fun interface PurchaseApi { suspend fun redeem(purchaseToken: String): Boolean }

/** What the screen is told. */
sealed interface TillEvent {
    data object Welcome : TillEvent
    /** Paid in cash at the kiosk, or waiting for a parent. Not paid yet. */
    data object WaitingForMoney : TillEvent
    data object NotVerified : TillEvent
    data object Canceled : TillEvent
    data class Trouble(val code: Int) : TillEvent
}

/** The way of every purchase, no matter where it comes from. Knows nothing about screens or connections. */
class PurchaseDesk(private val api: PurchaseApi, private val tell: (TillEvent) -> Unit) {
    suspend fun handle(purchase: Purchase) = when (purchase.purchaseState) {
        Purchase.PurchaseState.PENDING -> tell(TillEvent.WaitingForMoney)
        Purchase.PurchaseState.PURCHASED ->
            if (purchase.isAcknowledged) Unit // The server already knows this one.
            else tell(if (api.redeem(purchase.purchaseToken)) TillEvent.Welcome else TillEvent.NotVerified)
        else -> Unit
    }
}

class Till(context: Context, private val scope: CoroutineScope, private val desk: PurchaseDesk, private val tell: (TillEvent) -> Unit) {
    private val onPurchases = PurchasesUpdatedListener { result, purchases ->
        when (result.responseCode) {
            BillingResponseCode.OK -> purchases.orEmpty().forEach { scope.launch { desk.handle(it) } }
            BillingResponseCode.USER_CANCELED -> tell(TillEvent.Canceled)
            else -> tell(TillEvent.Trouble(result.responseCode))
        }
    }

    private val client = BillingClient.newBuilder(context)
        .setListener(onPurchases)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .enableAutoServiceReconnection()
        .build()

    suspend fun connect(): Boolean = suspendCancellableCoroutine { waiting ->
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (waiting.isActive) waiting.resume(result.responseCode == BillingResponseCode.OK)
            }
            override fun onBillingServiceDisconnected() = Unit // The library connects again by itself.
        })
    }

    /** At each start and each return to the app: what did we miss? */
    suspend fun catchUp() {
        for (type in listOf(ProductType.SUBS, ProductType.INAPP)) {
            val found = client.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(type).build())
            if (found.billingResult.responseCode == BillingResponseCode.OK) found.purchasesList.forEach { desk.handle(it) }
        }
    }

    suspend fun subscription(id: String): ProductDetails? {
        val product = QueryProductDetailsParams.Product.newBuilder().setProductId(id).setProductType(ProductType.SUBS).build()
        val answer = client.queryProductDetails(QueryProductDetailsParams.newBuilder().setProductList(listOf(product)).build())
        return answer.productDetailsList?.firstOrNull()
    }

    /** [account] is a random id from our server. Never the e-mail address. */
    fun buy(activity: Activity, details: ProductDetails, offerToken: String, account: String): BillingResult {
        val item = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details).setOfferToken(offerToken).build()
        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(item)).setObfuscatedAccountId(account).build()
        return client.launchBillingFlow(activity, params) // Only says that the sheet has opened.
    }
}
