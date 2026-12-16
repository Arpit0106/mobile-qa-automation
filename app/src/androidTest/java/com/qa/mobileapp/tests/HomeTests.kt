package com.qa.mobileapp.tests

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.qa.mobileapp.HomeActivity
import com.qa.mobileapp.LoginActivity
import com.qa.mobileapp.ProfileActivity
import com.qa.mobileapp.SettingsActivity
import com.qa.mobileapp.base.BaseTest
import com.qa.mobileapp.pages.HomePage
import com.qa.mobileapp.utils.SmokeTest
import com.qa.mobileapp.utils.TestData
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI, Navigation, and Session tests for [HomeActivity].
 * Covers TC_HOME_01 through TC_HOME_05.
 */
@RunWith(AndroidJUnit4::class)
class HomeTests : BaseTest() {

    @Before
    fun setUpAuthenticatedSession() {
        seedAuthenticatedSession()
    }

    @SmokeTest
    @Test
    fun tcHome01_dashboard_loadsSuccessfullyWithActiveUser() {
        ActivityScenario.launch<HomeActivity>(
            buildFreshLaunchIntent(HomeActivity::class.java)
        ).use {
            HomePage()
                .verifyDashboardLoaded()
                .verifyUserGreeting(TestData.VALID_NAME, TestData.VALID_EMAIL)
        }
    }

    @Test
    fun tcHome02_dashboard_displaysAllExpectedUiElements() {
        ActivityScenario.launch<HomeActivity>(
            buildFreshLaunchIntent(HomeActivity::class.java)
        ).use {
            HomePage().verifyAllUiElementsVisible()
        }
    }

    @Test
    fun tcHome03_navigationButtons_openProfileAndSettingsScreens() {
        ActivityScenario.launch<HomeActivity>(
            buildFreshLaunchIntent(HomeActivity::class.java)
        ).use {
            val homePage = HomePage().verifyDashboardLoaded()

            homePage.openProfile()
                .tapBackToDashboard()
                .openSettings()

            intended(hasComponent(ProfileActivity::class.java.name))
            intended(hasComponent(SettingsActivity::class.java.name))
        }
    }

    @SmokeTest
    @Test
    fun tcHome04_logoutButton_clearsSessionAndReturnsToLogin() {
        ActivityScenario.launch<HomeActivity>(
            buildFreshLaunchIntent(HomeActivity::class.java)
        ).use {
            HomePage()
                .verifyDashboardLoaded()
                .tapLogout()
                .verifyScreenLoaded()

            intended(hasComponent(LoginActivity::class.java.name))
        }
    }

    @Test
    fun tcHome05_hardwareBackFromChildScreen_returnsToDashboard() {
        ActivityScenario.launch<HomeActivity>(
            buildFreshLaunchIntent(HomeActivity::class.java)
        ).use {
            HomePage()
                .verifyDashboardLoaded()
                .openProfile()
                .verifyProfileScreenLoaded()

            // UI Automator system hardware Back button test
            device.pressBack()

            HomePage().verifyDashboardLoaded()
        }
    }
}
