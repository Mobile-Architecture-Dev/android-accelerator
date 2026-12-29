package com.androidaccelerator.p04.ch02.steps

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

enum class Step { NAME, ADDRESS, GIFT, DONE }

class OrderViewModel(app: Application, private val handle: SavedStateHandle) : AndroidViewModel(app) {
    private val shop = app as ShopApp

    // Small, and typed by the user: into the saved state.
    val step: StateFlow<Step> = handle.getStateFlow("step", Step.NAME)
    val name: StateFlow<String> = handle.getStateFlow("name", "")
    val address: StateFlow<String> = handle.getStateFlow("address", "")

    // The identity of this order. Created once, and then never again.
    val orderKey: String = handle["orderKey"] ?: UUID.randomUUID().toString().also { handle["orderKey"] = it }

    // Can be long: onto the disk. The saved state only knows the key.
    private val _message = MutableStateFlow(shop.drafts.load(orderKey))
    val message: StateFlow<String> = _message

    fun setName(value: String) { handle["name"] = value }
    fun setAddress(value: String) { handle["address"] = value }
    fun setMessage(value: String) { _message.value = value; shop.drafts.save(orderKey, value) }

    fun next() {
        if (step.value == Step.GIFT) {
            shop.server.place(orderKey, name.value, address.value)
            shop.drafts.delete(orderKey)
        }
        handle["step"] = Step.entries[(step.value.ordinal + 1).coerceAtMost(Step.DONE.ordinal)]
    }

    fun back() { handle["step"] = Step.entries[(step.value.ordinal - 1).coerceAtLeast(0)] }
}
