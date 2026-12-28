package com.androidaccelerator.p03.ch04.fixed

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.androidaccelerator.p03.ch04.R
import com.androidaccelerator.p03.ch04.databinding.FragmentPromoBannerBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** ✅ The delay is tied to the view's lifecycle. */
class PromoBannerFragment : Fragment(R.layout.fragment_promo_banner) {
    private var _binding: FragmentPromoBannerBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentPromoBannerBinding.bind(view)
        binding.banner.isVisible = true
        viewLifecycleOwner.lifecycleScope.launch {       // 👈 cancelled in onDestroyView
            delay(5_000)
            binding.banner.isVisible = false
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
