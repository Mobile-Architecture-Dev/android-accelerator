package com.androidaccelerator.p05.ch04.cards

import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CardAdapter(private val cards: Int, private val cardHeight: Int) : RecyclerView.Adapter<CardAdapter.Holder>() {
    var created = 0
        private set

    class Holder(val text: TextView) : RecyclerView.ViewHolder(text)

    override fun getItemCount() = cards

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        created++
        return Holder(TextView(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(MATCH_PARENT, cardHeight)
            gravity = Gravity.CENTER
            textSize = 24f
        })
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.text.text = holder.itemView.context.getString(R.string.card, position + 1)
        holder.text.setBackgroundColor(Color.HSVToColor(floatArrayOf(position * 47f % 360, 0.35f, 0.95f)))
    }
}
