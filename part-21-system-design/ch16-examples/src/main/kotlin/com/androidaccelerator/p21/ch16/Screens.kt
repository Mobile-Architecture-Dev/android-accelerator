package com.androidaccelerator.p21.ch16

/** What the server sends. [fallback] is for apps that don't know [type] yet. */
data class Block(
    val type: String,
    val version: Int = 1,
    val props: Map<String, String> = emptyMap(),
    val children: List<Block> = emptyList(),
    val fallback: Block? = null,
)

/** What this app can draw: the type, and up to which version. */
class Catalog(private val known: Map<String, Int>, private val required: Map<String, Set<String>> = emptyMap()) {
    fun canDraw(block: Block): Boolean =
        block.version <= (known[block.type] ?: 0) && block.props.keys.containsAll(required[block.type].orEmpty())

    /** Sent with each request, so that the server doesn't have to guess. */
    fun header(): String = known.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
}

data class Cleaned(val blocks: List<Block>, val skipped: List<String>)

/** One bad block costs one block, and never the screen. */
class Cleaner(private val catalog: Catalog, private val maxDepth: Int = 6, private val maxBlocks: Int = 200) {
    fun clean(blocks: List<Block>): Cleaned {
        val skipped = mutableListOf<String>()
        var left = maxBlocks

        fun visit(block: Block, depth: Int): Block? {
            if (depth > maxDepth || left == 0) return null.also { skipped += "${block.type}: too much" }
            if (!catalog.canDraw(block)) {
                skipped += "${block.type}:${block.version}"
                return block.fallback?.let { visit(it, depth) }
            }
            left--
            return block.copy(children = block.children.mapNotNull { visit(it, depth + 1) })
        }
        return Cleaned(blocks.mapNotNull { visit(it, 1) }, skipped)
    }
}
