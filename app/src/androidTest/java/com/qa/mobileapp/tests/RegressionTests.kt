package com.qa.mobileapp.tests

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.qa.mobileapp.LoginActivity
import com.qa.mobileapp.base.BaseTest
import com.qa.mobileapp.pages.LoginPage
import com.qa.mobileapp.utils.RegressionTest
import com.qa.mobileapp.utils.TestData
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end Regression test suite validating multi-screen user journeys.
 * Covers TC_E2E_01 through TC_E2E_05.
 */
@RegressionTest
@RunWith(AndroidJUnit4::class)
class RegressionTests : BaseTest() {

    @Test
    fun tcE2e01_registrationToLoginJourney_authenticatesNewAccount() {
        ActivityScenario.launch<LoginActivity>(
            buildFreshLaunchIntent(LoginActivity::class.java)
        ).use {
            LoginPage()
                .tapCreateAccount()
                .registerValidUser(
                    name = TestData.NEW_USER_NAME,
                    email = TestData.NEW_USER_EMAIL,
                    password = TestData.NEW_USER_PASSWORD
                )
                .verifyRegistrationSuccessBanner(TestData.MSG_REGISTRATION_SUCCESS)
                .loginAs(TestData.NEW_USER_EMAIL, TestData.NEW_USER_PASSWORD)
                .verifyUserGreeting(TestData.NEW_USER_NAME, TestData.NEW_USER_EMAIL)
        }
    }

    @Test
    fun tcE2e02_loginToDashboardJourney_displaysPersonalizedWelcome() {
        ActivityScenario.launch<LoginActivity>(
            buildFreshLaunchIntent(LoginActivity::class.java)
        ).use {
            LoginPage()
                .loginAs(TestData.VALID_EMAIL, TestData.VALID_PASSWORD)
                .verifyAllUiElementsVisible()
                .verifyUserGreeting(TestData.VALID_NAME, TestData.VALID_EMAIL)
        }
    }

    @Test
    fun tcE2e03_dashboardToProfileJourney_reflectsUpdatedNameOnHome() {
        ActivityScenario.launch<LoginActivity>(
            buildFreshLaunchIntent(LoginActivity::class.java)
        ).use {
            LoginPage()
                .loginAs(TestData.VALID_EMAIL, TestData.VALID_PASSWORD)
                .openProfile()
                .updateProfile(
                    name = TestData.UPDATED_NAME,
                    phone = TestData.UPDATED_PHONE,
                    bio = TestData.UPDATED_BIO
                )
                .tapSave()
                .verifySaveSuccess(TestData.MSG_PROFILE_SAVED)
                .tapBackToDashboard()
                .verifyUserGreeting(TestData.UPDATED_NAME, TestData.VALID_EMAIL)
        }
    }

    @Test
    fun tcE2e04_dashboardToSettingsJourney_persistsPreferencesAcrossRelogin() {
        ActivityScenario.launch<LoginActivity>(
            buildFreshLaunchIntent(LoginActivity::class.java)
        ).use {
            LoginPage()
                .loginAs(TestData.VALID_EMAIL, TestData.VALID_PASSWORD)
                .openSettings()
                .toggleDarkMode()
                .verifyDarkModeState(enabled = true)
                .tapBackToDashboard()
                .tapLogout()
                .loginAs(TestData.VALID_EMAIL, TestData.VALID_PASSWORD)
                .openSettings()
                .verifyDarkModeState(enabled = true)
        }
    }

    @Test
    fun tcE2e05_logoutAndLoginAgainJourney_preservesUserAndSessionFlow() {
        ActivityScenario.launch<LoginActivity>(
            buildFreshLaunchIntent(LoginActivity::class.java)
        ).use {
            LoginPage()
                .loginAs(TestData.VALID_EMAIL, TestData.VALID_PASSWORD)
                .openProfile()
                .updateProfile(
                    name = TestData.UPDATED_NAME,
                    phone = TestData.UPDATED_PHONE,
                    bio = TestData.UPDATED_BIO
                )
                .tapSave()
                .tapBackToDashboard()
                .tapLogout()
                .verifyScreenLoaded()
                .loginAs(TestData.VALID_EMAIL, TestData.VALID_PASSWORD)
                .verifyUserGreeting(TestData.UPDATED_NAME, TestData.VALID_EMAIL)
        }
    }
}
