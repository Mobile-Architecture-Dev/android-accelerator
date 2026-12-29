package com.androidaccelerator.p04.ch04

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

/** Stands for the class that ViewBinding generates: it holds the root and all views in it. */
class ProfileBinding private constructor(val root: View, val name: TextView) {
    companion object {
        fun inflate(inflater: LayoutInflater): ProfileBinding {
            val name = TextView(inflater.context)
            return ProfileBinding(FrameLayout(inflater.context).apply { addView(name) }, name)
        }
    }
}

/** ❌ In the back stack, the fragment holds on to a whole tree of dead views. */
class LeakyProfileFragment : Fragment() {
    lateinit var binding: ProfileBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        binding = ProfileBinding.inflate(inflater)
        return binding.root
    }
}

/** ✅ The classic fix. */
class CleanProfileFragment : Fragment() {
    private var _binding: ProfileBinding? = null
    val binding get() = checkNotNull(_binding) { "There's no view right now" }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = ProfileBinding.inflate(inflater)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    fun holdsViews() = _binding != null
}

/** ✅ The same fix, written once: the value goes when the view goes. */
class ViewScoped<T : Any>(private val create: (View) -> T) : ReadOnlyProperty<Fragment, T> {
    private var value: T? = null

    override fun getValue(thisRef: Fragment, property: KProperty<*>): T = value ?: create(thisRef.requireView()).also {
        value = it
        thisRef.viewLifecycleOwner.lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) { value = null }
        })
    }
    fun isEmpty() = value == null
}
