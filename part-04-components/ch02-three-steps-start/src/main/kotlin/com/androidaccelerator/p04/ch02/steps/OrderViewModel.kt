package com.androidaccelerator.p04.ch02.steps

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

enum class Step { NAME, ADDRESS, GIFT, DONE }

/** Survives a rotation. And that's all. */
class OrderViewModel(app: Application, private val handle: SavedStateHandle) : AndroidViewModel(app) {
    private val shop = app as ShopApp

    // TODO Part A: these three have to survive process death.
    private val _step = MutableStateFlow(Step.NAME)
    private val _name = MutableStateFlow("")
    private val _address = MutableStateFlow("")
    val step: StateFlow<Step> = _step
    val name: StateFlow<String> = _name
    val address: StateFlow<String> = _address

    // TODO Part B: a gift message can be very long. It doesn't belong into the saved state.
    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message

    // TODO Part C: after process death, the same order must have the same key.
    val orderKey: String = UUID.randomUUID().toString()

    fun setName(value: String) { _name.value = value }
    fun setAddress(value: String) { _address.value = value }
    fun setMessage(value: String) { _message.value = value }

    fun next() {
        if (_step.value == Step.GIFT) shop.server.place(orderKey, _name.value, _address.value)
        _step.value = Step.entries[(_step.value.ordinal + 1).coerceAtMost(Step.DONE.ordinal)]
    }

    fun back() { _step.value = Step.entries[(_step.value.ordinal - 1).coerceAtLeast(0)] }
}
