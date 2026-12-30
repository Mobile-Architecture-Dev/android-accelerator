package com.androidaccelerator.p12.ch05

import android.Manifest.permission.BLUETOOTH_SCAN
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.ParcelUuid
import androidx.annotation.RequiresPermission
import java.util.UUID
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withTimeoutOrNull

val HEART_RATE_SERVICE: UUID = UUID.fromString("0000180d-0000-1000-8000-00805f9b34fb")
val HEART_RATE_VALUE: UUID = UUID.fromString("00002a37-0000-1000-8000-00805f9b34fb")

/** The first belt nearby, or null after 10 seconds. It stops searching in any case. */
@RequiresPermission(BLUETOOTH_SCAN)
suspend fun Context.findBelt(): BluetoothDevice? = withTimeoutOrNull(10.seconds) {
    callbackFlow {
        val scanner = getSystemService(BluetoothManager::class.java).adapter?.bluetoothLeScanner
        val callback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) { trySend(result.device) }
            override fun onScanFailed(errorCode: Int) { close(IllegalStateException("scan failed: $errorCode")) }
        }
        val onlyBelts = ScanFilter.Builder().setServiceUuid(ParcelUuid(HEART_RATE_SERVICE)).build()
        val settings = ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build()
        if (scanner == null) close() else scanner.startScan(listOf(onlyBelts), settings, callback)
        awaitClose { scanner?.stopScan(callback) }
    }.firstOrNull()
}
