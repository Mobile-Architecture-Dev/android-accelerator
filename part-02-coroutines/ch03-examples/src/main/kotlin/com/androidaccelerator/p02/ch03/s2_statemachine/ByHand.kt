package com.androidaccelerator.p02.ch03.s2_statemachine

import kotlin.coroutines.Continuation
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.intrinsics.COROUTINE_SUSPENDED
import kotlin.coroutines.intrinsics.startCoroutineUninterceptedOrReturn

/** Calls a suspend function the way the compiler does: with the continuation as an extra argument. */
private fun <T> call(c: Continuation<T>, block: suspend () -> T): Any? =
    block.startCoroutineUninterceptedOrReturn(c)

/** One object per call of `checkout`: the bookmark, and the shelf for the locals. */
class CheckoutContinuation(val shop: Shop, val items: Int, val completion: Continuation<String>) :
    Continuation<Any?> {
    var label = 0                    // where to go on
    var result: Any? = null          // what the last call has delivered
    var user: String? = null         // a local that's needed later
    var cents = 0

    override val context: CoroutineContext get() = completion.context

    override fun resumeWith(result: Result<Any?>) {
        val outcome = try {
            this.result = result.getOrThrow()
            checkoutByHand(this)
        } catch (e: Throwable) {
            return completion.resumeWith(Result.failure(e))
        }
        if (outcome !== COROUTINE_SUSPENDED) completion.resumeWith(Result.success(outcome as String))
    }
}

fun checkoutByHand(c: CheckoutContinuation): Any? {
    while (true) {
        when (c.label) {
            0 -> {
                c.label = 1
                c.result = call(c) { c.shop.login() }
            }
            1 -> {
                c.user = c.result as String
                c.label = 2
                c.result = call(c) { c.shop.price(c.user!!, c.items) }
            }
            2 -> {
                c.cents = c.result as Int
                c.label = 3
                c.result = call(c) { c.shop.pay(c.user!!, c.cents) }
            }
            else -> return "${c.user} paid ${c.cents} (${c.result})"
        }
        if (c.result === COROUTINE_SUSPENDED) return COROUTINE_SUSPENDED
    }
}
