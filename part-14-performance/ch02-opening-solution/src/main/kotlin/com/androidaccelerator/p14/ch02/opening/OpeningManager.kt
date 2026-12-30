package com.androidaccelerator.p14.ch02.opening

class OpeningManager : Manager {
    override fun plan(tasks: List<Task>, workers: Int): Plan {
        val sorted = sort(tasks)
        val end = HashMap<String, Int>()
        val slots = ArrayList<Slot>()
        var mainFree = 0
        val free = IntArray(workers)
        var stageStart = 0
        for (stage in Stage.entries) {
            val open = sorted.filter { it.stage == stage }.toMutableList()
            mainFree = maxOf(mainFree, stageStart)
            for (i in free.indices) free[i] = maxOf(free[i], stageStart)
            while (open.isNotEmpty()) {
                // Of all the tasks that could be next: the one that can start first. If it's a tie, the longest chain.
                val next = open.filter { t -> t.needs.all { it in end } }.minWith(
                    compareBy({ t -> maxOf(ready(t, end), if (t.mainThread) mainFree else free.min()) }, { -chain(it, open) }),
                )
                val worker = free.indices.minBy { free[it] }
                val start = maxOf(ready(next, end), if (next.mainThread) mainFree else free[worker])
                val done = start + next.ms
                if (next.mainThread) mainFree = done else free[worker] = done
                end[next.name] = done
                slots += Slot(next.name, start, done, next.mainThread)
                open -= next
            }
            if (stage == Stage.BEFORE_DOORS) stageStart = slots.maxOfOrNull { it.endMs } ?: 0
        }
        return Plan(slots, stageStart)
    }

    override fun criticalPath(tasks: List<Task>): List<String> {
        val best = HashMap<String, Pair<Int, List<String>>>()
        for (task in sort(tasks).filter { it.stage == Stage.BEFORE_DOORS }) {
            val before = task.needs.map(best::getValue).maxByOrNull { it.first } ?: (0 to emptyList())
            best[task.name] = before.first + task.ms to before.second + task.name
        }
        return best.values.maxByOrNull { it.first }?.second.orEmpty()
    }

    private fun ready(task: Task, end: Map<String, Int>) = task.needs.maxOfOrNull { end.getValue(it) } ?: 0

    private fun chain(task: Task, open: List<Task>): Int =
        task.ms + (open.filter { task.name in it.needs }.maxOfOrNull { chain(it, open) } ?: 0)

    /** Dependencies first. Finds circles, unknown names, and tasks that need somebody from a later stage. */
    private fun sort(tasks: List<Task>): List<Task> {
        val byName = tasks.associateBy { it.name }
        val done = LinkedHashSet<Task>()
        fun visit(task: Task, path: List<String>) {
            if (task in done) return
            if (task.name in path) throw BadPlan("A circle: ${(path.dropWhile { it != task.name } + task.name).joinToString(" -> ")}")
            for (name in task.needs) {
                val needed = byName[name] ?: throw BadPlan("${task.name} needs $name, but nobody knows it")
                if (needed.stage > task.stage) throw BadPlan("${task.name} needs $name, but that comes later")
                visit(needed, path + task.name)
            }
            done += task
        }
        tasks.forEach { visit(it, emptyList()) }
        return done.toList()
    }
}
