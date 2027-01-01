package com.androidaccelerator.p18.ch02.paykit

/** Everything that the app decides once. */
public class PayConfig private constructor(builder: Builder) {
    public val merchantId: String = builder.merchantId
    public val environment: Environment = builder.environment
    public val logger: PayLogger? = builder.logger

    public class Builder(internal val merchantId: String) {
        /** The sandbox is the default. Nobody should pay real money because they forgot a line. */
        @set:JvmSynthetic // Java sees only the function below.
        public var environment: Environment = Environment.SANDBOX

        @set:JvmSynthetic
        public var logger: PayLogger? = null

        public fun setEnvironment(environment: Environment): Builder = apply { this.environment = environment }
        public fun setLogger(logger: PayLogger?): Builder = apply { this.logger = logger }
        public fun build(): PayConfig = PayConfig(this)
    }
}

/** For Kotlin. Java uses the builder. */
@JvmSynthetic
public inline fun payConfig(merchantId: String, block: PayConfig.Builder.() -> Unit = {}): PayConfig =
    checked(PayConfig.Builder(merchantId).apply(block))

@PublishedApi // Its call is copied into every app. So it must stay, although it's internal.
internal fun checked(builder: PayConfig.Builder): PayConfig {
    require(builder.merchantId.isNotBlank()) { "merchantId is empty. You find it in the dashboard under Settings > Keys" }
    return builder.build()
}

public enum class Environment { SANDBOX, PRODUCTION }

public fun interface PayLogger { public fun log(message: String) }
