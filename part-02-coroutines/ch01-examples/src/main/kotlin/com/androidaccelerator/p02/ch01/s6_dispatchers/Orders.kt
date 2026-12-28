package com.androidaccelerator.p02.ch01.s6_dispatchers

data class Order(val id: String)

/** Blocking, like many older database and network APIs. */
fun interface OrderDao {
    fun insert(order: Order)
}
