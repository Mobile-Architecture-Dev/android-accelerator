package com.androidaccelerator.p04.ch04

import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentFactory
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.setFragmentResultListener

/** Asks for a size, and gets it, even if both were rebuilt in the meantime. */
class ProductFragment : Fragment() {
    var size: String? = null; private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setFragmentResultListener("size") { _, result -> size = result.getString("picked") }
    }
}

class SizePickerFragment : Fragment() {
    fun pick(size: String) = setFragmentResult("size", bundleOf("picked" to size))
}

class PriceFormatter(val symbol: String)

/** Needs something in its constructor. So Android can't rebuild it without help. */
class PriceFragment(val formatter: PriceFormatter) : Fragment()

class ShopFragmentFactory(private val formatter: PriceFormatter) : FragmentFactory() {
    override fun instantiate(classLoader: ClassLoader, className: String): Fragment = when (className) {
        PriceFragment::class.java.name -> PriceFragment(formatter)
        else -> super.instantiate(classLoader, className)
    }
}
