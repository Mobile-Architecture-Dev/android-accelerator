package com.androidaccelerator.p19.ch01.bill

/** The part that each platform does on its own: the hour of the day at the user's place. */
expect fun hourOfDay(epochSeconds: Long, timeZone: String): Int
