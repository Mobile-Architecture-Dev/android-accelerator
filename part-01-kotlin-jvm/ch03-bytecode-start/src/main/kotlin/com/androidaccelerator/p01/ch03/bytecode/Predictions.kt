package com.androidaccelerator.p01.ch03.bytecode

/** Fill this in BEFORE you look at any bytecode. Then run the tests. */
object Predictions {
    /** 1. `count` is a var that a lambda changes. Which class holds it? (simple name) */
    val classThatHoldsCount: String = "?"

    /** 2. How many lambda objects does `syncOrders()` create? */
    val lambdaObjectsInSyncOrders: Int = -1

    /** 3. `showPaymentError()` leaves out one argument. Which bit mask does it pass to `showBanner$default`? */
    val maskForPaymentError: Int = -1

    /** 4. `theme` is `by lazy`. Name and type (simple name) of the field in `Settings`? */
    val themeFieldName: String = "?"
    val themeFieldType: String = "?"

    /** 5. Does `totalLimit()` call a getter to read these? */
    val callsGetterForMaxItems: Boolean? = null
    val callsGetterForMaxRetries: Boolean? = null
}
