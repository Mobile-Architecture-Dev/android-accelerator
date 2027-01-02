package com.androidaccelerator.p20.ch02.traps

/** Nine answers to the same prompt. One of them is right. Don't peek before you have set your traps. */
object Candidates {
    val right: Maker = { limit ->
        object : RecentSearches {
            private val list = ArrayDeque<String>()
            override fun add(query: String) {
                val text = query.trim()
                if (text.isEmpty()) return
                list.removeAll { it.equals(text, ignoreCase = true) }
                list.addFirst(text)
                while (list.size > limit) list.removeLast()
            }
            override fun all() = list.toList()
        }
    }

    val oldestFirst = variant { list, text, limit ->
        list.removeAll { it.equals(text, ignoreCase = true) }
        list.add(text)
        while (list.size > limit) list.removeAt(0)
    }
    val keepsDuplicates = variant { list, text, limit ->
        if (list.firstOrNull() != text) list.add(0, text)
        while (list.size > limit) list.removeAt(list.lastIndex)
    }
    val repeatedStaysDown = variant { list, text, limit ->
        if (list.none { it.equals(text, ignoreCase = true) }) list.add(0, text)
        while (list.size > limit) list.removeAt(list.lastIndex)
    }
    val upperAndLowerCase = variant { list, text, limit ->
        list.remove(text)
        list.add(0, text)
        while (list.size > limit) list.removeAt(list.lastIndex)
    }
    val oneTooMany = variant { list, text, limit ->
        list.removeAll { it.equals(text, ignoreCase = true) }
        if (list.size > limit) list.removeAt(list.lastIndex)
        list.add(0, text)
    }
    val keepsSpaces = variant(clean = { it }) { list, text, limit ->
        list.removeAll { it.equals(text, ignoreCase = true) }
        list.add(0, text)
        while (list.size > limit) list.removeAt(list.lastIndex)
    }
    val forgetsWhenFull = variant { list, text, limit ->
        if (list.size == limit) list.removeAt(list.lastIndex)
        list.removeAll { it.equals(text, ignoreCase = true) }
        list.add(0, text)
    }
    val givesAwayItsList: Maker = { limit ->
        object : RecentSearches {
            private val list = mutableListOf<String>()
            override fun add(query: String) {
                val text = query.trim().ifEmpty { return }
                list.removeAll { it.equals(text, ignoreCase = true) }
                list.add(0, text)
                while (list.size > limit) list.removeAt(list.lastIndex)
            }
            override fun all(): List<String> = list
        }
    }

    private fun variant(clean: (String) -> String = String::trim, put: (MutableList<String>, String, Int) -> Unit): Maker = { limit ->
        object : RecentSearches {
            private val list = mutableListOf<String>()
            override fun add(query: String) {
                if (query.isNotBlank()) put(list, clean(query), limit)
            }
            override fun all() = list.toList()
        }
    }
}
