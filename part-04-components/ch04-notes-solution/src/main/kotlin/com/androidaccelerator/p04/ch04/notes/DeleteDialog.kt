package com.androidaccelerator.p04.ch04.notes

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult

class DeleteDialog : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog =
        AlertDialog.Builder(requireContext()).setMessage("Delete ${requireArguments().getString(NOTE)}?")
            .setPositiveButton("Delete") { _, _ -> confirm() }.create()

    fun confirm() = setFragmentResult(CONFIRMED, bundleOf(NOTE to requireArguments().getString(NOTE)))

    companion object {
        const val NOTE = "note"
        const val CONFIRMED = "delete confirmed"
        fun create(note: String) = DeleteDialog().apply { arguments = bundleOf(NOTE to note) }
    }
}
