package com.androidaccelerator.p12.ch05

import android.bluetooth.le.ScanFilter
import android.companion.AssociationInfo
import android.companion.AssociationRequest
import android.companion.BluetoothLeDeviceFilter
import android.companion.CompanionDeviceManager
import android.content.Context
import android.content.IntentSender
import android.os.ParcelUuid

/** The system searches and shows the list. Our app needs no permission for scanning. */
fun Context.pairBelt(showDialog: (IntentSender) -> Unit, onPaired: (AssociationInfo) -> Unit, onFailed: (CharSequence?) -> Unit) {
    val belts = BluetoothLeDeviceFilter.Builder()
        .setScanFilter(ScanFilter.Builder().setServiceUuid(ParcelUuid(HEART_RATE_SERVICE)).build())
        .build()
    val request = AssociationRequest.Builder().addDeviceFilter(belts).build()

    getSystemService(CompanionDeviceManager::class.java).associate(
        request, mainExecutor,
        object : CompanionDeviceManager.Callback() {
            override fun onAssociationPending(dialog: IntentSender) = showDialog(dialog)
            override fun onAssociationCreated(association: AssociationInfo) = onPaired(association)
            override fun onFailure(error: CharSequence?) = onFailed(error)
        },
    )
}
