package com.androidaccelerator.p18.ch02.paykit

/** Sealed, because these four are all there is: yes, no, left, don't know. */
public sealed interface PayResult {
    public class Paid internal constructor(public val receiptId: String) : PayResult
    public class Failed internal constructor(public val reason: FailureReason, public val canRetry: Boolean) : PayResult
    public data object Canceled : PayResult

    /** We don't know whether the money moved. Ask your server, and don't charge again. */
    public data object Unknown : PayResult
}

/** Not an enum, because this list will grow. A `when` needs an `else` from the first day on. */
public class FailureReason private constructor(public val code: String) {
    override fun equals(other: Any?): Boolean = other is FailureReason && code == other.code
    override fun hashCode(): Int = code.hashCode()
    override fun toString(): String = code

    public companion object {
        @JvmField public val DECLINED: FailureReason = FailureReason("declined")
        @JvmField public val EXPIRED_CARD: FailureReason = FailureReason("expired_card")

        internal fun of(code: String): FailureReason = FailureReason(code)
    }
}
