package com.androidaccelerator.p22.ch03

import java.util.PriorityQueue

@JvmInline value class Person(val name: String)

/** How an amount is divided. A new kind is a new class, and nothing else changes. Amounts are in cents. */
fun interface Split {
    fun shares(total: Long): Map<Person, Long>
}

class Equally(private val people: List<Person>) : Split {
    override fun shares(total: Long) = Weighted(people.associateWith { 1 }).shares(total)
}

class Weighted(private val weights: Map<Person, Int>) : Split {
    init { require(weights.isNotEmpty() && weights.values.all { it > 0 }) }

    override fun shares(total: Long): Map<Person, Long> {
        val sum = weights.values.sum()
        val rounded = weights.mapValues { (_, w) -> total * w / sum }
        var cents = total - rounded.values.sum() // 👈 what rounding has lost. Somebody has to pay it
        return rounded.mapValues { (_, share) -> if (cents > 0) { cents--; share + 1 } else share }
    }
}

class Exactly(private val amounts: Map<Person, Long>) : Split {
    override fun shares(total: Long): Map<Person, Long> {
        require(amounts.values.sum() == total) { "${amounts.values.sum()} isn't $total" }
        return amounts
    }
}

data class Payment(val from: Person, val to: Person, val cents: Long)

class Group {
    private val balance = HashMap<Person, Long>() // above zero: gets money back. All together are always zero

    fun add(paidBy: Person, cents: Long, split: Split) {
        require(cents > 0)
        val shares = split.shares(cents) // 👈 may fail, and then nothing has changed yet
        balance.merge(paidBy, cents, Long::plus)
        for ((person, share) in shares) balance.merge(person, -share, Long::plus)
    }

    fun balanceOf(person: Person): Long = balance[person] ?: 0

    /** The one with the most debt pays the one who's owed the most. At most n - 1 payments. */
    fun settle(): List<Payment> {
        val byAmount = compareByDescending<Pair<Person, Long>> { it.second }.thenBy { it.first.name }
        val owed = PriorityQueue(byAmount)
        val owes = PriorityQueue(byAmount)
        for ((person, b) in balance) if (b > 0) owed += person to b else if (b < 0) owes += person to -b
        return buildList {
            while (owes.isNotEmpty()) {
                val (from, debt) = owes.poll()
                val (to, credit) = owed.poll()
                val cents = minOf(debt, credit)
                add(Payment(from, to, cents))
                if (debt > cents) owes += from to debt - cents
                if (credit > cents) owed += to to credit - cents
            }
        }
    }
}
