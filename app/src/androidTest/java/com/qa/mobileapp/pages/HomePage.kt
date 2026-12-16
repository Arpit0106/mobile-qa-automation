package com.qa.mobileapp.pages

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.matcher.ViewMatchers.withId
import com.qa.mobileapp.R
import com.qa.mobileapp.utils.TestAssertions

/**
 * Page Object representing [com.qa.mobileapp.HomeActivity].
 */
class HomePage {

    fun verifyDashboardLoaded(): HomePage {
        TestAssertions.assertDisplayed(R.id.tvHomeTitle)
        TestAssertions.assertDisplayed(R.id.cardUserSummary)
        TestAssertions.assertDisplayed(R.id.tvWelcomeUser)
        return this
    }

    fun verifyAllUiElementsVisible(): HomePage {
        verifyDashboardLoaded()
        TestAssertions.assertDisplayed(R.id.tvHomeUserEmail)
        TestAssertions.assertDisplayed(R.id.tvQuickStats)
        TestAssertions.assertDisplayed(R.id.btnOpenProfile)
        TestAssertions.assertDisplayed(R.id.btnOpenSettings)
        TestAssertions.assertDisplayed(R.id.btnLogout)
        return this
    }

    fun verifyUserGreeting(expectedName: String, expectedEmail: String): HomePage {
        TestAssertions.assertTextEquals(R.id.tvWelcomeUser, "Welcome, $expectedName")
        TestAssertions.assertTextEquals(R.id.tvHomeUserEmail, expectedEmail)
        return this
    }

    fun openProfile(): ProfilePage {
        onView(withId(R.id.btnOpenProfile)).perform(scrollTo(), click())
        return ProfilePage().verifyProfileScreenLoaded()
    }

    fun openSettings(): SettingsPage {
        onView(withId(R.id.btnOpenSettings)).perform(scrollTo(), click())
        return SettingsPage().verifySettingsScreenLoaded()
    }

    fun tapLogout(): LoginPage {
        onView(withId(R.id.btnLogout)).perform(scrollTo(), click())
        return LoginPage().verifyScreenLoaded()
    }
}
