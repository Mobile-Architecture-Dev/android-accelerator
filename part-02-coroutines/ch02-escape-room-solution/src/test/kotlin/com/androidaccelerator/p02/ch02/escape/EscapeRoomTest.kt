package com.androidaccelerator.p02.ch02.escape

import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class EscapeRoomTest {
    @TestFactory
    fun rooms() = rooms.map { room ->
        DynamicTest.dynamicTest("room ${room.number}") {
            val prediction = predictions.getValue(room.number)
            assertNotEquals(Prediction.NOT_SURE_YET, prediction, "Write down your prediction first")
            assertEquals(prediction == Prediction.CRASH, run(room).crashed)
        }
    }
}
