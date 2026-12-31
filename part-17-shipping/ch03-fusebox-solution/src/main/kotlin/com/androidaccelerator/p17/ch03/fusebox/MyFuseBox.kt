package com.androidaccelerator.p17.ch03.fusebox

class MyFuseBox(private val disk: Disk) : FuseBox {
    @Volatile private var session: Map<String, String> = emptyMap()
    @Volatile private var latest: Map<String, String> = emptyMap()
    private val blown = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

    override fun startSession() {
        // Twice in a row, we didn't reach the first screen. Perhaps it's the values. So start without them.
        val safeMode = disk.failedStarts >= MAX_FAILED_STARTS
        disk.failedStarts++
        session = if (safeMode) emptyMap() else disk.values
        latest = session
        blown.clear()
    }

    override fun startSucceeded() { disk.failedStarts = 0 }

    override fun onFetched(values: Map<String, String>) {
        disk.values = values // Everything, so that deleted flags disappear, too.
        latest = values
    }

    override fun get(flag: Flag): Boolean {
        val now = session.read(flag)
        if (flag.kind == Kind.RELEASE) return now
        if (flag.key in blown) return false
        // Off works at once. On again only at the next start: a fuse doesn't flicker.
        val on = now && latest.read(flag)
        if (!on) blown += flag.key
        return on
    }

    private fun Map<String, String>.read(flag: Flag) = this[flag.key]?.toBooleanStrictOrNull() ?: flag.default
}
