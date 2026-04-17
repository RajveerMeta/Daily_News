package com.example.dailynews

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.dailynews.databinding.ActivitySignUpBinding
import com.google.firebase.auth.FirebaseAuth

class SignUpActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySignUpBinding
    private lateinit var auth: FirebaseAuth
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            auth = FirebaseAuth.getInstance()
            
            binding = ActivitySignUpBinding.inflate(layoutInflater)
            setContentView(binding.root)

            setupClickListeners()
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }
    
    private fun setupClickListeners() {
        binding.tvSignIn.setOnClickListener {
            finish()
        }

        binding.btnSignUp.setOnClickListener {
            handleSignUp()
        }
    }
    
    private fun handleSignUp() {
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
            
            binding.btnSignUp.isEnabled = false
            binding.btnSignUp.text = "Creating account..."
            
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    binding.btnSignUp.isEnabled = true
                    binding.btnSignUp.text = "Sign Up"
                    
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Signup Successful", Toast.LENGTH_SHORT).show()
                        
                        val intent = Intent(this, SignInActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    } else {
                        val errorMessage = task.exception?.message ?: "Registration failed"
                        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                    }
                }
        } catch (e: Exception) {
            binding.btnSignUp.isEnabled = true
            binding.btnSignUp.text = "Sign Up"
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }
}

