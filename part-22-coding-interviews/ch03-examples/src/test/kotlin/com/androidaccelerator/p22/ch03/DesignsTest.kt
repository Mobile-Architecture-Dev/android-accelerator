package com.androidaccelerator.p22.ch03

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class DesignsTest {
    private val ana = Person("Ana"); private val ben = Person("Ben"); private val cleo = Person("Cleo")

    @Test fun `ten euros for three, and no cent is lost`() {
        assertEquals(listOf(334L, 333L, 333L), Equally(listOf(ana, ben, cleo)).shares(1000).values.toList())
        assertEquals(listOf(500L, 501L), Weighted(mapOf(ana to 1, ben to 1)).shares(1001).values.sorted().toList())
    }

    @Test fun `three dinners, two payments`() {
        val trip = Group()
        trip.add(ana, 9000, Equally(listOf(ana, ben, cleo)))
        trip.add(ben, 3000, Exactly(mapOf(ben to 1000, cleo to 2000)))
        assertEquals(listOf(6000L, -1000L, -5000L), listOf(ana, ben, cleo).map(trip::balanceOf))
        assertEquals(listOf(Payment(cleo, ana, 5000), Payment(ben, ana, 1000)), trip.settle())
    }

    @Test fun `a wrong split changes nothing`() {
        val trip = Group()
        assertFailsWith<IllegalArgumentException> { trip.add(ana, 100, Exactly(mapOf(ben to 99))) }
        assertEquals(0, trip.balanceOf(ana))
    }

    @Test fun `tic-tac-toe`() {
        val game = TicTacToe(3)
        val moves = listOf(0 to 0, 0 to 1, 1 to 1, 0 to 2)
        moves.forEach { (r, c) -> game.play(r, c) }
        assertFailsWith<IllegalArgumentException> { game.play(1, 1) }
        assertEquals(TicTacToe.State.Won(TicTacToe.Player.X), game.play(2, 2))
        assertFailsWith<IllegalStateException> { game.play(2, 0) }
        val draw = TicTacToe(3)
        var end: TicTacToe.State = draw.state
        for ((r, c) in listOf(0 to 0, 0 to 1, 0 to 2, 1 to 1, 1 to 0, 1 to 2, 2 to 1, 2 to 0, 2 to 2)) end = draw.play(r, c)
        assertEquals(TicTacToe.State.Draw, end)
    }

    @Test fun `snakes and ladders with a loaded die`() {
        val rolls = ArrayDeque(listOf(2, 3, 3, 6, 1, 1))
        val game = SnakesAndLadders(10, mapOf(2 to 7, 9 to 1), listOf("Ana", "Ben")) { rolls.removeFirst() }
        game.turn(); assertEquals(7, game.positionOf("Ana")) // ladder
        game.turn(); game.turn()
        assertEquals("Ana", game.winner)
        assertFailsWith<IllegalArgumentException> { SnakesAndLadders(10, mapOf(2 to 5, 5 to 2), listOf("Ana")) { 1 } }
    }

    @Test fun `the elevator finishes its way before it turns around`() {
        val elevator = Elevator(3).apply { request(5); request(1); request(4) }
        val opened = mutableListOf<Int>()
        while (!elevator.isIdle) if (elevator.step()) opened += elevator.floor
        assertEquals(listOf(4, 5, 1), opened)
    }

    @Test fun `the nearest one comes, and it counts the way`() {
        val busy = Elevator(4).apply { request(9) } // on its way up
        val far = Elevator(0)
        val building = Building(listOf(busy, far))
        assertEquals(far, building.call(3))  // busy would have to go to 9 first
        assertEquals(busy, building.call(5))
    }

    private class FakeChannel(override val name: String, val works: Boolean = true) : Channel { override fun send(message: Message) = works }

    @Test fun `notifications follow the rules, and security always gets through`() {
        val push = FakeChannel("push", works = false)
        val mail = FakeChannel("mail")
        val notifier = Notifier(listOf(push, mail), listOf(OptOut(setOf("ana" to Topic.MARKETING)), QuietHours { 23 }))
        assertNull(notifier.send(Message(Topic.ORDER, "ben", "On its way")))
        assertEquals("mail", notifier.send(Message(Topic.SECURITY, "ana", "New login")))
        val noon = Notifier(listOf(mail), listOf(OptOut(setOf("ana" to Topic.MARKETING)), QuietHours { 12 }))
        assertNull(noon.send(Message(Topic.MARKETING, "ana", "Sale")))
        assertEquals("mail", noon.send(Message(Topic.MARKETING, "ben", "Sale")))
    }

    @Test fun `a room is booked only once`() {
        val room = Room()
        val day = listOf(Event("a", 10, 20), Event("b", 20, 30), Event("c", 15, 16), Event("d", 5, 11), Event("e", 0, 40))
        assertEquals(listOf(true, true, false, false, false), day.map(room::book))
        assertEquals(listOf("a", "b"), room.between(12, 21).map { it.title })
        assertEquals(listOf("b"), room.between(20, 21).map { it.title })
    }
}
