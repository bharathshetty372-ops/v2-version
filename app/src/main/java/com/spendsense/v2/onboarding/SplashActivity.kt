package com.spendsense.v2.onboarding

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.spendsense.v2.dashboard.DashboardActivity
import com.spendsense.v2.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Handler(Looper.getMainLooper()).postDelayed({

            val user = FirebaseAuth.getInstance().currentUser

            if (user != null) {
                // Already logged in
                startActivity(Intent(this, DashboardActivity::class.java))
            } else {
                // Not logged in → go to GetStarted
                startActivity(Intent(this, GetStartedActivity::class.java))
            }

            finish()

        }, 2000)
    }
}
