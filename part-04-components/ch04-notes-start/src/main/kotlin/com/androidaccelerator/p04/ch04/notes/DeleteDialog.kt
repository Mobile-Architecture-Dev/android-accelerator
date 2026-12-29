package com.androidaccelerator.p04.ch04.notes

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment

class DeleteDialog : DialogFragment() {
    var onConfirm: (() -> Unit)? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog =
        AlertDialog.Builder(requireContext()).setMessage("Delete ${requireArguments().getString(NOTE)}?")
            .setPositiveButton("Delete") { _, _ -> confirm() }.create()

    fun confirm() { onConfirm?.invoke() }

    companion object {
        const val NOTE = "note"
        fun create(note: String) = DeleteDialog().apply { arguments = bundleOf(NOTE to note) }
    }
}
