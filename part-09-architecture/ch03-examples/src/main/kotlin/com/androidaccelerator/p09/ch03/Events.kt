package com.androidaccelerator.p09.ch03

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Event as a message: whoever takes it out has it. If they then disappear, so does the event. */
class PayWithChannel(private val pay: suspend () -> String) : ViewModel() {
    private val _paid = Channel<String>(Channel.BUFFERED)
    val paid = _paid.receiveAsFlow()
    fun onPay() { viewModelScope.launch { _paid.send(pay()) } }
}

/** Event as state: "there's a receipt that nobody has seen yet". It stays until the UI says: seen. */
data class PayState(val paying: Boolean = false, val unseenReceipt: String? = null)

class PayWithState(private val pay: suspend () -> String) : ViewModel() {
    private val _state = MutableStateFlow(PayState())
    val state: StateFlow<PayState> = _state

    fun onPay() {
        if (_state.value.paying) return
        _state.update { it.copy(paying = true) }
        viewModelScope.launch { val receipt = pay(); _state.update { PayState(unseenReceipt = receipt) } }
    }

    fun onReceiptSeen() = _state.update { it.copy(unseenReceipt = null) }
}
