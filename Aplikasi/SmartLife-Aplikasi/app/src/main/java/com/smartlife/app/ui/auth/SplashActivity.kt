package com.smartlife.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.smartlife.app.MainActivity
import com.smartlife.app.data.firebase.FirebaseManager
import com.smartlife.app.databinding.ActivitySplashBinding
import com.smartlife.app.service.NotificationHelper

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Create notification channel on first launch
        NotificationHelper.createNotificationChannel(this)

        // Animate logo
        binding.ivLogo.alpha = 0f
        binding.tvAppName.alpha = 0f
        binding.tvTagline.alpha = 0f

        binding.ivLogo.animate().alpha(1f).setDuration(600).start()
        binding.tvAppName.animate().alpha(1f).setStartDelay(300).setDuration(600).start()
        binding.tvTagline.animate().alpha(1f).setStartDelay(500).setDuration(600).start()

        // Route after 2 seconds
        Handler(Looper.getMainLooper()).postDelayed({
            if (FirebaseManager.isLoggedIn()) {
                startActivity(Intent(this, MainActivity::class.java))
            } else {
                startActivity(Intent(this, LoginActivity::class.java))
            }
            finish()
        }, 2000)
    }
}
