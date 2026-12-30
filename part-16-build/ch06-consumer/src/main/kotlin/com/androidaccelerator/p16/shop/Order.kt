package com.androidaccelerator.p16.shop

import com.androidaccelerator.p16.testdata.TestData

@TestData data class Buyer(val name: String, val vip: Boolean)

@TestData data class Order(val id: String, val items: Int, val buyer: Buyer, val note: String?)

fun Order.shippingIsFree(): Boolean = buyer.vip || items >= 5
