package com.androidaccelerator.p16.release

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.widget.TextView

/** `adb shell am start -n com.androidaccelerator.p16.release.broken/com.androidaccelerator.p16.release.ShopActivity --es case pay` */
class ShopActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val text = when (intent.getStringExtra("case")) {
            "pay" -> PaymentLoader().load("CardPayment").pay(1999)
            "flag" -> flag("fr")
            "crash" -> Checkout().confirm(items = 0)
            else -> "Hello"
        }
        Log.i("ReleaseOnly", text)
        setContentView(TextView(this).apply { this.text = text })
    }

    /** The country comes from the server, so nobody can see that `flag_fr` is needed. */
    @SuppressLint("DiscouragedApi")
    private fun flag(country: String): String {
        val id = resources.getIdentifier("flag_$country", "raw", packageName)
        return if (id == 0) "no flag" else resources.openRawResource(id).bufferedReader().use { "flag: " + it.readText().trim() }
    }
}

interface Payment { fun pay(cents: Int): String }
class CardPayment : Payment { override fun pay(cents: Int) = "card $cents" }

class PaymentLoader {
    fun load(nameFromServer: String): Payment =
        Class.forName("com.androidaccelerator.p16.release.$nameFromServer").getDeclaredConstructor().newInstance() as Payment
}

class Checkout {
    fun confirm(items: Int): String {
        check(items > 0) { "The basket is empty" }
        return "confirmed"
    }
}
