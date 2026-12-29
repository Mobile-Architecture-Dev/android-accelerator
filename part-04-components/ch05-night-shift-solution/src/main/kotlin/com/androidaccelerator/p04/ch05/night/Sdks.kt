package com.androidaccelerator.p04.ch05.night

import java.util.concurrent.CopyOnWriteArrayList

/** Three libraries. Each one takes its time on the Main Thread. */
abstract class Sdk(private val ms: Long) {
    fun start() { Thread.sleep(ms); started += javaClass.simpleName }
    companion object { val started = CopyOnWriteArrayList<String>() }
}

object Crash : Sdk(20)
object Analytics : Sdk(40)
object MapSdk : Sdk(300)
