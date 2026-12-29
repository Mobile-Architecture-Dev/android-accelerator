package com.androidaccelerator.p09.ch02.keeper

import android.app.Activity
import android.os.Bundle

/** Our own little ViewModel. */
abstract class Keepable {
    open fun onCleared() {}
}

/** Our own little ViewModelStore. */
class Store {
    private val things = mutableMapOf<String, Keepable>()

    @Suppress("UNCHECKED_CAST")
    fun <T : Keepable> getOrCreate(key: String, create: () -> T): T = things.getOrPut(key, create) as T

    fun clear() {
        val all = things.values.toList()
        things.clear()
        all.forEach { it.onCleared() }
    }
}

/** Our own little ComponentActivity. Below it, there's no AndroidX any more, only the framework. */
@Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
abstract class KeeperActivity : Activity() {
    private var _store: Store? = null

    val store: Store
        get() = _store ?: (lastNonConfigurationInstance as Store? ?: Store()).also { _store = it }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store // 👈 take the inheritance now. After onResume, the framework has thrown it away
    }

    /** Called between onStop and onDestroy, and only if a successor is coming. */
    override fun onRetainNonConfigurationInstance(): Any? = _store

    override fun onDestroy() {
        super.onDestroy()
        if (!isChangingConfigurations) store.clear()
    }
}
