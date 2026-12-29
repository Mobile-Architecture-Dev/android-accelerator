package com.androidaccelerator.p04.ch04.notes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels

class NotesFragment : Fragment() {
    private val model: NotesViewModel by viewModels()
    // TODO Part B: in the back stack, this still holds the old views.
    private lateinit var binding: NotesBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        binding = NotesBinding(inflater.context)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // TODO Part A: after three visits, each change draws the list three times.
        model.notes.observe(this) { notes -> Paint.strokes++; binding.list.text = notes.joinToString() }
    }

    fun askToDelete(note: String) {
        // TODO Part C: after a rotation, nobody listens any more.
        DeleteDialog.create(note).also { it.onConfirm = { model.remove(note) } }.show(childFragmentManager, "delete")
    }

    fun shownText(): String = binding.list.text.toString()
    fun holdsViews(): Boolean = ::binding.isInitialized
}
