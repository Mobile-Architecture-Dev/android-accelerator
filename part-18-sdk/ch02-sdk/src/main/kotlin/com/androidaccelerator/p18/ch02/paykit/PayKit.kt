package com.androidaccelerator.p18.ch02.paykit

import java.util.concurrent.Executor

@RequiresOptIn("This may change in any release. Don't ship it without a plan B.", RequiresOptIn.Level.WARNING)
@Retention(AnnotationRetention.BINARY)
public annotation class ExperimentalPayKitApi

@RequiresOptIn("Only PayKit implements this. We'll add functions to it.", RequiresOptIn.Level.ERROR)
@Retention(AnnotationRetention.BINARY)
public annotation class PayKitImplementation

/** A running payment. Use it, but don't implement it. */
@SubclassOptInRequired(PayKitImplementation::class)
public interface PaySession {
    public fun cancel()
}

public fun interface PayCallback {
    /** Called exactly once, on the executor for callbacks, and never before `pay` has returned. */
    public fun onResult(result: PayResult)
}

public class PayKit internal constructor(
    private val config: PayConfig,
    private val callbacks: Executor,
    private val answer: (PayRequest) -> PayResult,
) {
    public constructor(config: PayConfig, callbacks: Executor) : this(config, callbacks, { PayResult.Paid("sandbox-${it.orderId}") })

    public fun pay(request: PayRequest, callback: PayCallback): PaySession {
        config.logger?.log("pay ${request.orderId}")
        val session = Session()
        callbacks.execute { if (session.open) callback.onResult(answer(request)) }
        return session
    }

    @ExperimentalPayKitApi
    public fun payLater(request: PayRequest, callback: PayCallback): PaySession = pay(request, callback)

    @OptIn(PayKitImplementation::class)
    private class Session : PaySession {
        @Volatile var open = true
        override fun cancel() { open = false }
    }
}
