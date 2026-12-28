package com.androidaccelerator.p01.ch03.s2_lambdas.buggy

import com.androidaccelerator.p01.ch03.s2_lambdas.Ticker

class CountdownPresenter(private val ticker: Ticker) {
    private var secondsLeft = 60

    fun start() = ticker.postEverySecond(::tick)
    fun stop() = ticker.removeCallbacks(::tick)

    private fun tick() { secondsLeft-- }
}
