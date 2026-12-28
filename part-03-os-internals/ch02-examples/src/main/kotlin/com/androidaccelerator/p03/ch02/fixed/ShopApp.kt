package com.androidaccelerator.p03.ch02.fixed

import android.app.Application
import com.androidaccelerator.p03.ch02.EmptyProvider

data class Config(val server: String)

class ShopApp : Application() {
    val config: Config by lazy { Config(server = "https://shop.example") }
}

class OrdersProvider : EmptyProvider() {
    private lateinit var server: String

    override fun onCreate(): Boolean {
        server = (context!!.applicationContext as ShopApp).config.server
        return true
    }
}
