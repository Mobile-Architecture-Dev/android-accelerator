package com.androidaccelerator.p22.ch06.gauntlet.pr07

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * PR 7: "The feedback form survives rotation now. QA has confirmed it."
 */
class FeedbackViewModel(private val saved: SavedStateHandle) : ViewModel() {
    private val _text = MutableStateFlow("")
    val text: StateFlow<String> = _text

    fun onText(new: String) { _text.value = new }
}
