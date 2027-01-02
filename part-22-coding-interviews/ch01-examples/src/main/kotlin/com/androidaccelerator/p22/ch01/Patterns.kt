package com.androidaccelerator.p22.ch01

// Fourteen patterns, one small example each. This is how they'd look in a plain editor.

/** 1. Hashing: "have I seen the partner already?" O(n) */
fun pairFor(prices: IntArray, budget: Int): Pair<Int, Int>? {
    val seen = HashMap<Int, Int>() // price -> index
    for ((i, price) in prices.withIndex()) {
        seen[budget - price]?.let { return it to i }
        seen[price] = i
    }
    return null
}

/** 2. Two pointers: the input is sorted, so each step rules out a whole row. O(n), no memory */
fun sortedPairFor(sorted: IntArray, target: Int): Pair<Int, Int>? {
    var left = 0
    var right = sorted.lastIndex
    while (left < right) {
        val sum = sorted[left] + sorted[right]
        if (sum == target) return left to right
        if (sum < target) left++ else right--
    }
    return null
}

/** 3. Sliding window: the longest piece without a repeated character. O(n) */
fun longestWithoutRepeat(text: String): Int {
    val lastSeen = HashMap<Char, Int>()
    var start = 0
    var best = 0
    for ((end, c) in text.withIndex()) {
        lastSeen[c]?.let { start = maxOf(start, it + 1) } // 👈 the window never moves back
        lastSeen[c] = end
        best = maxOf(best, end - start + 1)
    }
    return best
}

/** 4. Prefix sums: how many pieces add up to the goal? Works with negative numbers, too. O(n) */
fun piecesWithSum(values: IntArray, goal: Int): Int {
    val seen = hashMapOf(0 to 1) // 👈 the empty start counts
    var sum = 0
    var count = 0
    for (v in values) {
        sum += v
        count += seen[sum - goal] ?: 0
        seen[sum] = (seen[sum] ?: 0) + 1
    }
    return count
}

/** 5. Monotonic stack: how many days until it gets warmer? O(n), as each day goes in and out once */
fun daysUntilWarmer(temperatures: IntArray): IntArray {
    val answer = IntArray(temperatures.size)
    val waiting = ArrayDeque<Int>() // days that are still looking for a warmer one
    for ((day, t) in temperatures.withIndex()) {
        while (waiting.isNotEmpty() && temperatures[waiting.last()] < t) {
            val earlier = waiting.removeLast()
            answer[earlier] = day - earlier
        }
        waiting.addLast(day)
    }
    return answer
}

/** 6. Binary search for a border: the first broken build. That's `git bisect`. O(log n) */
fun firstBroken(builds: Int, isBroken: (Int) -> Boolean): Int {
    var low = 1
    var high = builds // 👈 the answer is always in low..high
    while (low < high) {
        val mid = low + (high - low) / 2
        if (isBroken(mid)) high = mid else low = mid + 1
    }
    return low
}

/** 7. BFS: the fewest taps from one screen to another. O(screens + buttons) */
fun fewestTaps(buttons: Map<String, List<String>>, from: String, to: String): Int? {
    val distance = hashMapOf(from to 0)
    val queue = ArrayDeque(listOf(from))
    while (queue.isNotEmpty()) {
        val screen = queue.removeFirst()
        if (screen == to) return distance.getValue(screen)
        for (next in buttons[screen].orEmpty()) {
            if (next in distance) continue
            distance[next] = distance.getValue(screen) + 1 // 👈 mark when adding, not when removing
            queue.addLast(next)
        }
    }
    return null
}

class Box(val id: String, vararg val children: Box)

/** 8. Trees: the smallest box that contains both. Ask the children, then decide. O(n) */
fun smallestBoxWith(root: Box?, a: String, b: String): Box? {
    if (root == null || root.id == a || root.id == b) return root
    val found = root.children.mapNotNull { smallestBoxWith(it, a, b) }
    return if (found.size > 1) root else found.firstOrNull()
}

/** 9. Topological sort: in which order do the libraries start? Null if they wait in a circle. O(n + edges) */
fun startOrder(needs: Map<String, List<String>>): List<String>? {
    val missing = HashMap<String, Int>()
    val waitingFor = HashMap<String, MutableList<String>>()
    for ((name, others) in needs) {
        missing[name] = (missing[name] ?: 0) + others.size
        for (other in others) {
            missing.putIfAbsent(other, 0)
            waitingFor.getOrPut(other) { mutableListOf() } += name
        }
    }
    val ready = ArrayDeque(missing.filterValues { it == 0 }.keys.sorted())
    val order = mutableListOf<String>()
    while (ready.isNotEmpty()) {
        val name = ready.removeFirst().also { order += it }
        for (next in waitingFor[name].orEmpty()) {
            val left = missing.getValue(next) - 1
            missing[next] = left
            if (left == 0) ready.addLast(next)
        }
    }
    return order.takeIf { it.size == missing.size } // 👈 somebody left over? A circle
}

/** 11. Intervals: sort by start, and then only look at the last one. O(n log n) */
fun merge(meetings: List<IntRange>): List<IntRange> {
    val result = mutableListOf<IntRange>()
    for (next in meetings.sortedBy { it.first }) {
        val last = result.lastOrNull()
        if (last != null && next.first <= last.last) {
            result[result.lastIndex] = last.first..maxOf(last.last, next.last) // 👈 one may lie inside the other
        } else {
            result += next
        }
    }
    return result
}

/** 12. Backtracking: every set of prices that costs exactly this much. Choose, go on, take back */
fun bundles(prices: List<Int>, total: Int): List<List<Int>> {
    val result = mutableListOf<List<Int>>()
    val chosen = mutableListOf<Int>()
    fun go(from: Int, left: Int) {
        if (left == 0) { result += chosen.toList(); return } // 👈 a copy, as `chosen` goes on changing
        for (i in from..prices.lastIndex) {
            if (prices[i] > left) continue
            chosen += prices[i]
            go(i + 1, left - prices[i])
            chosen.removeAt(chosen.lastIndex)
        }
    }
    go(0, total)
    return result
}

/** 13. Dynamic programming: the fewest coins for an amount. O(amount * coins) */
fun fewestCoins(coins: List<Int>, amount: Int): Int? {
    val best = IntArray(amount + 1) { amount + 1 } // amount + 1 means "impossible"
    best[0] = 0
    for (sum in 1..amount) {
        for (coin in coins) {
            if (coin <= sum) best[sum] = minOf(best[sum], best[sum - coin] + 1)
        }
    }
    return best[amount].takeIf { it <= amount }
}

/** 14. Union-find: who belongs together? Nearly O(1) per question */
class Groups(size: Int) {
    private val parent = IntArray(size) { it }
    var count = size
        private set

    fun find(x: Int): Int {
        var root = x
        while (parent[root] != root) {
            parent[root] = parent[parent[root]] // 👈 shortens the way for the next one
            root = parent[root]
        }
        return root
    }

    fun join(a: Int, b: Int): Boolean {
        val ra = find(a)
        val rb = find(b)
        if (ra == rb) return false
        parent[ra] = rb
        count--
        return true
    }
}
