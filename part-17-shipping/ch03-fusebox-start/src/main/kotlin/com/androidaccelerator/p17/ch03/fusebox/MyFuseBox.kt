package com.androidaccelerator.p17.ch03.fusebox

class MyFuseBox(private val disk: Disk) : FuseBox {
    override fun startSession() {}

    override fun startSucceeded() {}

    override fun onFetched(values: Map<String, String>) { disk.values += values }

    override fun get(flag: Flag): Boolean = disk.values[flag.key]?.toBoolean() ?: flag.default
}
