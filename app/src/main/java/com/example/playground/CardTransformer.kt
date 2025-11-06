package com.example.playground

import android.view.View
import androidx.core.view.ViewCompat
import androidx.viewpager2.widget.ViewPager2
import kotlin.math.abs

class CardStackTransformer(
    private val offscreenPageLimit: Int = 3
) : ViewPager2.PageTransformer {

    companion object {
        private const val DEFAULT_TRANSLATION_FACTOR = 1.1f
        private const val SCALE_FACTOR = 0.10f
        private const val DEFAULT_SCALE = 1f
        private const val ALPHA_FACTOR = 0.25f
        private const val DEFAULT_ALPHA = 1f
        private const val PREVIOUS_VISIBLE_OFFSET = 0.06f // seberapa banyak kartu sebelumnya terlihat
    }

    override fun transformPage(page: View, position: Float) {
        page.apply {
            val scaleFactor = -SCALE_FACTOR * position + DEFAULT_SCALE
            val alphaFactor = -ALPHA_FACTOR * position + DEFAULT_ALPHA

            when {
                position in -1f..0f -> {
                    translationX = width * PREVIOUS_VISIBLE_OFFSET * position
                    scaleX = DEFAULT_SCALE
                    scaleY = DEFAULT_SCALE
                    alpha = 1f
                }

                position in 0f..(offscreenPageLimit - 1).toFloat() -> {
                    scaleX = scaleFactor
                    scaleY = scaleFactor
                    translationX = -(width / DEFAULT_TRANSLATION_FACTOR) * position
                    alpha = alphaFactor

                }

                position < -1 -> {
                    translationX = width * PREVIOUS_VISIBLE_OFFSET * position
                    alpha = 1f
                }
            }

            translationZ = when {
                position < 0f -> 2f + position // kartu yang diswipe tetap sedikit di depan
                position == 0f -> 1f          // kartu aktif tetap paling depan
                else -> -position             // kartu di kanan tetap bertumpuk ke belakang
            }

            ViewCompat.setElevation(this, 10f - abs(position))
        }
    }
}