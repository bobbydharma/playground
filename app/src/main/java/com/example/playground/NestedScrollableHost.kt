package com.example.playground

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.FrameLayout
import androidx.viewpager2.widget.ViewPager2
import kotlin.math.abs

class NestedScrollableHost @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private var initialX = 0f
    private var initialY = 0f
    private val touchSlop = 8 * resources.displayMetrics.density

    private fun findViewPager2(): ViewPager2? {
        var parent = parent
        while (parent != null && parent !is ViewPager2) {
            parent = parent.parent
        }
        return parent as? ViewPager2
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        handleInterceptTouchEvent(ev)
        return super.onInterceptTouchEvent(ev)
    }

    private fun handleInterceptTouchEvent(e: MotionEvent) {
        val parentViewPager = findViewPager2()
        if (parentViewPager == null) return

        when (e.action) {
            MotionEvent.ACTION_DOWN -> {
                initialX = e.x
                initialY = e.y
                parentViewPager.requestDisallowInterceptTouchEvent(true)
            }

            MotionEvent.ACTION_MOVE -> {
                val dx = abs(e.x - initialX)
                val dy = abs(e.y - initialY)
                val isHorizontalSwipe = dx > dy && dx > touchSlop
                parentViewPager.requestDisallowInterceptTouchEvent(isHorizontalSwipe)
            }
        }
    }
}
