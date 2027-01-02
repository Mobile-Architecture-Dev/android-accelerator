package com.androidaccelerator.p21.ch07.payonce

/** Works on the office Wi-Fi. In the elevator, it charges twice. Yours to repair. */
class Checkout(
    private val notebook: Notebook,
    private val server: PaymentServer,
    private val newKey: () -> String,
) {
    var screen: Screen = Screen.Ready
        private set

    fun onPayTapped(orderId: String, cents: Long) {
        screen = try {
            when (server.pay(Attempt(newKey(), orderId, cents))) {
                Answer.PAID -> Screen.Paid(orderId)
                else -> Screen.Declined(orderId)
            }
        } catch (e: NoAnswer) {
            Screen.Declined(orderId)
        }
    }

    /** At the start of the app, when the network is back, and after a push. */
    fun resume() {
        // TODO
    }
}
