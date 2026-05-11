package com.collection_app.ui.splash

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.animation.LinearInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.collection_app.databinding.ActivitySplashBinding
import com.collection_app.ui.login.LoginActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        animateProgress()
    }

    private fun animateProgress() {
        val animator = ValueAnimator.ofInt(0, 100)
        animator.duration = 2400
        animator.interpolator = LinearInterpolator()

        animator.addUpdateListener { va ->
            val progress = va.animatedValue as Int
            binding.progressBar.progress = progress
            binding.tvPercent.text = "$progress%"
        }

        animator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                lifecycleScope.launch {
                    delay(200)
                    startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    finish()
                }
            }
        })

        animator.start()
    }
}
