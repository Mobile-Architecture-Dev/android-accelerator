package com.androidaccelerator.p01.ch05.s2_races

import kotlin.concurrent.thread
import kotlin.system.exitProcess
import com.androidaccelerator.p01.ch05.s2_races.buggy.Downloader as BuggyDownloader
import com.androidaccelerator.p01.ch05.s2_races.fixed.Downloader as FixedDownloader

/** Prints whether the worker stops within a second after cancel(). Argument: "buggy" or "fixed". */
fun main(args: Array<String>) {
    val buggy = BuggyDownloader()
    val fixed = FixedDownloader()
    val worker = thread(isDaemon = true) { if (args[0] == "buggy") buggy.run() else fixed.run() }
    Thread.sleep(500)                           // enough time for the JIT compiler to optimize the loop
    if (args[0] == "buggy") buggy.cancel() else fixed.cancel()
    worker.join(1_000)
    println(if (worker.isAlive) "still running" else "stopped")
    exitProcess(0)
}
