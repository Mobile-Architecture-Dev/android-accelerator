package com.androidaccelerator.p04.ch06.whoami

import android.content.Context
import android.content.res.Configuration
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/** The app is in the language of the user. The invoice is in the language of the customer. */
object Invoice {
    fun total(context: Context, amount: Double, language: String): String {
        val locale = Locale.forLanguageTag(language)
        val customer = context.createConfigurationContext(Configuration(context.resources.configuration).apply { setLocale(locale) })
        val money = NumberFormat.getCurrencyInstance(locale).apply { currency = Currency.getInstance("EUR") }
        return customer.getString(R.string.total, money.format(amount))
    }
}
