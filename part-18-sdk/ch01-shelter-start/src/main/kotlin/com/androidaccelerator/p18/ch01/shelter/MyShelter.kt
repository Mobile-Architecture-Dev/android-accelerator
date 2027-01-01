package com.androidaccelerator.p18.ch01.shelter

class MyShelter : Shelter {
    override fun visit(candidate: Candidate, house: House): Verdict = when {
        candidate.licenses[candidate.name] !in house.goodLicenses -> Verdict.No(listOf("license"))
        candidate.lastRelease < house.today.minusYears(1) -> Verdict.No(listOf("dead"))
        else -> Verdict.Welcome
    }
}
