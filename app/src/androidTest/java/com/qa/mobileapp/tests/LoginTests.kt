package com.qa.mobileapp.tests

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.qa.mobileapp.HomeActivity
import com.qa.mobileapp.LoginActivity
import com.qa.mobileapp.RegistrationActivity
import com.qa.mobileapp.base.BaseTest
import com.qa.mobileapp.pages.LoginPage
import com.qa.mobileapp.utils.NegativeTest
import com.qa.mobileapp.utils.SmokeTest
import com.qa.mobileapp.utils.TestData
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Functional, Negative, and UI tests for [LoginActivity].
 * Covers TC_LOGIN_01 through TC_LOGIN_10.
 */
@RunWith(AndroidJUnit4::class)
class LoginTests : BaseTest() {

    @SmokeTest
    @Test
    fun tcLogin01_validLogin_navigatesToHomeDashboard() {
        ActivityScenario.launch<LoginActivity>(
            buildFreshLaunchIntent(LoginActivity::class.java)
        ).use {
            LoginPage()
                .verifyScreenLoaded()
                .loginAs(TestData.VALID_EMAIL, TestData.VALID_PASSWORD)
                .verifyUserGreeting(TestData.VALID_NAME, TestData.VALID_EMAIL)

            intended(hasComponent(HomeActivity::class.java.name))
        }
    }

    @NegativeTest
    @Test
    fun tcLogin02_invalidPassword_showsInvalidCredentialsError() {
        ActivityScenario.launch<LoginActivity>(
            buildFreshLaunchIntent(LoginActivity::class.java)
        ).use {
            LoginPage()
                .attemptInvalidLogin(TestData.VALID_EMAIL, TestData.INVALID_PASSWORD)
                .verifyAuthError(TestData.ERR_INVALID_CREDENTIALS)
        }
    }

    @NegativeTest
    @Test
    fun tcLogin03_unregisteredEmail_showsInvalidCredentialsError() {
        ActivityScenario.launch<LoginActivity>(
            buildFreshLaunchIntent(LoginActivity::class.java)
        ).use {
            LoginPage()
                .attemptInvalidLogin(TestData.UNREGISTERED_EMAIL, TestData.VALID_PASSWORD)
                .verifyAuthError(TestData.ERR_INVALID_CREDENTIALS)
        }
    }

    @NegativeTest
    @Test
    fun tcLogin04_emptyEmail_showsEmailRequiredError() {
        ActivityScenario.launch<LoginActivity>(
            buildFreshLaunchIntent(LoginActivity::class.java)
        ).use {
            LoginPage()
                .attemptInvalidLogin(TestData.EMPTY_VALUE, TestData.VALID_PASSWORD)
                .verifyEmailError(TestData.ERR_EMPTY_EMAIL)
        }
    }

    @NegativeTest
    @Test
    fun tcLogin05_emptyPassword_showsPasswordRequiredError() {
        ActivityScenario.launch<LoginActivity>(
            buildFreshLaunchIntent(LoginActivity::class.java)
        ).use {
            LoginPage()
                .attemptInvalidLogin(TestData.VALID_EMAIL, TestData.EMPTY_VALUE)
                .verifyPasswordError(TestData.ERR_EMPTY_PASSWORD)
        }
    }

    @NegativeTest
    @Test
    fun tcLogin06_bothFieldsEmpty_showsBothRequiredFieldErrors() {
        ActivityScenario.launch<LoginActivity>(
            buildFreshLaunchIntent(LoginActivity::class.java)
        ).use {
            LoginPage()
                .attemptInvalidLogin(TestData.EMPTY_VALUE, TestData.EMPTY_VALUE)
                .verifyEmailError(TestData.ERR_EMPTY_EMAIL)
                .verifyPasswordError(TestData.ERR_EMPTY_PASSWORD)
        }
    }

    @Test
    fun tcLogin07_passwordField_isMaskedByDefault() {
        ActivityScenario.launch<LoginActivity>(
            buildFreshLaunchIntent(LoginActivity::class.java)
        ).use {
            LoginPage()
                .verifyScreenLoaded()
                .enterPassword(TestData.VALID_PASSWORD)
                .verifyPasswordMasked()
        }
    }

    @Test
    fun tcLogin08_errorMessage_matchesExactValidationContract() {
        ActivityScenario.launch<LoginActivity>(
            buildFreshLaunchIntent(LoginActivity::class.java)
        ).use {
            LoginPage()
                .attemptInvalidLogin(TestData.UNREGISTERED_EMAIL, TestData.INVALID_PASSWORD)
                .verifyAuthError(TestData.ERR_INVALID_CREDENTIALS)
        }
    }

    @Test
    fun tcLogin09_createAccountButton_navigatesToRegistrationScreen() {
        ActivityScenario.launch<LoginActivity>(
            buildFreshLaunchIntent(LoginActivity::class.java)
        ).use {
            LoginPage()
                .verifyScreenLoaded()
                .tapCreateAccount()

            intended(hasComponent(RegistrationActivity::class.java.name))
        }
    }

    @Test
    fun tcLogin10_repeatedLoginAttempt_succeedsAfterPriorFailure() {
        ActivityScenario.launch<LoginActivity>(
            buildFreshLaunchIntent(LoginActivity::class.java)
        ).use {
            LoginPage()
                .attemptInvalidLogin(TestData.VALID_EMAIL, TestData.INVALID_PASSWORD)
                .verifyAuthError(TestData.ERR_INVALID_CREDENTIALS)
                .loginAs(TestData.VALID_EMAIL, TestData.VALID_PASSWORD)
                .verifyUserGreeting(TestData.VALID_NAME, TestData.VALID_EMAIL)
        }
    }
}
