package com.androidaccelerator.p03.ch02.buggy

import android.app.Application
import com.androidaccelerator.p03.ch02.EmptyProvider

data class Config(val server: String)

class ShopApp : Application() {
    lateinit var config: Config

    override fun onCreate() {
        super.onCreate()
        config = Config(server = "https://shop.example")
    }
}

class OrdersProvider : EmptyProvider() {
    private lateinit var server: String

    override fun onCreate(): Boolean {
        server = (context!!.applicationContext as ShopApp).config.server
        return true
    }
}
