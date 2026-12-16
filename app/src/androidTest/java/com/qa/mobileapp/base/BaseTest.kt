package com.qa.mobileapp.base

import android.content.Context
import android.content.Intent
import androidx.test.espresso.intent.Intents
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.qa.mobileapp.data.SessionManager
import com.qa.mobileapp.utils.FailureScreenshotRule
import com.qa.mobileapp.utils.TestData
import org.junit.After
import org.junit.Before
import org.junit.Rule

/**
 * Base test class inherited by all instrumentation test suites.
 *
 * Responsibilities:
 * - Enforces clean test isolation before every test by resetting SharedPreferences.
 * - Initializes and releases Espresso Intents for Activity navigation verification.
 * - Exposes [UiDevice] for system-level interactions (e.g., hardware Back press).
 * - Attaches [FailureScreenshotRule] to automatically capture failure screenshots.
 */
abstract class BaseTest {

    @get:Rule
    val failureScreenshotRule = FailureScreenshotRule()

    protected val targetContext: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    protected val device: UiDevice
        get() = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    protected open val clearAppPreferencesBeforeTest: Boolean = true

    @Before
    open fun setUpBase() {
        if (clearAppPreferencesBeforeTest) {
            resetPersistedAppState()
        }
        Intents.init()
    }

    @After
    open fun tearDownBase() {
        try {
            Intents.release()
        } catch (_: IllegalStateException) {
            // Safe guard if Intents was already released or not initialized
        }
    }

    /**
     * Clears persisted SharedPreferences so each test begins in a deterministic
     * clean state regardless of prior test outcomes.
     */
    protected fun resetPersistedAppState() {
        targetContext
            .getSharedPreferences(APP_PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    protected fun buildFreshLaunchIntent(activityClass: Class<*>): Intent {
        return Intent(targetContext, activityClass).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
    }

    /**
     * Authenticates the seeded QA user directly via [SessionManager] so downstream
     * screen suites (Home, Profile, Settings) remain decoupled from Login UI.
     */
    protected fun seedAuthenticatedSession() {
        val result = SessionManager(targetContext)
            .authenticate(TestData.VALID_EMAIL, TestData.VALID_PASSWORD)
        check(result is SessionManager.AuthResult.Success) {
            "Failed to seed authenticated session for ${TestData.VALID_EMAIL}"
        }
    }

    companion object {
        const val APP_PREFS_NAME = "qa_shoptrack_prefs"
    }
}
