package com.androidaccelerator.p06.ch06.deck

import androidx.compose.ui.graphics.Color

data class Pizza(val name: String, val color: Color, val text: String)

val menu = listOf(
    Pizza("Margherita", Color(0xFFE57373), "Tomato, mozzarella, basil."),
    Pizza("Funghi", Color(0xFFBCAAA4), "Mushrooms, and lots of them."),
    Pizza("Hawaii", Color(0xFFFFD54F), "Yes, pineapple. Swipe with care."),
    Pizza("Quattro Formaggi", Color(0xFFFFF176), "Four cheeses, no regrets."),
)
