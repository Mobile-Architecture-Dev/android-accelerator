package com.androidaccelerator.p04.ch02.steps

import android.app.Application
import android.content.Context
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList

/** The server. It knows each order by its key, and doesn't deliver the same one twice. */
class Server {
    val orders = CopyOnWriteArrayList<String>()
    fun place(key: String, name: String, address: String): Boolean {
        val line = "$key: $name, $address"
        return line in orders || orders.add(line)
    }
}

/** Keeps the long gift message on the disk, one file per order. Small and fast enough for this lab. */
class DraftStore(context: Context) {
    private val folder = File(context.filesDir, "drafts").apply { mkdirs() }
    fun load(orderKey: String): String = File(folder, orderKey).takeIf { it.exists() }?.readText().orEmpty()
    fun save(orderKey: String, message: String) = File(folder, orderKey).writeText(message)
    fun delete(orderKey: String) { File(folder, orderKey).delete() }
}

class ShopApp : Application() {
    val server = Server()
    val drafts by lazy { DraftStore(this) }
}
