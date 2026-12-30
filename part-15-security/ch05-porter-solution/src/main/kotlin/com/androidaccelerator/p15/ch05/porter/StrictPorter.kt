package com.androidaccelerator.p15.ch05.porter

import android.content.ComponentName
import android.content.Intent
import java.net.URI
import java.net.URISyntaxException

class StrictPorter(private val ourPackage: String) : Porter {
    private val hosts = setOf("shop.example.com", "help.example.com")
    private val rooms = setOf("$ourPackage.OrderActivity", "$ourPackage.HelpActivity")

    override fun mayShow(url: String): Boolean {
        val uri = try { URI(url) } catch (e: URISyntaxException) { return false }
        return uri.scheme.equals("https", ignoreCase = true) &&
            uri.host?.lowercase() in hosts &&  // The whole host, and nothing but the host.
            uri.userInfo == null &&
            uri.port in setOf(-1, 443)
    }

    override fun sendOn(guest: Intent?): Intent? {
        val room = guest?.component ?: return null
        if (room.packageName != ourPackage || room.className !in rooms) return null
        // Don't repair the guest's intent. Build a new one, and copy only what we know.
        return Intent().apply {
            component = ComponentName(ourPackage, room.className)
            guest.getStringExtra("order")?.takeIf { ORDER.matches(it) }?.let { putExtra("order", it) }
        }
    }

    private companion object { val ORDER = Regex("[0-9]{1,12}") }
}
