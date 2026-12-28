package com.androidaccelerator.p01.ch03.bytecode

/** The answers, with the reasons in the lab of chapter 1.3. */
object Predictions {
    /** 1. `count` is a var that a lambda changes. Which class holds it? (simple name) */
    val classThatHoldsCount: String = "IntRef"

    /** 2. How many lambda objects does `syncOrders()` create? */
    val lambdaObjectsInSyncOrders: Int = 0

    /** 3. `showPaymentError()` leaves out one argument. Which bit mask does it pass to `showBanner$default`? */
    val maskForPaymentError: Int = 2

    /** 4. `theme` is `by lazy`. Name and type (simple name) of the field in `Settings`? */
    val themeFieldName: String = "theme\$delegate"
    val themeFieldType: String = "Lazy"

    /** 5. Does `totalLimit()` call a getter to read these? */
    val callsGetterForMaxItems: Boolean? = false
    val callsGetterForMaxRetries: Boolean? = true
}
