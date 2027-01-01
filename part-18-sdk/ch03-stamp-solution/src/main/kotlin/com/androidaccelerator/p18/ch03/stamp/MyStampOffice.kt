package com.androidaccelerator.p18.ch03.stamp

class MyStampOffice : StampOffice {
    override fun stamp(last: Version, old: Edition, new: Edition): Stamped {
        val before = old.api.associate { it.signature to it.deprecation }
        val after = new.api.associate { it.signature to it.deprecation }
        val removed = (before.keys - after.keys).sorted()
        val added = (after.keys - before.keys).sorted()
        val stricter = after.filter { (signature, level) -> level > (before[signature] ?: Deprecation.NONE) }.toSortedMap()
        val minSdkUp = new.minSdk > old.minSdk

        val version = when {
            removed.isNotEmpty() && last.major > 0 -> Version(last.major + 1, 0, 0)
            removed.isNotEmpty() || added.isNotEmpty() || stricter.isNotEmpty() || minSdkUp -> Version(last.major, last.minor + 1, 0)
            else -> last.copy(patch = last.patch + 1)
        }
        return Stamped(
            version,
            changelog = removed.map { "removed: $it" } +
                listOfNotNull("needs API ${new.minSdk} now, was ${old.minSdk}".takeIf { minSdkUp }) +
                stricter.map { (signature, level) -> "deprecated ($level): $signature" } +
                added.map { "added: $it" },
            objections = removed.filter { before.getValue(it) < Deprecation.ERROR }.map { "$it was never announced" } +
                stricter.filter { (signature, level) -> level.ordinal - (before[signature] ?: Deprecation.NONE).ordinal > 1 }
                    .map { (signature, level) -> "$signature goes to $level in one step" },
        )
    }
}
