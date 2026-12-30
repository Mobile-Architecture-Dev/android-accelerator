package com.androidaccelerator.p12.ch01

import android.Manifest.permission.ACCESS_BACKGROUND_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.annotation.RequiresPermission
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingEvent
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.GeofenceStatusCodes

data class Shop(val id: String, val latitude: Double, val longitude: Double)

private fun Shop.fence(): Geofence = Geofence.Builder()
    .setRequestId(id)
    .setCircularRegion(latitude, longitude, 150f) // below 100 meters, it gets unreliable
    .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_DWELL or Geofence.GEOFENCE_TRANSITION_EXIT)
    .setLoiteringDelay(3 * 60_000)               // 👈 driving past is not a visit
    .setNotificationResponsiveness(5 * 60_000)
    .setExpirationDuration(Geofence.NEVER_EXPIRE)
    .build()

@RequiresPermission(allOf = [ACCESS_FINE_LOCATION, ACCESS_BACKGROUND_LOCATION])
fun GeofencingClient.watch(context: Context, nearest: List<Shop>) {
    if (nearest.isEmpty()) return
    val request = GeofencingRequest.Builder()
        .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_DWELL)
        .addGeofences(nearest.take(MAX_SHOPS).map { it.fence() })
        .build()
    addGeofences(request, geofenceIntent(context))
        .addOnFailureListener { Log.w("Geofences", "not registered", it) }
}

/** 100 is the limit per app. One is left for the circle that tells us to choose new ones. */
const val MAX_SHOPS = 99

private fun geofenceIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
    context, 0, Intent(context, GeofenceReceiver::class.java),
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE, // the result is written into it
)

class GeofenceReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError()) {
            // GEOFENCE_NOT_AVAILABLE: location was switched off. All fences are gone.
            Log.w("Geofences", GeofenceStatusCodes.getStatusCodeString(event.errorCode))
            return
        }
        val shops = event.triggeringGeofences.orEmpty().map { it.requestId }
        Log.i("Geofences", "transition ${event.geofenceTransition} at $shops")
    }
}
