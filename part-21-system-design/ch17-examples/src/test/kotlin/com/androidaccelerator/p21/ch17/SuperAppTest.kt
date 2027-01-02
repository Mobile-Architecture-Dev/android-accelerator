package com.androidaccelerator.p21.ch17

import kotlin.test.Test
import kotlin.test.assertEquals

class SuperAppTest {
    private val modules = listOf(
        Module("core:money", "platform"),
        Module("feature:pay:api", "pay", setOf("core:money")),
        Module("feature:pay:impl", "pay", setOf("feature:pay:api")),
        Module("feature:food:impl", "food", setOf("feature:pay:api")),
        Module("feature:chat:impl", "chat"),
        Module("app", "shell", setOf("feature:pay:impl", "feature:food:impl", "feature:chat:impl")),
    )

    @Test fun `inside is cheap, a contract costs more, and core costs nearly everything`() {
        assertEquals(2, affected(modules, setOf("feature:pay:impl")).size)
        assertEquals(4, affected(modules, setOf("feature:pay:api")).size)
        assertEquals(5, affected(modules, setOf("core:money")).size)
    }

    @Test fun `nobody reaches into the neighbor's kitchen`() {
        assertEquals(emptyList(), forbidden(modules))
        val shortcut = Module("feature:taxi:impl", "taxi", setOf("feature:pay:impl"))
        assertEquals(listOf("feature:taxi:impl -> feature:pay:impl"), forbidden(modules + shortcut))
    }

    @Test fun `a guest gets what's in the contract, and payment always asks`() {
        val host = Host()
        val bikes = Guest("bikes", setOf(Ability.LOCATION, Ability.PAY))
        assertEquals(Decision.Refused("not in the contract"), host.request(bikes, Ability.CAMERA))
        assertEquals(Decision.AskUser, host.request(bikes, Ability.LOCATION))
        Ability.entries.forEach { host.onUserSaidYes(bikes, it) }
        assertEquals(Decision.Allowed, host.request(bikes, Ability.LOCATION))
        assertEquals(Decision.AskUser, host.request(bikes, Ability.PAY))
        assertEquals(Decision.Refused("switched off"), host.request(bikes.copy(enabled = false), Ability.LOCATION))
    }

    @Test fun `the train leaves on time`() = assertEquals(
        listOf("taxi"),
        notOnBoard(listOf(TrainSeat("pay", true, false), TrainSeat("food", false, true), TrainSeat("taxi", false, false))),
    )
}
