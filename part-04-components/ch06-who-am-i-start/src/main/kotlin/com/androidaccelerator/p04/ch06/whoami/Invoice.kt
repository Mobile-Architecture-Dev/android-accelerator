package com.androidaccelerator.p04.ch06.whoami

import android.content.Context
import android.content.res.Configuration
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/** The app is in the language of the user. The invoice is in the language of the customer. */
object Invoice {
    // TODO Part C: the invoice is right. But afterwards, half of the app speaks German.
    @Suppress("DEPRECATION")
    fun total(context: Context, amount: Double, language: String): String {
        val locale = Locale.forLanguageTag(language)
        Locale.setDefault(locale)
        val resources = context.resources
        resources.updateConfiguration(Configuration(resources.configuration).apply { setLocale(locale) }, resources.displayMetrics)
        val money = NumberFormat.getCurrencyInstance().apply { currency = Currency.getInstance("EUR") }
        return context.getString(R.string.total, money.format(amount))
    }
}
