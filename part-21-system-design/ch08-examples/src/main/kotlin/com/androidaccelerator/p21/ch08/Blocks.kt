package com.androidaccelerator.p21.ch08

/** A note as a list of paragraphs. Each one has its own version, so most changes never meet. */
data class Block(val id: String, val text: String, val version: Int)

sealed interface Merge {
    data class Done(val block: Block) : Merge

    /** Both have changed the same paragraph. Keep both, and let the person decide. */
    data class KeepBoth(val server: Block, val mine: String) : Merge
}

fun merge(base: Block, mine: String, server: Block): Merge = when {
    server.version == base.version -> Merge.Done(server.copy(text = mine))
    mine == base.text || mine == server.text -> Merge.Done(server)
    else -> Merge.KeepBoth(server, mine)
}
