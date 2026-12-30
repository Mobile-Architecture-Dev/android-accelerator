package com.androidaccelerator.p12.ch05

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

data class Motion(val x: Float, val y: Float, val z: Float, val atNanos: Long)

/** 50 values per second, delivered in packets of up to [maxDelaySeconds]. Null: no such sensor. */
fun Context.motion(maxDelaySeconds: Int = 0): Flow<Motion>? {
    val sensors = getSystemService(SensorManager::class.java)
    val sensor = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return null
    return callbackFlow {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val (x, y, z) = event.values // 👈 copy: the system uses the event again
                trySend(Motion(x, y, z, event.timestamp))
            }
            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit
        }
        sensors.registerListener(listener, sensor, /* µs */ 20_000, /* µs */ maxDelaySeconds * 1_000_000)
        awaitClose { sensors.unregisterListener(listener) }
    }
}
