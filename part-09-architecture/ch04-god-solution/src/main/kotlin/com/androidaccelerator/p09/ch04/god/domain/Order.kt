package com.androidaccelerator.p09.ch04.god.domain

data class Order(val id: Int, val item: String, val cents: Int, val state: OrderState)

enum class OrderState { OnItsWay, Delivered, Unknown }
