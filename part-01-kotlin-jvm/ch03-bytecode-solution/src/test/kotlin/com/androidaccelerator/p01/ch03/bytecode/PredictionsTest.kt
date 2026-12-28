package com.androidaccelerator.p01.ch03.bytecode

import kotlin.test.Test
import kotlin.test.assertEquals

/** Compares your predictions with the classes the compiler really produced. */
class PredictionsTest {
    @Test
    fun `1 the captured var`() {
        val lambda = Class.forName("com.androidaccelerator.p01.ch03.bytecode.Snippet1CounterKt")
            .declaredMethods.single { it.name.startsWith("countLongWords\$lambda") }
        assertEquals(lambda.parameterTypes.first().simpleName, Predictions.classThatHoldsCount)
    }

    @Test
    fun `2 the inline call`() {
        val lambdas = Regex("InvokeDynamic .*Lkotlin/jvm/functions/").findAll(javapMethod("Snippet2TimingKt", "syncOrders")).count()
        assertEquals(lambdas, Predictions.lambdaObjectsInSyncOrders)
    }

    @Test
    fun `3 the default argument mask`() {
        val body = javapMethod("Snippet3BannerKt", "showPaymentError").lines()
        val call = body.indexOfFirst { "showBanner\$default" in it }
        val mask = body.take(call).last { "iconst_" in it }.substringAfter("iconst_").trim().toInt()
        assertEquals(mask, Predictions.maskForPaymentError)
    }

    @Test
    fun `4 the lazy field`() {
        val field = Settings::class.java.declaredFields.single()
        assertEquals(field.name, Predictions.themeFieldName)
        assertEquals(field.type.simpleName, Predictions.themeFieldType)
    }

    @Test
    fun `5 const val and val`() {
        val body = javapMethod("Snippet5LimitsKt", "totalLimit")
        assertEquals("getMAX_ITEMS" in body, Predictions.callsGetterForMaxItems)
        assertEquals("getMAX_RETRIES" in body, Predictions.callsGetterForMaxRetries)
    }
}
