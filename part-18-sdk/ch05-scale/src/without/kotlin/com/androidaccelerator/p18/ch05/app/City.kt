package com.androidaccelerator.p18.ch05.app

fun city(json: String): String = json.substringAfter("city\":\"").substringBefore('"')
