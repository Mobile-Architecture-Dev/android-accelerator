package com.androidaccelerator.p11.ch04.doorman

import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals

class DoormanTest {
    private val zone = ZoneId.of("Europe/Lisbon")
    private val doorman = Doorman(Rules(zone))
    private fun at(text: String) = LocalDateTime.parse("2026-12-$text").atZone(zone).toInstant()
    private val noon = at("10T12:00")

    private fun event(id: String, kind: Kind, thread: String = id) = Event(id, kind, thread, noon)

    @Test fun `1 - the same event twice rings once`() {
        assertEquals(Decision.Ring, doorman.decide(event("m1", Kind.MESSAGE), noon))
        assertEquals(Decision.Drop(Reason.SEEN_BEFORE), doorman.decide(event("m1", Kind.MESSAGE), noon))
    }

    @Test fun `2 - ten messages in one chat ring once`() {
        val answers = (1..10).map { doorman.decide(event("m$it", Kind.MESSAGE, thread = "mia"), noon) }
        assertEquals(listOf(Decision.Ring) + List(9) { Decision.UpdateQuietly }, answers)
    }

    @Test fun `3 - after the user opened the chat it may ring again`() {
        doorman.decide(event("m1", Kind.MESSAGE, thread = "mia"), noon)
        doorman.gone("mia")
        assertEquals(Decision.Ring, doorman.decide(event("m2", Kind.MESSAGE, thread = "mia"), noon))
    }

    @Test fun `4 - old news is no news`() {
        val pizza = event("o1", Kind.ORDER).copy(expiresAt = at("10T11:30"))
        assertEquals(Decision.Drop(Reason.TOO_OLD), doorman.decide(pizza, noon))
    }

    @Test fun `5 - at night an idea waits until the morning, a message does not`() {
        val night = at("10T23:30")
        assertEquals(Decision.Later(at("11T08:00")), doorman.decide(event("i1", Kind.IDEA), night))
        assertEquals(Decision.Later(at("11T08:00")), doorman.decide(event("i1", Kind.IDEA), at("11T03:00")))
        assertEquals(Decision.Ring, doorman.decide(event("m1", Kind.MESSAGE), night))
    }

    @Test fun `6 - an idea that waited may ring in the morning`() {
        doorman.decide(event("i1", Kind.IDEA), at("10T23:30"))
        assertEquals(Decision.Ring, doorman.decide(event("i1", Kind.IDEA), at("11T08:00")))
    }

    @Test fun `7 - an idea for tonight is useless tomorrow`() {
        val tonight = event("i1", Kind.IDEA).copy(expiresAt = at("11T01:00"))
        assertEquals(Decision.Drop(Reason.TOO_OLD), doorman.decide(tonight, at("10T23:30")))
    }

    @Test fun `8 - two ideas a day are enough`() {
        doorman.decide(event("i1", Kind.IDEA), noon)
        doorman.decide(event("i2", Kind.IDEA), at("10T14:00"))
        assertEquals(Decision.Drop(Reason.TOO_MANY), doorman.decide(event("i3", Kind.IDEA), at("10T18:00")))
        assertEquals(Decision.Ring, doorman.decide(event("i4", Kind.IDEA), at("11T12:00")))
    }
}
