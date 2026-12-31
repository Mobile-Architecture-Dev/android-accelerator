package com.androidaccelerator.p17.ch02.gate

class MyGate : Gate {
    override fun decide(now: Situation): Decision {
        val policy = now.policy ?: return Decision.Open // No news isn't bad news.
        val offer = now.storeOffers ?: 0
        return when {
            now.busy -> Decision.Open // Ask again on the next screen.
            now.installed < policy.minVersion -> if (offer >= policy.minVersion) Decision.Block else Decision.Limited
            now.installed >= policy.recommendedVersion || offer <= now.installed -> Decision.Open
            (now.daysSinceLastAsked ?: ASK_AGAIN_AFTER_DAYS) < ASK_AGAIN_AFTER_DAYS -> Decision.Open
            else -> Decision.Suggest
        }
    }
}
