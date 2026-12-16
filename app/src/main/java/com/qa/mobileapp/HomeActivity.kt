package com.qa.mobileapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.qa.mobileapp.data.SessionManager
import com.qa.mobileapp.databinding.ActivityHomeBinding

/**
 * Authenticated home dashboard showing active user summary and navigation
 * actions to [ProfileActivity], [SettingsActivity], and logout.
 */
class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        binding.btnOpenProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        binding.btnOpenSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            sessionManager.logout()
            val loginIntent = Intent(this, LoginActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            startActivity(loginIntent)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        val user = sessionManager.getLoggedInUser()
        if (user == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        binding.tvWelcomeUser.text = "Welcome, ${user.name}"
        binding.tvHomeUserEmail.text = user.email
    }
}
