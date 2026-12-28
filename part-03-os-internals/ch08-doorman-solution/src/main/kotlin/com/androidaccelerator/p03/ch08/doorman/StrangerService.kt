package com.androidaccelerator.p03.ch08.doorman

import android.app.Service
import android.content.Intent

/** Runs in an isolated process, and asks for something that isn't meant for it. */
class StrangerService : Service() {
    override fun onBind(intent: Intent) = object : IStranger.Stub() {
        override fun askForPoints(card: ILoyaltyCard) =
            try { "The stranger got in: ${card.points()} points" } catch (e: SecurityException) { "The stranger stays outside: ${e.message}" }
    }
}
