package com.androidaccelerator.p22.ch06.gauntlet.pr06

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch

/**
 * PR 6: "After paying, we go to the thank-you screen. As an event, because it should only happen once."
 */
class CheckoutViewModel(private val pay: suspend () -> Unit) : ViewModel() {
    private val _paid = MutableSharedFlow<Unit>()
    val paid: Flow<Unit> = _paid

    fun onPay() {
        viewModelScope.launch { pay(); _paid.emit(Unit) }
    }
}
