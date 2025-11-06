package com.example.playground

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.playground.databinding.FragmentNotificationBinding

class NotificationFragment : Fragment() {

    private var _binding: FragmentNotificationBinding? = null
    private val binding get() = _binding!!
    private val adapter = CardAdapter()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotificationBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupCardPager()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupCardPager() {
        binding.viewPagerCards.adapter = adapter
        binding.viewPagerCards.offscreenPageLimit = 3
        binding.viewPagerCards.setPageTransformer(CardStackTransformer(3))
        binding.viewPagerCards.getChildAt(0).setOnTouchListener { v, event ->
            v.parent.requestDisallowInterceptTouchEvent(true)
            false
        }

        val titles = listOf(
            "Credit Info",
            "Internet Quota",
            "Telkomsel Points",
            "Promo Deals",
            "Payment & Finance"
        )

        adapter.submitList(titles)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}