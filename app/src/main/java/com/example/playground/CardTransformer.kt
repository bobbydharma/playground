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
        private const val PREVIOUS_VISIBLE_OFFSET = 0.12f // seberapa banyak kartu sebelumnya terlihat
    }

    override fun transformPage(page: View, position: Float) {
        page.apply {
            val scaleFactor = -SCALE_FACTOR * position + DEFAULT_SCALE
            val alphaFactor = -ALPHA_FACTOR * position + DEFAULT_ALPHA

            when {
                // ✅ Kartu aktif (0) dan kartu sebelumnya (-1) — sejajar tanpa overlap
                position in -1f..0f -> {
                    // Posisikan agar keduanya sejajar di layer depan
                    translationZ = 1f

                    // Geser sedikit jika kartu sebelumnya (-1)
                    translationX = width * PREVIOUS_VISIBLE_OFFSET * position

                    // Jangan ubah skala agar tetap sejajar dan tidak intersect
                    scaleX = DEFAULT_SCALE
                    scaleY = DEFAULT_SCALE

                    // Sedikit transparan untuk efek transisi halus
                    alpha = 1f + (position * 0.2f)
                }

                // ✅ Kartu di kanan (stack belakang)
                position in 0f..(offscreenPageLimit - 1).toFloat() -> {
                    translationZ = -abs(position) // biar bertumpuk di belakang
                    scaleX = scaleFactor
                    scaleY = scaleFactor
                    translationX = -(width / DEFAULT_TRANSLATION_FACTOR) * position
                    alpha = alphaFactor
                }

                // ✅ Kartu jauh di kiri (hilang tapi masih sejajar di belakang layar)
                position <= -1f -> {
                    translationX = -width * PREVIOUS_VISIBLE_OFFSET
                    scaleX = DEFAULT_SCALE
                    scaleY = DEFAULT_SCALE
                    translationZ = 0f
                    alpha = 1f
                }

                // Default (tidak terlihat)
                else -> {
                    translationX = 0f
                    scaleX = DEFAULT_SCALE
                    scaleY = DEFAULT_SCALE
                    alpha = DEFAULT_ALPHA
                }
            }

            // Tambahan: biar tidak ada flicker saat cepat diswipe
            ViewCompat.setElevation(this, 10f - abs(position))
        }
    }
}