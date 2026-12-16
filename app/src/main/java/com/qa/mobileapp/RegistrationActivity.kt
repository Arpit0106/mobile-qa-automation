package com.qa.mobileapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.qa.mobileapp.data.SessionManager
import com.qa.mobileapp.data.ValidationUtils
import com.qa.mobileapp.databinding.ActivityRegistrationBinding

/**
 * Handles new user sign-up with field validation, password strength checks,
 * password confirmation matching, and duplicate-email detection.
 */
class RegistrationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistrationBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistrationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        binding.btnRegister.setOnClickListener {
            attemptRegistration()
        }

        binding.btnBackToLogin.setOnClickListener {
            finish()
        }
    }

    private fun attemptRegistration() {
        clearErrors()

        val name = binding.etRegName.text?.toString().orEmpty().trim()
        val email = binding.etRegEmail.text?.toString().orEmpty().trim()
        val password = binding.etRegPassword.text?.toString().orEmpty()
        val confirmPassword = binding.etRegConfirmPassword.text?.toString().orEmpty()

        var hasError = false

        if (name.isEmpty()) {
            binding.tvRegNameError.text = "Full name is required"
            binding.tvRegNameError.visibility = View.VISIBLE
            hasError = true
        }

        if (email.isEmpty()) {
            binding.tvRegEmailError.text = "Email is required"
            binding.tvRegEmailError.visibility = View.VISIBLE
            hasError = true
        } else if (!ValidationUtils.isValidEmail(email)) {
            binding.tvRegEmailError.text = "Enter a valid email address"
            binding.tvRegEmailError.visibility = View.VISIBLE
            hasError = true
        }

        if (password.isEmpty()) {
            binding.tvRegPasswordError.text = "Password is required"
            binding.tvRegPasswordError.visibility = View.VISIBLE
            hasError = true
        } else if (!ValidationUtils.isStrongPassword(password)) {
            binding.tvRegPasswordError.text =
                "Password must be at least 8 characters with letters and numbers"
            binding.tvRegPasswordError.visibility = View.VISIBLE
            hasError = true
        }

        if (confirmPassword != password) {
            binding.tvRegConfirmPasswordError.text = "Passwords do not match"
            binding.tvRegConfirmPasswordError.visibility = View.VISIBLE
            hasError = true
        }

        if (hasError) {
            return
        }

        when (val result = sessionManager.registerUser(name, email, password)) {
            is SessionManager.RegisterResult.Success -> {
                val loginIntent = Intent(this, LoginActivity::class.java).apply {
                    putExtra(LoginActivity.EXTRA_REGISTRATION_SUCCESS, true)
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(loginIntent)
                finish()
            }
            is SessionManager.RegisterResult.Error -> {
                binding.tvRegFormError.text = result.message
                binding.tvRegFormError.visibility = View.VISIBLE
            }
        }
    }

    private fun clearErrors() {
        binding.tvRegNameError.visibility = View.GONE
        binding.tvRegEmailError.visibility = View.GONE
        binding.tvRegPasswordError.visibility = View.GONE
        binding.tvRegConfirmPasswordError.visibility = View.GONE
        binding.tvRegFormError.visibility = View.GONE
    }
}
