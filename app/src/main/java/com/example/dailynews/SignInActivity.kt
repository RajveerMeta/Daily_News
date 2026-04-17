package com.example.dailynews

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.dailynews.databinding.ActivitySignInBinding
import com.google.firebase.auth.FirebaseAuth

class SignInActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySignInBinding
    private lateinit var auth: FirebaseAuth
    
    companion object {
        private const val PREF_NAME = "DailyNewsPrefs"
        private const val KEY_IS_LOGGED_IN = "isLoggedIn"
        private const val KEY_USER_EMAIL = "userEmail"
        private const val KEY_USER_NAME = "userName"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            auth = FirebaseAuth.getInstance()
            
            if (auth.currentUser != null) {
                navigateToMainActivity()
                return
            }
            
            binding = ActivitySignInBinding.inflate(layoutInflater)
            setContentView(binding.root)

            setupClickListeners()
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }
    
    private fun setupClickListeners() {
        binding.tvSignUp.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }

        binding.btnSignIn.setOnClickListener {
            handleSignIn()
        }
    }
    
    private fun handleSignIn() {
        try {
            val email = binding.etEmail.text?.toString()?.trim() ?: ""
            val password = binding.etPassword.text?.toString()?.trim() ?: ""
            
            if (email.isEmpty()) {
                binding.tilEmail.error = "Email is required"
                binding.etEmail.requestFocus()
                return
            }
            
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.tilEmail.error = "Enter a valid email"
                binding.etEmail.requestFocus()
                return
            }
            
            binding.tilEmail.error = null
            
            if (password.isEmpty()) {
                binding.tilPassword.error = "Password is required"
                binding.etPassword.requestFocus()
                return
            }
            
            if (password.length < 6) {
                binding.tilPassword.error = "Password must be at least 6 characters"
                binding.etPassword.requestFocus()
                return
            }
            
            binding.tilPassword.error = null
            
            binding.btnSignIn.isEnabled = false
            binding.btnSignIn.text = "Signing in..."
            
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    binding.btnSignIn.isEnabled = true
                    binding.btnSignIn.text = "Sign In"
                    
                    if (task.isSuccessful) {
                        val user = auth.currentUser
                        val userName = user?.email?.substringBefore("@") ?: "User"
                        
                        saveUserSession(email, userName)
                        
                        Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()
                        navigateToMainActivity()
                    } else {
                        val errorMessage = task.exception?.message ?: "Authentication failed"
                        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                    }
                }
        } catch (e: Exception) {
            binding.btnSignIn.isEnabled = true
            binding.btnSignIn.text = "Sign In"
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }
    
    private fun saveUserSession(email: String, name: String) {
        try {
            val sharedPreferences = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val editor = sharedPreferences.edit()
            editor.putBoolean(KEY_IS_LOGGED_IN, true)
            editor.putString(KEY_USER_EMAIL, email)
            editor.putString(KEY_USER_NAME, name)
            editor.apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}

