package com.qa.mobileapp.pages

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.matcher.ViewMatchers.withId
import com.qa.mobileapp.R
import com.qa.mobileapp.utils.TestAssertions

/**
 * Page Object representing [com.qa.mobileapp.SettingsActivity].
 */
class SettingsPage {

    fun verifySettingsScreenLoaded(): SettingsPage {
        TestAssertions.assertDisplayed(R.id.tvSettingsTitle)
        TestAssertions.assertDisplayed(R.id.switchNotifications)
        TestAssertions.assertDisplayed(R.id.switchDarkMode)
        TestAssertions.assertDisplayed(R.id.switchAutoSync)
        TestAssertions.assertDisplayed(R.id.btnResetSettings)
        TestAssertions.assertDisplayed(R.id.btnSettingsBack)
        return this
    }

    fun toggleNotifications(): SettingsPage {
        onView(withId(R.id.switchNotifications)).perform(scrollTo(), click())
        return this
    }

    fun toggleDarkMode(): SettingsPage {
        onView(withId(R.id.switchDarkMode)).perform(scrollTo(), click())
        return this
    }

    fun toggleAutoSync(): SettingsPage {
        onView(withId(R.id.switchAutoSync)).perform(scrollTo(), click())
        return this
    }

    fun tapResetToDefaults(): SettingsPage {
        onView(withId(R.id.btnResetSettings)).perform(scrollTo(), click())
        return this
    }

    fun verifyNotificationsState(enabled: Boolean): SettingsPage {
        TestAssertions.assertChecked(R.id.switchNotifications, enabled)
        val expected = if (enabled) "Notifications: Enabled" else "Notifications: Disabled"
        TestAssertions.assertTextEquals(R.id.tvNotificationsState, expected)
        return this
    }

    fun verifyDarkModeState(enabled: Boolean): SettingsPage {
        TestAssertions.assertChecked(R.id.switchDarkMode, enabled)
        val expected = if (enabled) "Theme Mode: Dark" else "Theme Mode: Standard"
        TestAssertions.assertTextEquals(R.id.tvDarkModeState, expected)
        return this
    }

    fun verifyAutoSyncState(enabled: Boolean): SettingsPage {
        TestAssertions.assertChecked(R.id.switchAutoSync, enabled)
        val expected = if (enabled) "Auto-Sync: On" else "Auto-Sync: Off"
        TestAssertions.assertTextEquals(R.id.tvAutoSyncState, expected)
        return this
    }

    fun tapBackToDashboard(): HomePage {
        onView(withId(R.id.btnSettingsBack)).perform(scrollTo(), click())
        return HomePage().verifyDashboardLoaded()
    }
}
