package com.androidaccelerator.p05.ch04

import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TextHolder(val text: TextView) : RecyclerView.ViewHolder(text)

/** Counts how often a view is created, and writes down every bind. */
class CountingAdapter(private val rows: Int, private val rowHeight: Int, stableIds: Boolean = false) : RecyclerView.Adapter<TextHolder>() {
    var created = 0
    val bound = mutableListOf<Int>()

    init {
        setHasStableIds(stableIds)
    }

    fun reset() {
        created = 0
        bound.clear()
    }

    override fun getItemCount() = rows
    override fun getItemId(position: Int) = position.toLong()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TextHolder {
        created++
        return TextHolder(TextView(parent.context).apply { layoutParams = RecyclerView.LayoutParams(MATCH_PARENT, rowHeight) })
    }

    override fun onBindViewHolder(holder: TextHolder, position: Int) {
        bound.add(position)
        holder.text.text = position.toString()
    }
}
