package com.androidaccelerator.p03.ch04

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {
    private lateinit var avatarView: ImageView
    private lateinit var statusText: TextView
    private val mainHandler = Handler(Looper.getMainLooper()) // 👈 explicit Looper

    // Called by an image library on a background thread.
    fun onAvatarDecoded(bitmap: Bitmap) {
        runOnUiThread { avatarView.setImageBitmap(bitmap) }
        avatarView.post { avatarView.contentDescription = "Profile photo" }
        mainHandler.post { statusText.text = "Photo updated" }
    }
}
