package com.androidaccelerator.p05.ch04.cards

import android.app.Activity
import android.os.Bundle
import androidx.recyclerview.widget.RecyclerView

class CardsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val density = resources.displayMetrics.density
        setContentView(RecyclerView(this).apply {
            id = R.id.cards
            layoutManager = CardStackLayoutManager(peek = (24 * density).toInt())
            adapter = CardAdapter(cards = 1000, cardHeight = (220 * density).toInt())
        })
    }
}
