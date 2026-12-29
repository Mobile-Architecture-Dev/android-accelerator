package com.androidaccelerator.p07.ch03

import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.deeplink.BackStackMatchResult
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import androidx.navigation3.runtime.deeplink.DeepLinkUri
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import androidx.navigation3.runtime.deeplink.withBackStack
import kotlinx.serialization.Serializable
import kotlinx.serialization.serializer

@Serializable data object HomeKey : NavKey
@Serializable data class PizzaKey(val id: Int, val coupon: String? = null) : NavKey
@Serializable data class OrderKey(val id: Int) : NavKey

private val pizzaLink = UriDeepLinkMatcher(
    DeepLinkUri("https://pizza.example.com/pizzas/{id}?coupon={coupon}"),
    serializer<PizzaKey>(),
).withBackStack { match -> listOf(HomeKey, match.key) }

private val orderLink = UriDeepLinkMatcher(
    DeepLinkUri("https://pizza.example.com/orders/{id}"),
    serializer<OrderKey>(),
).withBackStack { match -> listOf(HomeKey, match.key) }

/** Turns a link into a back stack. `null` means: we don't know this link. */
fun backStackFor(request: DeepLinkRequest): List<NavKey>? {
    val match = listOf(pizzaLink, orderLink).firstNotNullOfOrNull { it.match(request) }
    @Suppress("UNCHECKED_CAST")
    val stack = (match as? BackStackMatchResult<*, *>)?.backStack as List<NavKey>?
    return stack?.takeIf { keys -> keys.all(::isPlausible) }
}

/** The types are right by now. Whether the values make sense, only we can know. */
private fun isPlausible(key: NavKey) = when (key) {
    is PizzaKey -> key.id > 0 && (key.coupon == null || key.coupon.matches(Regex("[A-Z0-9]{4,12}")))
    is OrderKey -> key.id > 0
    else -> true
}
