package com.example.dailynews

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.dailynews.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    
    companion object {
        private const val PREF_NAME = "DailyNewsPrefs"
        private const val KEY_DARK_MODE = "darkMode"
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            applyDarkModePreference()
            
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)

            setupBottomNavigation()
            
            if (savedInstanceState == null) {
                binding.bottomNavigationView.selectedItemId = R.id.nav_home
                loadFragment(HomeFragment())
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    override fun onResume() {
        super.onResume()
    }
    
    private fun applyDarkModePreference() {

    }

    private fun setupBottomNavigation() {
        try {
            binding.bottomNavigationView.setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_home -> {
                        loadFragment(HomeFragment())
                        true
                    }
                    R.id.nav_search -> {
                        loadFragment(SearchFragment())
                        true
                    }
                    R.id.nav_bookmark -> {
                        loadFragment(BookmarkFragment())
                        true
                    }
                    R.id.nav_settings -> {
                        loadFragment(SettingsFragment())
                        true
                    }
                    else -> false
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    private fun loadFragment(fragment: Fragment) {

            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit()
        }

}