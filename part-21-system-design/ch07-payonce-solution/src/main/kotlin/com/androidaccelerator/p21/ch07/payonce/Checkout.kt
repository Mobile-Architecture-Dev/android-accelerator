package com.androidaccelerator.p21.ch07.payonce

class Checkout(
    private val notebook: Notebook,
    private val server: PaymentServer,
    private val newKey: () -> String,
) {
    var screen: Screen = Screen.Ready
        private set

    fun onPayTapped(orderId: String, cents: Long) {
        if (notebook.attempt != null) return resume()
        val attempt = Attempt(newKey(), orderId, cents)
        notebook.attempt = attempt
        show(attempt) { server.pay(attempt) }
    }

    /** At the start of the app, when the network is back, and after a push. */
    fun resume() {
        val attempt = notebook.attempt ?: return
        show(attempt) {
            val answer = server.status(attempt.key)
            if (answer == Answer.UNKNOWN_KEY) server.pay(attempt) else answer
        }
    }

    private fun show(attempt: Attempt, ask: () -> Answer) {
        screen = Screen.Checking
        val answer = try { ask() } catch (e: NoAnswer) { return }
        when (answer) {
            Answer.PAID -> finish(Screen.Paid(attempt.orderId))
            Answer.DECLINED -> finish(Screen.Declined(attempt.orderId))
            Answer.PENDING, Answer.UNKNOWN_KEY -> Unit
        }
    }

    private fun finish(result: Screen) {
        screen = result
        notebook.attempt = null
    }
}
