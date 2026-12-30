package com.androidaccelerator.p15.ch05.porter

import android.content.Intent

/** Friendly to everybody. */
class StrictPorter(private val ourPackage: String) : Porter {
    override fun mayShow(url: String) = "shop.example.com" in url // TODO: where in the URL?

    override fun sendOn(guest: Intent?): Intent? = guest // TODO: and who's paying for this?
}
