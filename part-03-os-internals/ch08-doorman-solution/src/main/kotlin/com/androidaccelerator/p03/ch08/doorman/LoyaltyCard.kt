package com.androidaccelerator.p03.ch08.doorman

import java.util.concurrent.Callable
import java.util.concurrent.ExecutorService

/** The points of the user. Other apps ask for them through Binder. */
class LoyaltyCard(
    private val doorman: Doorman,
    private val worker: ExecutorService,
    private val loadPoints: () -> Int,
) : ILoyaltyCard.Stub() {

    override fun points(): Int {
        doorman.check()                                      // before we change the thread
        return worker.submit(Callable { loadPoints() }).get()
    }
}
