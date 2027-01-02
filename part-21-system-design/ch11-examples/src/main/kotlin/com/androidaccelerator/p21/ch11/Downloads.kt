package com.androidaccelerator.p21.ch11

data class Saved(val film: String, val megabytes: Int, val rightsUntil: Long, val finishedAt: Long?, val lastPlayed: Long)

enum class Playable { YES, RENEW_ONLINE, EXPIRED }

/** The license decides, and not the file. Renew early, as long as there's a network. */
fun playable(saved: Saved, now: Long, online: Boolean, renewBeforeMillis: Long): Playable = when {
    now >= saved.rightsUntil -> if (online) Playable.RENEW_ONLINE else Playable.EXPIRED
    online && saved.rightsUntil - now < renewBeforeMillis -> Playable.RENEW_ONLINE
    else -> Playable.YES
}

/** What may go if there's no more space: first what's expired, and then what was watched to the end. */
fun suggestToDelete(films: List<Saved>, now: Long, neededMegabytes: Int): List<String> {
    val candidates = films.filter { it.rightsUntil <= now }.sortedBy { it.rightsUntil } +
        films.filter { it.rightsUntil > now && it.finishedAt != null }.sortedBy { it.finishedAt }
    var free = 0
    return candidates.takeWhile { film -> (free < neededMegabytes).also { free += film.megabytes } }.map { it.film }
}
