package com.androidaccelerator.p03.ch04.buggy

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.androidaccelerator.p03.ch04.R
import com.androidaccelerator.p03.ch04.databinding.FragmentPromoBannerBinding

/** ❌ The delayed Runnable outlives the view. See chapter 3.4.6. */
class PromoBannerFragment : Fragment(R.layout.fragment_promo_banner) {
    private var _binding: FragmentPromoBannerBinding? = null
    private val binding get() = _binding!!
    private val handler = Handler(Looper.getMainLooper())

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentPromoBannerBinding.bind(view)
        binding.banner.isVisible = true
        handler.postDelayed({
            binding.banner.isVisible = false     // auto-hide after 5 s
        }, 5_000)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
