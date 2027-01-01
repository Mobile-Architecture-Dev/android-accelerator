package com.androidaccelerator.p18.ch05.app

import com.androidaccelerator.p18.parcel.Parcels
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

fun city(json: String): String = runBlocking { Parcels.track(json).first().city }
