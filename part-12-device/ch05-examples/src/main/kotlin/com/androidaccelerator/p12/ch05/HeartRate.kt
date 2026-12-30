package com.androidaccelerator.p12.ch05

import android.Manifest.permission.BLUETOOTH_CONNECT
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothProfile
import android.content.Context
import androidx.annotation.RequiresPermission
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

private val SUBSCRIBE: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

/** Connect, discover, subscribe. Every step waits for the callback of the one before. */
@RequiresPermission(BLUETOOTH_CONNECT)
fun BluetoothDevice.heartRate(context: Context): Flow<Int> = callbackFlow {
    val steps = object : BluetoothGattCallback() {
        @RequiresPermission(BLUETOOTH_CONNECT)
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            if (newState == BluetoothProfile.STATE_CONNECTED) gatt.discoverServices()
            else close(IOException("disconnected, status $status"))
        }

        @RequiresPermission(BLUETOOTH_CONNECT)
        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            val value = gatt.getService(HEART_RATE_SERVICE)?.getCharacteristic(HEART_RATE_VALUE)
            val switch = value?.getDescriptor(SUBSCRIBE)
            if (switch == null) { close(IOException("not a belt")); return }
            gatt.setCharacteristicNotification(value, true)  // tells the phone
            gatt.writeDescriptor(switch, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE) // 👈 tells the belt
        }

        override fun onCharacteristicChanged(gatt: BluetoothGatt, c: BluetoothGattCharacteristic, value: ByteArray) {
            pulse(value)?.let { trySend(it) }
        }
    }
    val gatt = connectGatt(context, /* autoConnect = */ false, steps, BluetoothDevice.TRANSPORT_LE)
    awaitClose { gatt.disconnect(); gatt.close() }
}

/** The first byte says how to read the rest: bit 0 set means that the pulse needs two bytes. */
fun pulse(value: ByteArray): Int? {
    val wide = (value.firstOrNull() ?: return null).toInt() and 1 == 1
    return when {
        !wide && value.size >= 2 -> value[1].toInt() and 0xFF
        wide && value.size >= 3 -> (value[1].toInt() and 0xFF) or ((value[2].toInt() and 0xFF) shl 8)
        else -> null
    }
}
