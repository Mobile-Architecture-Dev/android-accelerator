package com.androidaccelerator.p22.ch04.drills.converter

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Drill 4, 60 minutes. A list of currencies. Whoever types into one, changes all the others.
 * - New rates every second, but only while the screen is visible.
 * - New rates never change what the user is typing.
 * - Tapping another currency puts it at the top, with the amount that it's just showing.
 * - Without a network, the last rates stay, with a note.
 * - After 40 minutes: "Rotate the phone." Currency and amount are still there.
 */
class ConverterViewModel(private val api: RatesApi, private val saved: SavedStateHandle) : ViewModel() {
    val state: StateFlow<ConverterState> = MutableStateFlow(ConverterState())

    fun onAmount(text: String) { /* TODO */ }
    fun onSelect(code: String) { /* TODO */ }
}
