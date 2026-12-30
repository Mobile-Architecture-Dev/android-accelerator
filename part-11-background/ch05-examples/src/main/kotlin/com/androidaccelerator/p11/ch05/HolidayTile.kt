package com.androidaccelerator.p11.ch05

import android.content.ComponentName
import android.content.Context
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

object HolidayMode {
    fun isOn(context: Context) = prefs(context).getBoolean("on", false)

    fun set(context: Context, on: Boolean) {
        prefs(context).edit().putBoolean("on", on).apply()
        // Tells the system that the tile is out of date. It will bind us and call onStartListening.
        TileService.requestListeningState(context, ComponentName(context, HolidayTile::class.java))
    }

    private fun prefs(context: Context) = context.getSharedPreferences("holiday", Context.MODE_PRIVATE)
}

class HolidayTile : TileService() {
    /** The panel is open. This is the only time when we may draw. */
    override fun onStartListening() = draw()

    override fun onClick() {
        HolidayMode.set(this, !HolidayMode.isOn(this))
        draw()
    }

    private fun draw() {
        val tile = qsTile ?: return
        tile.state = if (HolidayMode.isOn(this)) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }
}
