package com.qa.mobileapp.pages

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.matcher.ViewMatchers.withId
import com.qa.mobileapp.R
import com.qa.mobileapp.utils.TestAssertions

/**
 * Page Object representing [com.qa.mobileapp.RegistrationActivity].
 */
class RegistrationPage {

    fun verifyScreenLoaded(): RegistrationPage {
        TestAssertions.assertDisplayed(R.id.tvRegisterTitle)
        TestAssertions.assertDisplayed(R.id.etRegName)
        TestAssertions.assertDisplayed(R.id.etRegEmail)
        TestAssertions.assertDisplayed(R.id.etRegPassword)
        TestAssertions.assertDisplayed(R.id.etRegConfirmPassword)
        TestAssertions.assertDisplayed(R.id.btnRegister)
        return this
    }

    fun enterFullName(name: String): RegistrationPage {
        onView(withId(R.id.etRegName))
            .perform(scrollTo(), replaceText(name), closeSoftKeyboard())
        return this
    }

    fun enterEmail(email: String): RegistrationPage {
        onView(withId(R.id.etRegEmail))
            .perform(scrollTo(), replaceText(email), closeSoftKeyboard())
        return this
    }

    fun enterPassword(password: String): RegistrationPage {
        onView(withId(R.id.etRegPassword))
            .perform(scrollTo(), replaceText(password), closeSoftKeyboard())
        return this
    }

    fun enterConfirmPassword(confirmPassword: String): RegistrationPage {
        onView(withId(R.id.etRegConfirmPassword))
            .perform(scrollTo(), replaceText(confirmPassword), closeSoftKeyboard())
        return this
    }

    fun tapRegister(): RegistrationPage {
        onView(withId(R.id.btnRegister)).perform(scrollTo(), click())
        return this
    }

    fun submitForm(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): RegistrationPage {
        enterFullName(name)
        enterEmail(email)
        enterPassword(password)
        enterConfirmPassword(confirmPassword)
        tapRegister()
        return this
    }

    fun registerValidUser(name: String, email: String, password: String): LoginPage {
        submitForm(name, email, password, password)
        return LoginPage().verifyScreenLoaded()
    }

    fun tapBackToLogin(): LoginPage {
        onView(withId(R.id.btnBackToLogin)).perform(scrollTo(), click())
        return LoginPage().verifyScreenLoaded()
    }

    fun verifyNameError(expectedMessage: String): RegistrationPage {
        TestAssertions.assertDisplayed(R.id.tvRegNameError)
        TestAssertions.assertTextEquals(R.id.tvRegNameError, expectedMessage)
        return this
    }

    fun verifyEmailError(expectedMessage: String): RegistrationPage {
        TestAssertions.assertDisplayed(R.id.tvRegEmailError)
        TestAssertions.assertTextEquals(R.id.tvRegEmailError, expectedMessage)
        return this
    }

    fun verifyPasswordError(expectedMessage: String): RegistrationPage {
        TestAssertions.assertDisplayed(R.id.tvRegPasswordError)
        TestAssertions.assertTextEquals(R.id.tvRegPasswordError, expectedMessage)
        return this
    }

    fun verifyConfirmPasswordError(expectedMessage: String): RegistrationPage {
        TestAssertions.assertDisplayed(R.id.tvRegConfirmPasswordError)
        TestAssertions.assertTextEquals(R.id.tvRegConfirmPasswordError, expectedMessage)
        return this
    }

    fun verifyFormError(expectedMessage: String): RegistrationPage {
        TestAssertions.assertDisplayed(R.id.tvRegFormError)
        TestAssertions.assertTextEquals(R.id.tvRegFormError, expectedMessage)
        return this
    }
}
