package com.example.dynamicnotchnative

import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val island = findViewById<LinearLayout>(R.id.dynamic_island)

        island.setOnClickListener {
            animateIsland(island)
        }
    }

    private fun animateIsland(view: View) {
        val originalWidth = view.width
        val expandedWidth = (originalWidth * 1.8).toInt()

        val animator = ValueAnimator.ofInt(originalWidth, expandedWidth)
        animator.duration = 300
        animator.interpolator = DecelerateInterpolator()

        animator.addUpdateListener { valueAnimator ->
            val animatedValue = valueAnimator.animatedValue as Int
            val layoutParams = view.layoutParams
            layoutParams.width = animatedValue
            view.layoutParams = layoutParams
        }

        animator.start()
    }
}
