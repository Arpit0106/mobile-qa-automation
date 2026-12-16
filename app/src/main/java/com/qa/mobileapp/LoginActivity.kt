package com.qa.mobileapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.qa.mobileapp.data.SessionManager
import com.qa.mobileapp.databinding.ActivityLoginBinding

/**
 * Handles user authentication, input validation, and navigation to
 * [RegistrationActivity] or [HomeActivity].
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        if (intent.getBooleanExtra(EXTRA_REGISTRATION_SUCCESS, false)) {
            binding.tvLoginSuccessBanner.text = "Registration successful. Please log in."
            binding.tvLoginSuccessBanner.visibility = View.VISIBLE
        }

        binding.btnLogin.setOnClickListener {
            attemptLogin()
        }

        binding.btnGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegistrationActivity::class.java))
        }
    }

    private fun attemptLogin() {
        clearErrors()

        val email = binding.etLoginEmail.text?.toString().orEmpty().trim()
        val password = binding.etLoginPassword.text?.toString().orEmpty()

        var hasFieldError = false

        if (email.isEmpty()) {
            binding.tvLoginEmailError.text = "Email is required"
            binding.tvLoginEmailError.visibility = View.VISIBLE
            hasFieldError = true
        }

        if (password.isEmpty()) {
            binding.tvLoginPasswordError.text = "Password is required"
            binding.tvLoginPasswordError.visibility = View.VISIBLE
            hasFieldError = true
        }

        if (hasFieldError) {
            return
        }

        when (val result = sessionManager.authenticate(email, password)) {
            is SessionManager.AuthResult.Success -> {
                val homeIntent = Intent(this, HomeActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                }
                startActivity(homeIntent)
                finish()
            }
            is SessionManager.AuthResult.Error -> {
                binding.tvLoginError.text = result.message
                binding.tvLoginError.visibility = View.VISIBLE
            }
        }
    }

    private fun clearErrors() {
        binding.tvLoginSuccessBanner.visibility = View.GONE
        binding.tvLoginEmailError.visibility = View.GONE
        binding.tvLoginPasswordError.visibility = View.GONE
        binding.tvLoginError.visibility = View.GONE
    }

    companion object {
        const val EXTRA_REGISTRATION_SUCCESS = "extra_registration_success"
    }
}
