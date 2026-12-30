package com.androidaccelerator.p10.ch01.frugal

/** Asks the network every time. Your phone bill has noticed. */
class FrugalClient(private val transport: Transport, private val nowSeconds: () -> Long) {
    // TODO 1: remember answers, as long as "Cache-Control: max-age=…" allows it
    // TODO 2: stale? Ask with "If-None-Match", and understand 304
    // TODO 3: no-store and no-cache aren't the same
    // TODO 4: an IOException or a 5xx: is there something old that's allowed by "stale-if-error=…"?
    fun get(url: String): Result = Result(transport.get(url, emptyMap()).body, Source.NETWORK)
}
