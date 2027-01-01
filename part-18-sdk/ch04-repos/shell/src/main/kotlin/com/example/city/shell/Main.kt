package com.example.city.shell

import com.example.city.maps.Maps
import com.example.city.net.Net
import com.example.city.pay.Pay

/** The only place that knows everybody. */
fun main() {
    val net = Net()
    println(Pay(net, session = { "user-7" }).pay())
    println(Maps(net).show())
}
