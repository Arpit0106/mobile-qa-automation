package com.qa.mobileapp.tests

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.qa.mobileapp.HomeActivity
import com.qa.mobileapp.SettingsActivity
import com.qa.mobileapp.base.BaseTest
import com.qa.mobileapp.pages.HomePage
import com.qa.mobileapp.pages.SettingsPage
import com.qa.mobileapp.utils.SmokeTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI, Interaction, and Persistence tests for [SettingsActivity].
 * Covers TC_SET_01 through TC_SET_04.
 */
@RunWith(AndroidJUnit4::class)
class SettingsTests : BaseTest() {

    @Before
    fun setUpAuthenticatedSession() {
        seedAuthenticatedSession()
    }

    @Test
    fun tcSet01_settingsScreen_opensWithDefaultToggleStates() {
        ActivityScenario.launch<SettingsActivity>(
            buildFreshLaunchIntent(SettingsActivity::class.java)
        ).use {
            SettingsPage()
                .verifySettingsScreenLoaded()
                .verifyNotificationsState(enabled = true)
                .verifyDarkModeState(enabled = false)
                .verifyAutoSyncState(enabled = true)
        }
    }

    @Test
    fun tcSet02_toggleSwitches_updateLabelsAndPersistAcrossReopen() {
        ActivityScenario.launch<HomeActivity>(
            buildFreshLaunchIntent(HomeActivity::class.java)
        ).use {
            HomePage()
                .openSettings()
                .toggleNotifications()
                .toggleDarkMode()
                .toggleAutoSync()
                .verifyNotificationsState(enabled = false)
                .verifyDarkModeState(enabled = true)
                .verifyAutoSyncState(enabled = false)
                .tapBackToDashboard()
                .openSettings()
                .verifyNotificationsState(enabled = false)
                .verifyDarkModeState(enabled = true)
                .verifyAutoSyncState(enabled = false)
        }
    }

    @Test
    fun tcSet03_resetToDefaults_restoresInitialToggleValues() {
        ActivityScenario.launch<SettingsActivity>(
            buildFreshLaunchIntent(SettingsActivity::class.java)
        ).use {
            SettingsPage()
                .toggleNotifications()
                .toggleDarkMode()
                .verifyNotificationsState(enabled = false)
                .verifyDarkModeState(enabled = true)
                .tapResetToDefaults()
                .verifyNotificationsState(enabled = true)
                .verifyDarkModeState(enabled = false)
                .verifyAutoSyncState(enabled = true)
        }
    }

    @SmokeTest
    @Test
    fun tcSet04_backNavigation_returnsToHomeDashboard() {
        ActivityScenario.launch<HomeActivity>(
            buildFreshLaunchIntent(HomeActivity::class.java)
        ).use {
            HomePage()
                .openSettings()
                .verifySettingsScreenLoaded()
                .tapBackToDashboard()
                .verifyAllUiElementsVisible()
        }
    }
}
