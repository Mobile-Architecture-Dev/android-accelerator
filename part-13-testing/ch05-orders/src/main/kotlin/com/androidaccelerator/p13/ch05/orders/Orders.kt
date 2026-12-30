package com.androidaccelerator.p13.ch05.orders

interface Orders {
    fun add(book: String)
    fun all(): List<String>
}
