package com.qa.mobileapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.qa.mobileapp.data.SessionManager
import com.qa.mobileapp.databinding.ActivitySettingsBinding

/**
 * Manages persisted user preference toggles (notifications, theme mode,
 * auto-sync) and navigation back to [HomeActivity].
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        renderSettingsState()

        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            sessionManager.setNotificationsEnabled(isChecked)
            updateStateLabels()
        }

        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            sessionManager.setDarkModeEnabled(isChecked)
            updateStateLabels()
        }

        binding.switchAutoSync.setOnCheckedChangeListener { _, isChecked ->
            sessionManager.setAutoSyncEnabled(isChecked)
            updateStateLabels()
        }

        binding.btnResetSettings.setOnClickListener {
            sessionManager.resetSettingsToDefaults()
            renderSettingsState()
        }

        binding.btnSettingsBack.setOnClickListener {
            finish()
        }
    }

    private fun renderSettingsState() {
        binding.switchNotifications.isChecked = sessionManager.isNotificationsEnabled()
        binding.switchDarkMode.isChecked = sessionManager.isDarkModeEnabled()
        binding.switchAutoSync.isChecked = sessionManager.isAutoSyncEnabled()
        updateStateLabels()
    }

    private fun updateStateLabels() {
        binding.tvNotificationsState.text = if (sessionManager.isNotificationsEnabled()) {
            "Notifications: Enabled"
        } else {
            "Notifications: Disabled"
        }

        binding.tvDarkModeState.text = if (sessionManager.isDarkModeEnabled()) {
            "Theme Mode: Dark"
        } else {
            "Theme Mode: Standard"
        }

        binding.tvAutoSyncState.text = if (sessionManager.isAutoSyncEnabled()) {
            "Auto-Sync: On"
        } else {
            "Auto-Sync: Off"
        }
    }
}
