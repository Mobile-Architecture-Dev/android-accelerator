package com.androidaccelerator.p17.ch02.gate

class MyGate : Gate {
    override fun decide(now: Situation): Decision {
        val policy = now.policy!!
        return when {
            now.installed < policy.minVersion -> Decision.Block
            now.installed < policy.recommendedVersion -> Decision.Suggest
            else -> Decision.Open
        }
    }
}
