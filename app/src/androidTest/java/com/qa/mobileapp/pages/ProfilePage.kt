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
 * Page Object representing [com.qa.mobileapp.ProfileActivity].
 */
class ProfilePage {

    fun verifyProfileScreenLoaded(): ProfilePage {
        TestAssertions.assertDisplayed(R.id.tvProfileTitle)
        TestAssertions.assertDisplayed(R.id.tvProfileEmail)
        TestAssertions.assertDisplayed(R.id.etProfileName)
        TestAssertions.assertDisplayed(R.id.etProfilePhone)
        TestAssertions.assertDisplayed(R.id.etProfileBio)
        TestAssertions.assertDisplayed(R.id.btnSaveProfile)
        return this
    }

    fun verifyDisplayedEmail(expectedEmail: String): ProfilePage {
        TestAssertions.assertTextEquals(R.id.tvProfileEmail, expectedEmail)
        return this
    }

    fun verifyProfileValues(name: String, phone: String, bio: String): ProfilePage {
        TestAssertions.assertTextEquals(R.id.etProfileName, name)
        TestAssertions.assertTextEquals(R.id.etProfilePhone, phone)
        TestAssertions.assertTextEquals(R.id.etProfileBio, bio)
        return this
    }

    fun updateProfile(name: String, phone: String, bio: String): ProfilePage {
        onView(withId(R.id.etProfileName))
            .perform(scrollTo(), replaceText(name), closeSoftKeyboard())
        onView(withId(R.id.etProfilePhone))
            .perform(scrollTo(), replaceText(phone), closeSoftKeyboard())
        onView(withId(R.id.etProfileBio))
            .perform(scrollTo(), replaceText(bio), closeSoftKeyboard())
        return this
    }

    fun tapSave(): ProfilePage {
        onView(withId(R.id.btnSaveProfile)).perform(scrollTo(), click())
        return this
    }

    fun verifySaveSuccess(expectedMessage: String): ProfilePage {
        TestAssertions.assertDisplayed(R.id.tvProfileStatus)
        TestAssertions.assertTextEquals(R.id.tvProfileStatus, expectedMessage)
        return this
    }

    fun verifyNameError(expectedMessage: String): ProfilePage {
        TestAssertions.assertDisplayed(R.id.tvProfileNameError)
        TestAssertions.assertTextEquals(R.id.tvProfileNameError, expectedMessage)
        return this
    }

    fun tapBackToDashboard(): HomePage {
        onView(withId(R.id.btnProfileBack)).perform(scrollTo(), click())
        return HomePage().verifyDashboardLoaded()
    }
}
