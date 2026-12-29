package com.androidaccelerator.p04.ch04

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData

/** Writes down both lives: the one of the fragment, and the one of its view. */
class TwoLivesFragment : Fragment() {
    private fun note(line: String) { diary += line }
    private fun watch(name: String, owner: LifecycleOwner) =
        owner.lifecycle.addObserver(LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_CREATE || event == Lifecycle.Event.ON_DESTROY) note("$name $event")
        })

    override fun onAttach(context: Context) { super.onAttach(context); note("onAttach") }
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); note("onCreate"); watch("fragment", this) }
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View { note("onCreateView"); return TextView(context) }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) { note("onViewCreated"); watch("view", viewLifecycleOwner) }
    override fun onDestroyView() { super.onDestroyView(); note("onDestroyView") }
    override fun onDestroy() { super.onDestroy(); note("onDestroy") }
    override fun onDetach() { super.onDetach(); note("onDetach") }

    companion object { val diary = mutableListOf<String>() }
}

/** The shared part of the two versions of the cart. */
abstract class CartFragment(private val count: LiveData<Int>) : Fragment() {
    var updates = 0; private set
    abstract fun owner(): LifecycleOwner

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View = TextView(context)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        count.observe(owner()) { items -> updates++; (view as TextView).text = "$items items" }
    }
}

/** ❌ The fragment lives on in the back stack, and so does the observer of the old view. */
class BuggyCartFragment(count: LiveData<Int>) : CartFragment(count) { override fun owner(): LifecycleOwner = this }

/** ✅ The observer ends together with the view. */
class FixedCartFragment(count: LiveData<Int>) : CartFragment(count) { override fun owner(): LifecycleOwner = viewLifecycleOwner }
