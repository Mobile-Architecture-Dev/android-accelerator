package com.androidaccelerator.p09.ch02

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NotesRepository { suspend fun load(): List<String> = listOf("Buy milk") }

class NotesViewModel(private val repository: NotesRepository, private val saved: SavedStateHandle) : ViewModel() {
    private val _notes = MutableStateFlow<List<String>>(emptyList())
    val notes: StateFlow<List<String>> = _notes

    /** Small, and typed by the user: it has to survive the death of the process. */
    val draft: StateFlow<String> = saved.getStateFlow("draft", "")
    var cleared = false
        private set

    init { viewModelScope.launch { _notes.value = repository.load() } }

    fun onDraftChange(text: String) { saved["draft"] = text }

    override fun onCleared() { cleared = true }

    companion object {
        /** Everything that isn't in the constructor's hands comes from the [CreationExtras][androidx.lifecycle.viewmodel.CreationExtras]. */
        val Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) // 👈 a map from keys to things the owner knows
                NotesViewModel(app.notesRepository(), createSavedStateHandle())
            }
        }
    }
}

private val repository = NotesRepository()
private fun android.app.Application.notesRepository() = repository
