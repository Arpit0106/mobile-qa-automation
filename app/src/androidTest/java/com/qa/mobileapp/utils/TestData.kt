package com.qa.mobileapp.utils

/**
 * Centralized deterministic test data used across instrumentation test suites.
 * Separates test data from test logic so inputs can be updated in one place.
 */
object TestData {

    // Seeded default user available inside the sample app for login/profile/settings tests
    const val VALID_NAME = "Arpit Raikwar"
    const val VALID_EMAIL = "qa.intern@example.com"
    const val VALID_PASSWORD = "QaUser@2026"
    const val VALID_PHONE = "9876543210"
    const val VALID_BIO = "B.Tech IT student & QA Automation Intern candidate."

    // Negative test inputs
    const val INVALID_PASSWORD = "WrongPassword123"
    const val UNREGISTERED_EMAIL = "nobody.registered@example.com"
    const val INVALID_EMAIL_FORMAT = "invalid-email-at-domain"
    const val WEAK_PASSWORD = "123"
    const val MISMATCHED_PASSWORD = "DifferentPassword@1"
    const val EMPTY_VALUE = ""

    // New registration test user
    const val NEW_USER_NAME = "Priya Sharma"
    const val NEW_USER_EMAIL = "priya.qa@example.com"
    const val NEW_USER_PASSWORD = "SecurePass@99"

    // Updated profile inputs
    const val UPDATED_NAME = "Arpit R. QA"
    const val UPDATED_PHONE = "9123456789"
    const val UPDATED_BIO = "Focused on Android Espresso & Cloud CI/CD."

    // Expected validation & status messages (must match strings/app behavior)
    const val ERR_INVALID_CREDENTIALS = "Invalid email or password"
    const val ERR_EMPTY_EMAIL = "Email is required"
    const val ERR_INVALID_EMAIL = "Enter a valid email address"
    const val ERR_EMPTY_PASSWORD = "Password is required"
    const val ERR_WEAK_PASSWORD = "Password must be at least 8 characters with letters and numbers"
    const val ERR_PASSWORD_MISMATCH = "Passwords do not match"
    const val ERR_EMPTY_NAME = "Full name is required"
    const val ERR_EMAIL_EXISTS = "An account with this email already exists"
    const val MSG_PROFILE_SAVED = "Profile updated successfully"
    const val MSG_REGISTRATION_SUCCESS = "Registration successful. Please log in."
}
