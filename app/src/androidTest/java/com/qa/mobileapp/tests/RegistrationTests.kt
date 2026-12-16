package com.qa.mobileapp.tests

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.qa.mobileapp.LoginActivity
import com.qa.mobileapp.RegistrationActivity
import com.qa.mobileapp.base.BaseTest
import com.qa.mobileapp.pages.RegistrationPage
import com.qa.mobileapp.utils.NegativeTest
import com.qa.mobileapp.utils.SmokeTest
import com.qa.mobileapp.utils.TestData
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Functional and Negative validation tests for [RegistrationActivity].
 * Covers TC_REG_01 through TC_REG_07.
 */
@RunWith(AndroidJUnit4::class)
class RegistrationTests : BaseTest() {

    @SmokeTest
    @Test
    fun tcReg01_validRegistration_navigatesToLoginWithSuccessBanner() {
        ActivityScenario.launch<RegistrationActivity>(
            buildFreshLaunchIntent(RegistrationActivity::class.java)
        ).use {
            RegistrationPage()
                .verifyScreenLoaded()
                .registerValidUser(
                    name = TestData.NEW_USER_NAME,
                    email = TestData.NEW_USER_EMAIL,
                    password = TestData.NEW_USER_PASSWORD
                )
                .verifyRegistrationSuccessBanner(TestData.MSG_REGISTRATION_SUCCESS)

            intended(hasComponent(LoginActivity::class.java.name))
        }
    }

    @NegativeTest
    @Test
    fun tcReg02_existingEmail_showsDuplicateEmailError() {
        ActivityScenario.launch<RegistrationActivity>(
            buildFreshLaunchIntent(RegistrationActivity::class.java)
        ).use {
            RegistrationPage()
                .submitForm(
                    name = TestData.VALID_NAME,
                    email = TestData.VALID_EMAIL,
                    password = TestData.VALID_PASSWORD,
                    confirmPassword = TestData.VALID_PASSWORD
                )
                .verifyFormError(TestData.ERR_EMAIL_EXISTS)
        }
    }

    @NegativeTest
    @Test
    fun tcReg03_invalidEmailFormat_showsEmailValidationError() {
        ActivityScenario.launch<RegistrationActivity>(
            buildFreshLaunchIntent(RegistrationActivity::class.java)
        ).use {
            RegistrationPage()
                .submitForm(
                    name = TestData.NEW_USER_NAME,
                    email = TestData.INVALID_EMAIL_FORMAT,
                    password = TestData.NEW_USER_PASSWORD,
                    confirmPassword = TestData.NEW_USER_PASSWORD
                )
                .verifyEmailError(TestData.ERR_INVALID_EMAIL)
        }
    }

    @NegativeTest
    @Test
    fun tcReg04_emptyRequiredFields_showsAllRequiredFieldErrors() {
        ActivityScenario.launch<RegistrationActivity>(
            buildFreshLaunchIntent(RegistrationActivity::class.java)
        ).use {
            RegistrationPage()
                .submitForm(
                    name = TestData.EMPTY_VALUE,
                    email = TestData.EMPTY_VALUE,
                    password = TestData.EMPTY_VALUE,
                    confirmPassword = TestData.EMPTY_VALUE
                )
                .verifyNameError(TestData.ERR_EMPTY_NAME)
                .verifyEmailError(TestData.ERR_EMPTY_EMAIL)
                .verifyPasswordError(TestData.ERR_EMPTY_PASSWORD)
        }
    }

    @NegativeTest
    @Test
    fun tcReg05_weakPassword_showsPasswordStrengthError() {
        ActivityScenario.launch<RegistrationActivity>(
            buildFreshLaunchIntent(RegistrationActivity::class.java)
        ).use {
            RegistrationPage()
                .submitForm(
                    name = TestData.NEW_USER_NAME,
                    email = TestData.NEW_USER_EMAIL,
                    password = TestData.WEAK_PASSWORD,
                    confirmPassword = TestData.WEAK_PASSWORD
                )
                .verifyPasswordError(TestData.ERR_WEAK_PASSWORD)
        }
    }

    @NegativeTest
    @Test
    fun tcReg06_passwordMismatch_showsConfirmPasswordError() {
        ActivityScenario.launch<RegistrationActivity>(
            buildFreshLaunchIntent(RegistrationActivity::class.java)
        ).use {
            RegistrationPage()
                .submitForm(
                    name = TestData.NEW_USER_NAME,
                    email = TestData.NEW_USER_EMAIL,
                    password = TestData.NEW_USER_PASSWORD,
                    confirmPassword = TestData.MISMATCHED_PASSWORD
                )
                .verifyConfirmPasswordError(TestData.ERR_PASSWORD_MISMATCH)
        }
    }

    @Test
    fun tcReg07_successfulRegistration_allowsImmediateLogin() {
        ActivityScenario.launch<RegistrationActivity>(
            buildFreshLaunchIntent(RegistrationActivity::class.java)
        ).use {
            RegistrationPage()
                .registerValidUser(
                    name = TestData.NEW_USER_NAME,
                    email = TestData.NEW_USER_EMAIL,
                    password = TestData.NEW_USER_PASSWORD
                )
                .loginAs(TestData.NEW_USER_EMAIL, TestData.NEW_USER_PASSWORD)
                .verifyUserGreeting(TestData.NEW_USER_NAME, TestData.NEW_USER_EMAIL)
        }
    }
}
