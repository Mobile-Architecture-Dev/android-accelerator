package com.androidaccelerator.p05.ch04

import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

data class Order(val id: Long, val dish: String, val minutesLeft: Int)

/** What has changed, if it's only the time. */
data object TimeChanged

object OrderDiff : DiffUtil.ItemCallback<Order>() {
    override fun areItemsTheSame(oldItem: Order, newItem: Order) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Order, newItem: Order) = oldItem == newItem

    override fun getChangePayload(oldItem: Order, newItem: Order): Any? =
        if (oldItem.copy(minutesLeft = newItem.minutesLeft) == newItem) TimeChanged else null
}

class OrderAdapter(diff: DiffUtil.ItemCallback<Order> = OrderDiff) : ListAdapter<Order, TextHolder>(diff) {
    val log = mutableListOf<String>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TextHolder {
        log += "create"
        return TextHolder(TextView(parent.context).apply { layoutParams = RecyclerView.LayoutParams(MATCH_PARENT, 200) })
    }

    override fun onBindViewHolder(holder: TextHolder, position: Int) {
        val order = getItem(position)
        log += "bind ${order.id}"
        holder.text.text = holder.itemView.context.getString(R.string.order, order.dish, order.minutesLeft)
    }

    override fun onBindViewHolder(holder: TextHolder, position: Int, payloads: List<Any>) {
        if (payloads.isEmpty() || payloads.any { it != TimeChanged }) return onBindViewHolder(holder, position)
        val order = getItem(position)
        log += "only the time of ${order.id}"
        holder.text.text = holder.itemView.context.getString(R.string.order, order.dish, order.minutesLeft)
    }
}
