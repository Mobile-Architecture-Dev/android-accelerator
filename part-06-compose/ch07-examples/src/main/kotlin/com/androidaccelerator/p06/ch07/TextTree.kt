package com.androidaccelerator.p06.ch07

import androidx.compose.runtime.AbstractApplier
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ComposeNode

/** No Android here. Compose's runtime builds any tree you like. */
class TextNode(var text: String = "") {
    val children = mutableListOf<TextNode>()
    override fun toString() = if (children.isEmpty()) text else "$text$children"
}

/** Knows how to insert, move and remove. The runtime decides when. */
class TextApplier(root: TextNode, private val log: MutableList<String>) : AbstractApplier<TextNode>(root) {
    override fun insertTopDown(index: Int, instance: TextNode) = Unit        // we build from the bottom up
    override fun insertBottomUp(index: Int, instance: TextNode) {
        log += "insert ${instance.text}"
        current.children.add(index, instance)
    }
    override fun remove(index: Int, count: Int) {
        log += "remove $count at $index"
        current.children.remove(index, count)
    }
    override fun move(from: Int, to: Int, count: Int) {
        log += "move $from to $to"
        current.children.move(from, to, count)
    }
    override fun onClear() = root.children.clear()
}

@Composable
fun Item(text: String, content: @Composable () -> Unit = {}) {
    ComposeNode<TextNode, TextApplier>(
        factory = { TextNode() },
        update = { set(text) { this.text = it } },         // only if the text has changed
        content = content,
    )
}
