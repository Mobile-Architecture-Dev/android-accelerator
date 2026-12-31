package com.androidaccelerator.p17.ch02

import android.app.Activity
import com.google.android.play.core.ktx.launchReview
import com.google.android.play.core.ktx.requestReview
import com.google.android.play.core.review.ReviewException
import com.google.android.play.core.review.ReviewManager

data class Happiness(val ordersDelivered: Int, val daysSinceCrash: Int?, val daysSinceAsked: Int?)

/** We choose the moment. Whether a card appears is decided by Play, and it doesn't tell us. */
fun goodMoment(now: Happiness): Boolean =
    now.ordersDelivered >= 3 && (now.daysSinceCrash ?: 99) > 14 && (now.daysSinceAsked ?: 999) > 90

class Reviews(private val manager: ReviewManager) {
    /** Always ends the same way: the app goes on. There's no "has rated" and no "how many stars". */
    suspend fun ask(activity: Activity) {
        try {
            manager.launchReview(activity, manager.requestReview())
        } catch (e: ReviewException) {
            // No Play Store on this phone, for example. Nobody has to know.
        }
    }
}
