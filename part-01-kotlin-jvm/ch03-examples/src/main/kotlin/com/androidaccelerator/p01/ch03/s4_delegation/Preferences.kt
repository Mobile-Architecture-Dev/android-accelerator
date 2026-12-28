package com.androidaccelerator.p01.ch03.s4_delegation

import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

interface KeyValueStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
}

class StringPreference(
    private val store: KeyValueStore,
    private val default: String,
) : ReadWriteProperty<Any?, String> {
    override fun getValue(thisRef: Any?, property: KProperty<*>): String =
        store.getString(property.name) ?: default           // 👈 the property's name is the key

    override fun setValue(thisRef: Any?, property: KProperty<*>, value: String) =
        store.putString(property.name, value)
}

class AppSettings(store: KeyValueStore) {
    var theme by StringPreference(store, default = "system")
    var language by StringPreference(store, default = "en")
}
