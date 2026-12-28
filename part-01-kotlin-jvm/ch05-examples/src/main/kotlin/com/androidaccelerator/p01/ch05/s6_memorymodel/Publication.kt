package com.androidaccelerator.p01.ch05.s6_memorymodel

class Menu(val dishes: List<String>)            // val: a final field, safe after construction

class MenuBoard {
    private var draft: List<String> = emptyList()
    @Volatile private var ready = false

    fun publish(dishes: List<String>) {         // thread A
        draft = dishes                          // 1. a plain write
        ready = true                            // 2. 👈 the volatile write rings the bell
    }

    fun read(): List<String>? =                 // thread B
        if (ready) draft else null              // 3. saw the bell, so it sees the draft too
}
