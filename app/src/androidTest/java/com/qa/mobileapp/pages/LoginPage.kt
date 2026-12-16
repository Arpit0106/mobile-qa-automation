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
 * Page Object representing [com.qa.mobileapp.LoginActivity].
 * Encapsulates login screen locators, interactions, and screen-level assertions.
 */
class LoginPage {

    fun verifyScreenLoaded(): LoginPage {
        TestAssertions.assertDisplayed(R.id.tvLoginTitle)
        TestAssertions.assertDisplayed(R.id.etLoginEmail)
        TestAssertions.assertDisplayed(R.id.etLoginPassword)
        TestAssertions.assertDisplayed(R.id.btnLogin)
        TestAssertions.assertDisplayed(R.id.btnGoToRegister)
        return this
    }

    fun enterEmail(email: String): LoginPage {
        onView(withId(R.id.etLoginEmail))
            .perform(scrollTo(), replaceText(email), closeSoftKeyboard())
        return this
    }

    fun enterPassword(password: String): LoginPage {
        onView(withId(R.id.etLoginPassword))
            .perform(scrollTo(), replaceText(password), closeSoftKeyboard())
        return this
    }

    fun tapLogin(): LoginPage {
        onView(withId(R.id.btnLogin)).perform(scrollTo(), click())
        return this
    }

    fun loginAs(email: String, password: String): HomePage {
        enterEmail(email)
        enterPassword(password)
        tapLogin()
        return HomePage().verifyDashboardLoaded()
    }

    fun attemptInvalidLogin(email: String, password: String): LoginPage {
        enterEmail(email)
        enterPassword(password)
        tapLogin()
        return this
    }

    fun tapCreateAccount(): RegistrationPage {
        onView(withId(R.id.btnGoToRegister)).perform(scrollTo(), click())
        return RegistrationPage().verifyScreenLoaded()
    }

    fun verifyPasswordMasked(): LoginPage {
        TestAssertions.assertPasswordMasked(R.id.etLoginPassword)
        return this
    }

    fun verifyEmailError(expectedMessage: String): LoginPage {
        TestAssertions.assertDisplayed(R.id.tvLoginEmailError)
        TestAssertions.assertTextEquals(R.id.tvLoginEmailError, expectedMessage)
        return this
    }

    fun verifyPasswordError(expectedMessage: String): LoginPage {
        TestAssertions.assertDisplayed(R.id.tvLoginPasswordError)
        TestAssertions.assertTextEquals(R.id.tvLoginPasswordError, expectedMessage)
        return this
    }

    fun verifyAuthError(expectedMessage: String): LoginPage {
        TestAssertions.assertDisplayed(R.id.tvLoginError)
        TestAssertions.assertTextEquals(R.id.tvLoginError, expectedMessage)
        return this
    }

    fun verifyRegistrationSuccessBanner(expectedMessage: String): LoginPage {
        TestAssertions.assertDisplayed(R.id.tvLoginSuccessBanner)
        TestAssertions.assertTextEquals(R.id.tvLoginSuccessBanner, expectedMessage)
        return this
    }
}
