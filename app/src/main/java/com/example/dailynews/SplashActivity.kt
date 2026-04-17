package com.example.dailynews

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AlphaAnimation
import android.view.animation.AnimationSet
import android.view.animation.ScaleAnimation
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.dailynews.databinding.ActivitySplashBinding
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private var auth: FirebaseAuth? = null
    private val splashDuration: Long = 2000
    
    companion object {
        private const val PREF_NAME = "DailyNewsPrefs"
        private const val KEY_IS_LOGGED_IN = "isLoggedIn"
        private const val KEY_DARK_MODE = "darkMode"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            applyDarkModePreference()
            
            auth = FirebaseAuth.getInstance()
            
            binding = ActivitySplashBinding.inflate(layoutInflater)
            setContentView(binding.root)

            startAnimations()

            Handler(Looper.getMainLooper()).postDelayed({
                navigateToNextScreen()
            }, splashDuration)
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(Intent(this, SignInActivity::class.java))
                finish()
            }, 1000)
        }
    }
    
    private fun applyDarkModePreference() {
        try {
            val sharedPreferences = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val isDarkMode = sharedPreferences.getBoolean(KEY_DARK_MODE, false)
            
            if (isDarkMode) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun navigateToNextScreen() {
        try {
            val user = auth?.currentUser
            
            val intent = if (user != null) {
                Intent(this, MainActivity::class.java)
            } else {
                Intent(this, SignInActivity::class.java)
            }
            
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
        }
    }

    private fun startAnimations() {
        try {
            val fadeIn = AlphaAnimation(0.0f, 1.0f).apply {
                duration = 1000
                fillAfter = true
            }

            val scaleAnimation = ScaleAnimation(
                0.5f, 1.0f,
                0.5f, 1.0f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f
            ).apply {
                duration = 1000
                fillAfter = true
            }

            val animationSet = AnimationSet(true).apply {
                addAnimation(fadeIn)
                addAnimation(scaleAnimation)
            }

            binding.ivSplashLogo.startAnimation(animationSet)

            binding.tvAppName.alpha = 0f
            binding.tvTagline.alpha = 0f

            binding.tvAppName.animate()
                .alpha(1f)
                .setDuration(1000)
                .setStartDelay(300)
                .start()

            binding.tvTagline.animate()
                .alpha(1f)
                .setDuration(1000)
                .setStartDelay(500)
                .start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
