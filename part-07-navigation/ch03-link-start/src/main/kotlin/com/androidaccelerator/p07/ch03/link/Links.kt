package com.androidaccelerator.p07.ch03.link

import androidx.navigation3.runtime.deeplink.DeepLinkMatcher
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import androidx.navigation3.runtime.deeplink.DeepLinkUri
import androidx.navigation3.runtime.deeplink.StaticKeyDeepLinkMatcher
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import kotlinx.serialization.serializer

// You don't have to change anything in this file.

private const val SITE = "https://late.example.com"

private val matchers = listOf(
    UriDeepLinkMatcher(DeepLinkUri("$SITE/dishes/{id}"), serializer<Dish>()),
    UriDeepLinkMatcher(DeepLinkUri("$SITE/orders/{id}"), serializer<Order>()),
    StaticKeyDeepLinkMatcher(Invoices, listOf(DeepLinkMatcher.Filter { it.uri.toString() == "$SITE/invoices" })),
)

/** `null` if it isn't one of our links. */
fun parseLink(url: String): Screen? {
    val request = DeepLinkRequest(uri = url)
    return matchers.firstNotNullOfOrNull { it.match(request) }?.key
}
