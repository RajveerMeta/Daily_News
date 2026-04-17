package com.example.dailynews

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.dailynews.databinding.FragmentSettingsBinding
import com.google.firebase.auth.FirebaseAuth

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private var auth: FirebaseAuth? = null
    
    companion object {
        private const val PREF_NAME = "DailyNewsPrefs"
        private const val KEY_IS_LOGGED_IN = "isLoggedIn"
        private const val KEY_USER_EMAIL = "userEmail"
        private const val KEY_USER_NAME = "userName"
        private const val KEY_DARK_MODE = "darkMode"
        private const val KEY_LANGUAGE = "language"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        try {
            auth = FirebaseAuth.getInstance()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        try {
            updateUserSection()
            loadDarkModeState()
            loadLanguagePreference()
            setupClickListeners()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    private fun updateUserSection() {
        try {
            val user = auth?.currentUser
            val isLoggedIn = user != null
            
            if (isLoggedIn) {
                val userName = user?.email?.substringBefore("@") ?: "User"
                val userEmail = user?.email ?: ""
                binding.tvGuestUser.text = userName
                binding.tvTapToLogin.text = userEmail
                binding.btnLogout.visibility = View.VISIBLE
            } else {
                binding.tvGuestUser.text = "Guest User"
                binding.tvTapToLogin.text = "Tap to login"
                binding.btnLogout.visibility = View.GONE
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadDarkModeState() {
        try {
            val sharedPreferences = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val isDarkMode = sharedPreferences.getBoolean(KEY_DARK_MODE, false)
            binding.switchDarkMode.isChecked = isDarkMode
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadLanguagePreference() {
        try {
            val sharedPreferences = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val language = sharedPreferences.getString(KEY_LANGUAGE, "English")
            binding.tvLanguageSelected.text = language
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupClickListeners() {
        try {
            binding.cardGuestUser.setOnClickListener {
                val user = auth?.currentUser
                
                if (user == null) {
                    val intent = Intent(requireContext(), SignInActivity::class.java)
                    startActivity(intent)
                }
            }

            binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
                saveDarkModeState(isChecked)
                applyDarkMode(isChecked)
                Toast.makeText(
                    requireContext(), 
                    if (isChecked) "Dark mode enabled" else "Dark mode disabled", 
                    Toast.LENGTH_SHORT
                ).show()
            }

            binding.cardLanguage.setOnClickListener {
                showLanguageDialog()
            }

            binding.cardAboutApp.setOnClickListener {
                val intent = Intent(requireContext(), AboutActivity::class.java)
                startActivity(intent)
            }

            binding.btnLogout.setOnClickListener {
                handleLogout()
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    private fun saveDarkModeState(isDarkMode: Boolean) {
        try {
            val sharedPreferences = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            sharedPreferences.edit().putBoolean(KEY_DARK_MODE, isDarkMode).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun applyDarkMode(isDarkMode: Boolean) {
        try {
            if (isDarkMode) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun showLanguageDialog() {
        try {
            val languages = arrayOf("English", "Hindi")
            val sharedPreferences = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val currentLanguage = sharedPreferences.getString(KEY_LANGUAGE, "English")
            val currentIndex = languages.indexOf(currentLanguage)

            AlertDialog.Builder(requireContext())
                .setTitle("Select Language")
                .setSingleChoiceItems(languages, currentIndex) { dialog, which ->
                    val selectedLanguage = languages[which]
                    saveLanguagePreference(selectedLanguage)
                    binding.tvLanguageSelected.text = selectedLanguage
                    Toast.makeText(requireContext(), "Language set to $selectedLanguage", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
                .setNegativeButton("Cancel", null)
                .show()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    private fun saveLanguagePreference(language: String) {
        try {
            val sharedPreferences = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            sharedPreferences.edit().putString(KEY_LANGUAGE, language).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun handleLogout() {
        try {
            auth?.signOut()
            
            clearUserSession()
            
            Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()
            
            val intent = Intent(requireContext(), SignInActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            
            requireActivity().finish()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    private fun clearUserSession() {
        try {
            val sharedPreferences = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor = sharedPreferences.edit()
            
            editor.remove(KEY_IS_LOGGED_IN)
            editor.remove(KEY_USER_EMAIL)
            editor.remove(KEY_USER_NAME)
            
            editor.apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            updateUserSection()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
