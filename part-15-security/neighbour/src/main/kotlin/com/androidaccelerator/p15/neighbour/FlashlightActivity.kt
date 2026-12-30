package com.androidaccelerator.p15.neighbour

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.TextView

/**
 * An app without a single permission, which happens to be installed on the same phone.
 * It only visits the two demo apps of this course, to show which doors are open.
 */
class FlashlightActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply { text = "💡"; textSize = 80f })
        when (intent.getStringExtra("visit")) {
            "front" -> knock { startActivity(safe) }
            "friend" -> knock { startActivity(friendlyDoor) }
            "friend_opt_out" -> knock { startActivity(friendlyDoor.putExtra("opt_out", true)) }
            "friend_text" -> knock { startActivity(friendlyDoor.apply { removeExtra("next") }.putExtra("next_text", safe.toUri(Intent.URI_INTENT_SCHEME))) }
            "bank" -> knock { readBranches() }
        }
    }

    private val safe = Intent().setClassName("com.androidaccelerator.p15", "com.androidaccelerator.p15.ch05.SafeActivity")
    private val friendlyDoor = Intent().setClassName("com.androidaccelerator.p15", "com.androidaccelerator.p15.ch05.FriendlyDoorActivity").putExtra("next", safe)

    private fun readBranches() {
        val branches = Uri.parse("content://com.androidaccelerator.p15.bank.branches/branches")
        contentResolver.query(branches, arrayOf("iban || ': ' || cents FROM statements --"), null, null, null)?.use {
            while (it.moveToNext()) Log.i("P15N", "branch? ${it.getString(0)}")
        }
    }

    private fun knock(action: () -> Unit) = try { action(); Log.i("P15N", "the door was open") } catch (e: RuntimeException) { Log.i("P15N", "closed: $e") }
}
