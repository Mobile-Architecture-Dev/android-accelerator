package com.androidaccelerator.p02.ch07.s2_dispatchers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidaccelerator.p02.ch07.s2_dispatchers.fixed.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: ProfileRepository) : ViewModel() {
    private val _title = MutableStateFlow("Loading")
    val title: StateFlow<String> = _title.asStateFlow()

    fun load() {
        viewModelScope.launch { _title.value = "Hello, ${repository.name()}" }
    }
}
