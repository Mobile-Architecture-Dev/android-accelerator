package com.androidaccelerator.p04.ch04.notes

import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class NotesViewModel : ViewModel() {
    private val _notes = MutableLiveData(listOf("Buy milk"))
    val notes: LiveData<List<String>> = _notes
    fun add(note: String) { _notes.value = _notes.value.orEmpty() + note }
    fun remove(note: String) { _notes.value = _notes.value.orEmpty() - note }
}

/** Stands for the class that ViewBinding would generate. */
class NotesBinding(context: Context) {
    val list = TextView(context)
    val root: View = LinearLayout(context).apply { addView(list) }
}

/** Counts how often the list is drawn. The tests look at it. */
object Paint { var strokes = 0 }
