package com.qa.mobileapp.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject

/**
 * Lightweight SharedPreferences-backed user, profile, and settings repository
 * for the sample Application Under Test (AUT).
 *
 * Uses the same preferences file name (`qa_shoptrack_prefs`) that `BaseTest`
 * clears before each instrumentation test to guarantee deterministic test isolation.
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    init {
        ensureSeedUserExists()
    }

    data class UserRecord(
        val name: String,
        val email: String,
        val password: String,
        val phone: String = "",
        val bio: String = ""
    )

    sealed class AuthResult {
        data class Success(val user: UserRecord) : AuthResult()
        data class Error(val message: String) : AuthResult()
    }

    sealed class RegisterResult {
        data class Success(val user: UserRecord) : RegisterResult()
        data class Error(val message: String) : RegisterResult()
    }

    private fun ensureSeedUserExists() {
        val usersMap = loadUsersJson()
        if (!usersMap.has(SEED_EMAIL)) {
            val seedJson = JSONObject().apply {
                put(FIELD_NAME, SEED_NAME)
                put(FIELD_EMAIL, SEED_EMAIL)
                put(FIELD_PASSWORD, SEED_PASSWORD)
                put(FIELD_PHONE, SEED_PHONE)
                put(FIELD_BIO, SEED_BIO)
            }
            usersMap.put(SEED_EMAIL, seedJson)
            prefs.edit().putString(KEY_USERS_JSON, usersMap.toString()).apply()
        }
    }

    private fun loadUsersJson(): JSONObject {
        val raw = prefs.getString(KEY_USERS_JSON, null) ?: return JSONObject()
        return try {
            JSONObject(raw)
        } catch (_: Exception) {
            JSONObject()
        }
    }

    private fun saveUsersJson(usersJson: JSONObject) {
        prefs.edit().putString(KEY_USERS_JSON, usersJson.toString()).commit()
    }

    fun authenticate(email: String, password: String): AuthResult {
        val normalizedEmail = email.trim().lowercase()
        val users = loadUsersJson()
        if (!users.has(normalizedEmail)) {
            return AuthResult.Error("Invalid email or password")
        }
        val userObj = users.getJSONObject(normalizedEmail)
        val storedPassword = userObj.optString(FIELD_PASSWORD, "")
        if (storedPassword != password) {
            return AuthResult.Error("Invalid email or password")
        }
        prefs.edit().putString(KEY_CURRENT_USER_EMAIL, normalizedEmail).commit()
        return AuthResult.Success(jsonToUser(userObj))
    }

    fun registerUser(name: String, email: String, password: String): RegisterResult {
        val normalizedEmail = email.trim().lowercase()
        val users = loadUsersJson()
        if (users.has(normalizedEmail)) {
            return RegisterResult.Error("An account with this email already exists")
        }
        val newUser = UserRecord(
            name = name.trim(),
            email = normalizedEmail,
            password = password,
            phone = "",
            bio = ""
        )
        val userObj = JSONObject().apply {
            put(FIELD_NAME, newUser.name)
            put(FIELD_EMAIL, newUser.email)
            put(FIELD_PASSWORD, newUser.password)
            put(FIELD_PHONE, newUser.phone)
            put(FIELD_BIO, newUser.bio)
        }
        users.put(normalizedEmail, userObj)
        saveUsersJson(users)
        return RegisterResult.Success(newUser)
    }

    fun isLoggedIn(): Boolean = getLoggedInUser() != null

    fun getLoggedInUser(): UserRecord? {
        val activeEmail = prefs.getString(KEY_CURRENT_USER_EMAIL, null) ?: return null
        val users = loadUsersJson()
        if (!users.has(activeEmail)) return null
        return jsonToUser(users.getJSONObject(activeEmail))
    }

    fun updateProfile(name: String, phone: String, bio: String): Boolean {
        val activeEmail = prefs.getString(KEY_CURRENT_USER_EMAIL, null) ?: return false
        val users = loadUsersJson()
        if (!users.has(activeEmail)) return false
        val userObj = users.getJSONObject(activeEmail)
        userObj.put(FIELD_NAME, name.trim())
        userObj.put(FIELD_PHONE, phone.trim())
        userObj.put(FIELD_BIO, bio.trim())
        users.put(activeEmail, userObj)
        saveUsersJson(users)
        return true
    }

    fun logout() {
        prefs.edit().remove(KEY_CURRENT_USER_EMAIL).commit()
    }

    fun isNotificationsEnabled(): Boolean = prefs.getBoolean(KEY_NOTIFICATIONS, true)

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS, enabled).commit()
    }

    fun isDarkModeEnabled(): Boolean = prefs.getBoolean(KEY_DARK_MODE, false)

    fun setDarkModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).commit()
    }

    fun isAutoSyncEnabled(): Boolean = prefs.getBoolean(KEY_AUTO_SYNC, true)

    fun setAutoSyncEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_SYNC, enabled).commit()
    }

    fun resetSettingsToDefaults() {
        prefs.edit()
            .putBoolean(KEY_NOTIFICATIONS, true)
            .putBoolean(KEY_DARK_MODE, false)
            .putBoolean(KEY_AUTO_SYNC, true)
            .commit()
    }

    private fun jsonToUser(obj: JSONObject): UserRecord {
        return UserRecord(
            name = obj.optString(FIELD_NAME, ""),
            email = obj.optString(FIELD_EMAIL, ""),
            password = obj.optString(FIELD_PASSWORD, ""),
            phone = obj.optString(FIELD_PHONE, ""),
            bio = obj.optString(FIELD_BIO, "")
        )
    }

    companion object {
        const val PREFS_NAME = "qa_shoptrack_prefs"
        private const val KEY_USERS_JSON = "users_json"
        private const val KEY_CURRENT_USER_EMAIL = "current_user_email"
        private const val KEY_NOTIFICATIONS = "setting_notifications"
        private const val KEY_DARK_MODE = "setting_dark_mode"
        private const val KEY_AUTO_SYNC = "setting_auto_sync"

        private const val FIELD_NAME = "name"
        private const val FIELD_EMAIL = "email"
        private const val FIELD_PASSWORD = "password"
        private const val FIELD_PHONE = "phone"
        private const val FIELD_BIO = "bio"

        private const val SEED_NAME = "Arpit Raikwar"
        private const val SEED_EMAIL = "qa.intern@example.com"
        private const val SEED_PASSWORD = "QaUser@2026"
        private const val SEED_PHONE = "9876543210"
        private const val SEED_BIO = "B.Tech IT student & QA Automation Intern candidate."
    }
}
