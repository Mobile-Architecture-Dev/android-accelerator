package com.androidaccelerator.p01.ch03.s2_lambdas.fixed

import com.androidaccelerator.p01.ch03.s2_lambdas.Ticker

class CountdownPresenter(private val ticker: Ticker) {
    private var secondsLeft = 60
    private val tick = Runnable { secondsLeft-- }       // 👈 one object, kept

    fun start() = ticker.postEverySecond(tick)
    fun stop() = ticker.removeCallbacks(tick)
}
