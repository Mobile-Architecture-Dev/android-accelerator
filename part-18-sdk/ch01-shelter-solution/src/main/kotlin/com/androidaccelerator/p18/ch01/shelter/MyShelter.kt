package com.androidaccelerator.p18.ch01.shelter

class MyShelter : Shelter {
    override fun visit(candidate: Candidate, house: House): Verdict {
        val quiet = candidate.lastRelease < house.today.minusMonths(18)
        val no = buildList {
            candidate.licenses.toSortedMap().filterValues { it !in house.goodLicenses }.forEach { (who, license) -> add("license of $who: $license") }
            if (candidate.minSdk > house.minSdk) add("needs API ${candidate.minSdk}, we support ${house.minSdk}")
            if (quiet && candidate.openSecurityHoles > 0) add("security holes, and nobody is at home")
        }
        if (no.isNotEmpty()) return Verdict.No(no)
        val conditions = buildList {
            if (candidate.openSecurityHoles > 0) add("wait for the security fix")
            if (quiet) add("quiet since ${candidate.lastRelease}: could we maintain it ourselves?")
            if (candidate.maintainers < 2) add("one maintainer: hide it behind an interface of ours")
            if (candidate.addedKilobytes > house.kilobytes) add("costs ${candidate.addedKilobytes} KB: who pays from their budget?")
            candidate.permissions.sorted().forEach { add("brings the permission $it: remove it, or explain it") }
            if (candidate.startsItself) add("starts itself: switch that off")
        }
        return if (conditions.isEmpty()) Verdict.Welcome else Verdict.OnlyIf(conditions)
    }
}
