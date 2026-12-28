package com.androidaccelerator.p01.ch04.s2_context

interface Analytics {
    fun track(event: String)
}

context(analytics: Analytics)
fun trackCheckoutStep(step: Int) = analytics.track("checkout_step_$step")

context(_: Analytics)
fun trackWholeCheckout() {
    (1..3).forEach { trackCheckoutStep(it) }
}

class CheckoutPresenter(private val analytics: Analytics) {
    fun onOpened() = context(analytics) { trackWholeCheckout() }
}
