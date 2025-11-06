package com.example.playground

import android.content.res.ColorStateList
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.inputmethod.InputBinding
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.playground.databinding.ActivityMainBinding
import com.example.playground.databinding.ItemTabHeaderBinding
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewpagerAdapter: NotificationPagerAdapter
    private var isManualScroll = false // 👈 FLAG untuk kontrol animasi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupCustomTabViewPager()
    }

    private fun setupCustomTabViewPager() {
        val fragments = listOf(PromoFragment(), NotificationFragment())

        viewpagerAdapter = NotificationPagerAdapter(
            fragments,
            supportFragmentManager,
            lifecycle
        )

        binding.viewPager.adapter = viewpagerAdapter

        val tabTitles = listOf("Promo", "Notification")
        val tabIcons = listOf(
            R.drawable.ic_shopping_cart_24,
            R.drawable.ic_notifications_24
        )

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            val customBinding = ItemTabHeaderBinding.inflate(layoutInflater)
            customBinding.label.text = tabTitles[position]
            customBinding.icon.setImageResource(tabIcons[position])
            if (position == 0) setActiveTabStyle(customBinding)
            else setInactiveTabStyle(customBinding)
            tab.customView = customBinding.root
        }.attach()

        setupTabAndPagerListeners()
    }

    private fun setupTabAndPagerListeners() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                val position = tab.position
                val customView = tab.customView ?: return
                val customBinding = ItemTabHeaderBinding.bind(customView)

                setActiveTabStyle(customBinding)

                // Tandai: sedang animasi manual
                isManualScroll = true
                animateHighlight(position) {
                    // Setelah animasi selesai, reset flag
                    isManualScroll = false
                }

                binding.viewPager.currentItem = position
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
                tab?.customView?.let {
                    val b = ItemTabHeaderBinding.bind(it)
                    setInactiveTabStyle(b)
                }
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {

            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
                // ✅ Jangan update posisi highlight kalau sedang animasi manual
                if (isManualScroll) return

                val tabCount = binding.tabLayout.tabCount
                if (tabCount == 0) return

                val tabWidth = binding.tabContainer.width / tabCount.toFloat()
                val currentX = (position + positionOffset) * tabWidth
                binding.tabHighlight.translationX = currentX
            }

            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                val tabCount = binding.tabLayout.tabCount
                val tabWidth = binding.tabContainer.width / tabCount.toFloat()
                val marginPx = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 8f, resources.displayMetrics
                )

                val lp = binding.tabHighlight.layoutParams
                lp.width = (tabWidth - marginPx).toInt()
                lp.height = binding.tabLayout.height
                binding.tabHighlight.layoutParams = lp
            }
        })
    }

    /**
     * Animasi highlight manual, dengan callback selesai
     */
    private fun animateHighlight(position: Int, onEnd: () -> Unit) {
        val tabCount = binding.tabLayout.tabCount
        if (tabCount == 0) return

        binding.tabContainer.post {
            val tabWidth = binding.tabContainer.width / tabCount.toFloat()
            val targetX = tabWidth * position

            val marginPx = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 8f, resources.displayMetrics
            )

            val lp = binding.tabHighlight.layoutParams
            lp.width = (tabWidth - marginPx).toInt()
            lp.height = binding.tabLayout.height
            binding.tabHighlight.layoutParams = lp

            binding.tabHighlight.animate()
                .translationX(targetX)
                .setDuration(250)
                .setInterpolator(DecelerateInterpolator())
                .withEndAction { onEnd() } // 👈 reset flag setelah animasi selesai
                .start()
        }
    }

    private fun setActiveTabStyle(binding: ItemTabHeaderBinding) {
        binding.label.setTextColor(ContextCompat.getColor(this, android.R.color.black))
        binding.icon.imageTintList =
            ColorStateList.valueOf(ContextCompat.getColor(this, R.color.red))
    }

    private fun setInactiveTabStyle(binding: ItemTabHeaderBinding) {
        binding.label.setTextColor(ContextCompat.getColor(this, R.color.grey))
        binding.icon.imageTintList =
            ColorStateList.valueOf(ContextCompat.getColor(this, R.color.grey))
    }
}

