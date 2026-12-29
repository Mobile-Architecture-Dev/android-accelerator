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

    /** The other app gets this one file, and only until it's done with it. */
    fun share(context: Context, file: File): Intent {
        val uri = uri(context, file)
        return Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .apply { clipData = ClipData.newRawUri(null, uri) }
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
}
