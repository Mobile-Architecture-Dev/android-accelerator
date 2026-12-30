package com.androidaccelerator.p13.ch03.robot

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class RobotTest {
    private val phone = PaperPhone()
    private val robot = Robot(phone)
    private var text = "Loading"

    @Test fun `1 - first the app finishes, then the robot looks`() {
        phone.post { phone.post { text = "Hello" } }
        assertEquals("Hello", robot.onScreen { text })
    }

    @Test fun `2 - a message in an hour isn't work`() {
        phone.post(delayMs = 3_600_000) { text = "Good night" }
        assertEquals("Loading", robot.onScreen { text })
        assertTrue(phone.nowMs < 1_000)
    }

    @Test fun `3 - a message in 10 milliseconds is`() {
        phone.post(delayMs = 10) { text = "Hello" }
        assertEquals("Hello", robot.onScreen { text })
    }

    @Test fun `4 - nobody told the robot about the network`() {
        phone.inBackground(workMs = 300) { phone.post { text = "Hello" } }
        assertEquals("Loading", robot.onScreen { text })
    }

    @Test fun `5 - now somebody did`() {
        val network = CountingIdlingResource("network").also(robot::register)
        network.increment()
        phone.inBackground(workMs = 300) { phone.post { text = "Hello" }; network.decrement() }
        assertEquals("Hello", robot.onScreen { text })
    }

    @Test fun `6 - an animation without an end is never idle`() {
        fun spin() { phone.post(delayMs = 10) { spin() } }
        spin()
        val problem = assertFailsWith<AppNotIdleException> { Robot(phone, timeoutMs = 500).onScreen { text } }
        assertContains(problem.message!!, "main queue")
    }

    @Test fun `7 - but waiting for one thing still works`() {
        fun spin() { phone.post(delayMs = 10) { spin() } }
        spin()
        phone.inBackground(workMs = 300) { phone.post { text = "Hello" } }
        robot.waitUntil { text == "Hello" }
        assertEquals("Hello", text)
        assertFailsWith<AppNotIdleException> { robot.waitUntil { text == "Goodbye" } }
    }

    @Test fun `8 - down without up is a bug in the test`() {
        assertFailsWith<IllegalStateException> { CountingIdlingResource("network").decrement() }
    }
}
