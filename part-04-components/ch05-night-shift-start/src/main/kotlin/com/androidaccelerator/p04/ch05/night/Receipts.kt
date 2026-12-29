package com.androidaccelerator.p04.ch05.night

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

object Receipts {
    fun file(context: Context, id: String): File =
        File(context.filesDir, "receipts/$id.txt").apply { parentFile!!.mkdirs(); writeText("Receipt $id") }

    fun uri(context: Context, file: File): Uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)

    // TODO Part B: a path means nothing to another app. It can't open our folder.
    fun share(context: Context, file: File): Intent =
        Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_STREAM, Uri.fromFile(file))
}
