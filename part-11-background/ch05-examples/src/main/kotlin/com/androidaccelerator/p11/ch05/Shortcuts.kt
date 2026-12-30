package com.androidaccelerator.p11.ch05

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.core.content.IntentCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat

/** The user opened this plant. Push it to the front of the shortcuts. */
fun rememberPlant(context: Context, plant: Plant) {
    val shortcut = ShortcutInfoCompat.Builder(context, "plant-${plant.id}")
        .setShortLabel(plant.name)
        .setIcon(IconCompat.createWithResource(context, R.drawable.ic_drop))
        .setIntent(Intent(Intent.ACTION_VIEW, Uri.parse("plants://plant/${plant.id}")))
        .setCategories(setOf("com.androidaccelerator.category.PLANT")) // may show in the share sheet
        .setLongLived(true)
        .build()
    // Removes the least important one when the list is full. No crash, no counting.
    ShortcutManagerCompat.pushDynamicShortcut(context, shortcut)
}

/** Receives a shared picture. Never trust what comes in: every part of it can be missing. */
class ShareActivity : Activity() {
    var picture: Uri? = null
        private set
    var plantId: String? = null
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        picture = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
            ?.takeIf { it.scheme == "content" }
        // Set when the user tapped a plant in the share sheet, and not only our app icon.
        plantId = intent.getStringExtra(ShortcutManagerCompat.EXTRA_SHORTCUT_ID)?.removePrefix("plant-")
        if (picture == null) finish()
    }
}
