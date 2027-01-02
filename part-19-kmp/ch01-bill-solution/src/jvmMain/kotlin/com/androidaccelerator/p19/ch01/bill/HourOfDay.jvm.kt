package com.androidaccelerator.p19.ch01.bill

import java.time.Instant
import java.time.ZoneId

actual fun hourOfDay(epochSeconds: Long, timeZone: String): Int =
    Instant.ofEpochSecond(epochSeconds).atZone(ZoneId.of(timeZone)).hour
