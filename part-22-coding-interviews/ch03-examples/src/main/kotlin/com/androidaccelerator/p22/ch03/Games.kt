package com.androidaccelerator.p22.ch03

import kotlin.math.abs

/** n x n. Each move is O(1), as we count instead of searching the whole board. */
class TicTacToe(private val n: Int) {
    enum class Player(val value: Int) { X(1), O(-1) }
    sealed interface State {
        data class Turn(val player: Player) : State
        data class Won(val player: Player) : State
        data object Draw : State
    }

    private val cells = Array(n) { arrayOfNulls<Player>(n) }
    private val rows = IntArray(n)
    private val columns = IntArray(n)
    private var falling = 0
    private var rising = 0
    private var free = n * n
    var state: State = State.Turn(Player.X)
        private set

    fun play(row: Int, column: Int): State {
        val player = (state as? State.Turn)?.player ?: error("The game is over")
        require(cells[row][column] == null) { "Taken" }
        cells[row][column] = player
        free--
        rows[row] += player.value
        columns[column] += player.value
        if (row == column) falling += player.value
        if (row + column == n - 1) rising += player.value
        val won = listOf(rows[row], columns[column], falling, rising).any { abs(it) == n } // 👈 n in a row, all the same
        state = when {
            won -> State.Won(player)
            free == 0 -> State.Draw
            else -> State.Turn(if (player == Player.X) Player.O else Player.X)
        }
        return state
    }
}

fun interface Dice { fun roll(): Int } // 👈 chance comes from outside, so a test can decide

class SnakesAndLadders(private val last: Int, private val jumps: Map<Int, Int>, private val players: List<String>, private val dice: Dice) {
    init { require(jumps.none { (from, to) -> from == to || from !in 1..<last || to in jumps }) { "Bad board" } }

    private val positions = players.associateWith { 0 }.toMutableMap()
    private var next = 0
    var winner: String? = null
        private set

    fun turn() {
        check(winner == null)
        val player = players[next]
        val target = positions.getValue(player) + dice.roll()
        if (target <= last) positions[player] = jumps[target] ?: target // over the edge: stay
        if (positions[player] == last) winner = player
        next = (next + 1) % players.size
    }

    fun positionOf(player: String) = positions.getValue(player)
}
