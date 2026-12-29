package com.androidaccelerator.p06.ch07.xray

/** What you find with the X-ray. Look first, then write. The tests ask the real thing. */
object Findings {
    /** 1. The types of all parameters of PriceTag in the bytecode, in order. "String", "int", ... */
    val priceTagParameters: List<String> = listOf("String", "int", "Function0", "Composer", "int", "int")

    /** 2. PriceTag("Pizza") leaves out cents. Which value does the last parameter have at this call? */
    val defaultMask: Int = 0b010

    /** 3. Which method of the composer opens a group in PriceTag? And in total? null = there's no group */
    val priceTagStart: String? = "startRestartGroup"
    val totalStart: String? = null

    /** 4. PriceTag runs 3 times with the same cents, but with new names. How often does formatPrice run? */
    val formatRuns: Int = 1

    /** 5. The same arguments again: does the body of PriceTag run? */
    val runsWithSameArguments: Boolean = false
}
