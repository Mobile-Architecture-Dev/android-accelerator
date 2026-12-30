package com.androidaccelerator.p14.ch05.traffic

class Helicopter : TrafficHelicopter {
    private val head = Regex("""^"(.+?)" (?:daemon )?prio=\d+ tid=(\d+) (\w+)""")
    private val wanted = Regex("""- waiting to lock <(\w+)>.*?(?:held by thread (\d+))?$""")
    private val locked = Regex("""- locked <(\w+)>""")

    override fun look(dump: String): List<Car> = dump.split(Regex("\\n\\s*\\n")).mapNotNull { block ->
        val lines = block.trim('\n').lines()
        val (name, tid, state) = lines.firstNotNullOfOrNull { head.find(it) }?.destructured ?: return@mapNotNull null
        Car(
            name, tid.toInt(), state,
            frames = lines.map { it.trim() }.filter { it.startsWith("at ") }.map { it.removePrefix("at ") },
            waitsFor = lines.firstNotNullOfOrNull { wanted.find(it) }?.let { Wanted(it.groupValues[1], it.groupValues[2].toIntOrNull()) },
            holds = lines.mapNotNull { locked.find(it)?.groupValues?.get(1) }.toSet(),
        )
    }

    override fun diagnose(cars: List<Car>, ours: String): Diagnosis {
        val main = cars.first { it.name == "main" }
        val road = mutableListOf(main)
        while (true) {
            val wants = road.last().waitsFor ?: break
            val holder = cars.find { it.tid == wants.heldBy } ?: cars.find { wants.lock in it.holds && it !== road.last() } ?: break
            if (holder in road) return Diagnosis(Cause.DEADLOCK, (road + holder).map { it.name }, main.ownLine(ours))
            road += holder
        }
        val end = road.last()
        val cause = if (road.size > 1 || main.waitsFor != null) Cause.LOCK else reason(main)
        return Diagnosis(cause, road.map { it.name }, end.ownLine(ours))
    }

    private fun Car.ownLine(ours: String) = frames.firstOrNull { it.startsWith(ours) }

    private fun reason(car: Car): Cause {
        val top = car.frames.take(12) // the reason is at the top. At the bottom, everybody looks the same
        fun any(vararg parts: String) = top.any { line -> parts.any { it in line } }
        return when {
            car.frames.firstOrNull()?.startsWith("android.os.MessageQueue.nativePollOnce") == true -> Cause.ALREADY_IDLE
            any("android.os.BinderProxy.transact") -> Cause.OTHER_PROCESS
            car.state == "Sleeping" -> Cause.SLEEPING
            any("libcore.io.Linux.", "java.io.FileDescriptor.sync", "android.database.sqlite.SQLiteConnection.native", "QueuedWork.waitToFinish") -> Cause.DISK
            else -> Cause.BUSY
        }
    }
}
