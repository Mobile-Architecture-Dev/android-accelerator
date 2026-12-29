package com.androidaccelerator.p04.ch04.notes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels

class NotesFragment : Fragment() {
    private val model: NotesViewModel by viewModels()
    private var _binding: NotesBinding? = null
    private val binding get() = checkNotNull(_binding) { "There's no view right now" }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The dialog is our child, so we listen at the child manager. Here "this" is right: it isn't about a view.
        childFragmentManager.setFragmentResultListener(DeleteDialog.CONFIRMED, this) { _, result ->
            result.getString(DeleteDialog.NOTE)?.let(model::remove)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = NotesBinding(inflater.context)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        model.notes.observe(viewLifecycleOwner) { notes -> Paint.strokes++; binding.list.text = notes.joinToString() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    fun askToDelete(note: String) = DeleteDialog.create(note).show(childFragmentManager, "delete")

    fun shownText(): String = binding.list.text.toString()
    fun holdsViews(): Boolean = _binding != null
}
