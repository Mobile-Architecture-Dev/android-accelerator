package com.androidaccelerator.p03.ch05.menu

import android.app.Activity
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val start = SystemClock.elapsedRealtime()
        val lines = MenuBoard(MenuParser(menuText(dishes = 20_000)).parse()).lines()
        Log.i("FirstLaunch", "menu ready after ${SystemClock.elapsedRealtime() - start} ms")
        setContentView(TextView(this).apply { textSize = 20f; text = lines.joinToString("\n") })
    }
}

/** Stands for a file from the server. */
fun menuText(dishes: Int): String = buildString {
    repeat(dishes) { i ->
        append("Cake number ").append(i).append(';')
        append(i % 9 + 1).append(',').append(10 + i % 90).append(';')
        append(if (i % 3 == 0) "sweet|fruit" else "salty|warm|new").append('\n')
    }
}
