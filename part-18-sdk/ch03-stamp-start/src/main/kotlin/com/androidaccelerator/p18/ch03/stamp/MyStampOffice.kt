package com.androidaccelerator.p18.ch03.stamp

class MyStampOffice : StampOffice {
    override fun stamp(last: Version, old: Edition, new: Edition): Stamped {
        val added = new.api - old.api
        val version = if (added.isEmpty()) last.copy(patch = last.patch + 1) else last.copy(minor = last.minor + 1)
        return Stamped(version, added.map { "added: ${it.signature}" })
    }
}
