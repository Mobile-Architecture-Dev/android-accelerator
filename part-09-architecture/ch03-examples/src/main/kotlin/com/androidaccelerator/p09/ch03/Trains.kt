package com.androidaccelerator.p09.ch03

data class Train(val time: String, val to: String)

/** The same screen, five times: type in a station, see the next trains. */
fun interface TrainServer { suspend fun next(station: String): List<Train> }
