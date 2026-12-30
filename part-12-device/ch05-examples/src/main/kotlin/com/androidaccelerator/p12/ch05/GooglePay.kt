package com.androidaccelerator.p12.ch05

import android.content.Context
import com.google.android.gms.wallet.IsReadyToPayRequest
import com.google.android.gms.wallet.Wallet
import com.google.android.gms.wallet.WalletConstants
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

private const val READY_REQUEST = """{
  "apiVersion": 2, "apiVersionMinor": 0,
  "allowedPaymentMethods": [{
    "type": "CARD",
    "parameters": {
      "allowedAuthMethods": ["PAN_ONLY", "CRYPTOGRAM_3DS"],
      "allowedCardNetworks": ["MASTERCARD", "VISA"]
    }
  }]
}"""

/** Show the button only when it would work. An error means: no button. */
suspend fun Context.canUseGooglePay(): Boolean = suspendCancellableCoroutine { waiting ->
    val options = Wallet.WalletOptions.Builder()
        .setEnvironment(WalletConstants.ENVIRONMENT_TEST) // no real cards, no real money
        .build()
    Wallet.getPaymentsClient(this, options)
        .isReadyToPay(IsReadyToPayRequest.fromJson(READY_REQUEST))
        .addOnCompleteListener { waiting.resume(it.isSuccessful && it.result) }
}
