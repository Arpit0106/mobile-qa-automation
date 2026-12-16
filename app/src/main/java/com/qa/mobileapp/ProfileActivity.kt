package com.qa.mobileapp

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.qa.mobileapp.data.SessionManager
import com.qa.mobileapp.databinding.ActivityProfileBinding

/**
 * Displays and updates the active user's profile information with required
 * field validation and SharedPreferences persistence.
 */
class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        loadProfile()

        binding.btnSaveProfile.setOnClickListener {
            saveProfileChanges()
        }

        binding.btnProfileBack.setOnClickListener {
            finish()
        }
    }

    private fun loadProfile() {
        val user = sessionManager.getLoggedInUser()
        if (user == null) {
            finish()
            return
        }
        binding.tvProfileEmail.text = user.email
        binding.etProfileName.setText(user.name)
        binding.etProfilePhone.setText(user.phone)
        binding.etProfileBio.setText(user.bio)
    }

    private fun saveProfileChanges() {
        binding.tvProfileNameError.visibility = View.GONE
        binding.tvProfileStatus.visibility = View.GONE

        val updatedName = binding.etProfileName.text?.toString().orEmpty().trim()
        val updatedPhone = binding.etProfilePhone.text?.toString().orEmpty().trim()
        val updatedBio = binding.etProfileBio.text?.toString().orEmpty().trim()

        if (updatedName.isEmpty()) {
            binding.tvProfileNameError.text = "Full name is required"
            binding.tvProfileNameError.visibility = View.VISIBLE
            return
        }

        if (sessionManager.updateProfile(updatedName, updatedPhone, updatedBio)) {
            binding.tvProfileStatus.text = "Profile updated successfully"
            binding.tvProfileStatus.visibility = View.VISIBLE
        }
    }
}
