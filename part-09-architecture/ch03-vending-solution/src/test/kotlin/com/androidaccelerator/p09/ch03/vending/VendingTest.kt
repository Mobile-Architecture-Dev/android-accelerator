package com.androidaccelerator.p09.ch03.vending

import java.io.File
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class VendingTest {
    private val full = MachineState(stock = mapOf("A1" to Snack("Chips", 150, 2), "A2" to Snack("Gum", 80, 0)))
    private fun MachineState.after(vararg intents: MachineIntent) = intents.fold(Next(this)) { next, intent -> reduce(next.state, intent) }

    @Test fun `1 coins add up`() = assertEquals(150, full.after(MachineIntent.Coin(100), MachineIntent.Coin(50)).state.credit)

    @Test fun `2 too little money, and it says how much is missing`() {
        val next = full.after(MachineIntent.Coin(100), MachineIntent.Select("A1"))
        assertEquals("0.50 missing", next.state.message); assertEquals(emptyList(), next.effects); assertEquals(100, next.state.credit)
    }

    @Test fun `3 enough money, and the machine starts to work`() {
        val next = full.after(MachineIntent.Coin(200), MachineIntent.Select("A1"))
        assertEquals("A1", next.state.dispensing); assertEquals(listOf<MachineEffect>(MachineEffect.Dispense("A1")), next.effects)
    }

    @Test fun `4 an impatient second tap changes nothing`() {
        val working = full.after(MachineIntent.Coin(400), MachineIntent.Select("A1")).state
        assertEquals(Next(working), reduce(working, MachineIntent.Select("A1")))
        assertEquals(Next(working), reduce(working, MachineIntent.Refund))
    }

    @Test fun `5 delivered, paid, and the change comes`() {
        val next = full.after(MachineIntent.Coin(200), MachineIntent.Select("A1"), MachineIntent.Delivered)
        assertEquals(1, next.state.stock["A1"]?.left); assertEquals(0, next.state.credit); assertEquals(null, next.state.dispensing)
        assertEquals(listOf<MachineEffect>(MachineEffect.GiveBack(50)), next.effects)
    }

    @Test fun `6 sold out`() {
        val next = full.after(MachineIntent.Coin(100), MachineIntent.Select("A2"))
        assertEquals("Gum is sold out", next.state.message); assertEquals(100, next.state.credit); assertEquals(emptyList(), next.effects)
    }

    @Test fun `7 stuck, and nobody loses money`() {
        val next = full.after(MachineIntent.Coin(200), MachineIntent.Select("A1"), MachineIntent.Jammed)
        assertEquals(200, next.state.credit); assertEquals(null, next.state.dispensing); assertEquals(2, next.state.stock["A1"]?.left)
        assertEquals(listOf<MachineEffect>(MachineEffect.GiveBack(200)), next.state.let { reduce(it, MachineIntent.Refund) }.effects)
    }

    @Test fun `8 the machine runs each effect once, and the answer comes back as an intent`() = runTest {
        val done = CopyOnWriteArrayList<MachineEffect>()
        val machine = Machine(full, backgroundScope) { effect -> done += effect; if (effect is MachineEffect.Dispense) MachineIntent.Delivered else null }
        listOf(MachineIntent.Coin(200), MachineIntent.Select("A1"), MachineIntent.Select("A1")).forEach(machine::send)
        testScheduler.runCurrent()
        assertEquals(listOf(MachineEffect.Dispense("A1"), MachineEffect.GiveBack(50)), done.toList())
        assertEquals(1, machine.state.value.stock["A1"]?.left)
    }

    @Test fun `9 no coin gets lost, even if many come at once`() = runTest {
        val machine = Machine(full, backgroundScope) { null }
        withContext(Dispatchers.Default) { coroutineScope { List(100) { async { repeat(100) { machine.send(MachineIntent.Coin(1)) } } }.awaitAll() } }
        assertEquals(10_000, machine.state.value.credit)
    }

    @Test fun `10 the reducer does nothing but calculate`() {
        val code = File("src/main/kotlin").walk().first { it.name == "Reducer.kt" }.readText()
        assertTrue(full.after(MachineIntent.Coin(5)).state.credit == 5 && listOf("suspend", "launch", "currentTimeMillis", "println").none { it in code })
    }
}
