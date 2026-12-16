package com.qa.mobileapp.tests

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.qa.mobileapp.HomeActivity
import com.qa.mobileapp.ProfileActivity
import com.qa.mobileapp.base.BaseTest
import com.qa.mobileapp.pages.HomePage
import com.qa.mobileapp.pages.ProfilePage
import com.qa.mobileapp.utils.NegativeTest
import com.qa.mobileapp.utils.SmokeTest
import com.qa.mobileapp.utils.TestData
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Functional, Negative, and Persistence tests for [ProfileActivity].
 * Covers TC_PROF_01 through TC_PROF_05.
 */
@RunWith(AndroidJUnit4::class)
class ProfileTests : BaseTest() {

    @Before
    fun setUpAuthenticatedSession() {
        seedAuthenticatedSession()
    }

    @Test
    fun tcProf01_profileScreen_displaysSeededUserInformation() {
        ActivityScenario.launch<ProfileActivity>(
            buildFreshLaunchIntent(ProfileActivity::class.java)
        ).use {
            ProfilePage()
                .verifyProfileScreenLoaded()
                .verifyDisplayedEmail(TestData.VALID_EMAIL)
                .verifyProfileValues(
                    name = TestData.VALID_NAME,
                    phone = TestData.VALID_PHONE,
                    bio = TestData.VALID_BIO
                )
        }
    }

    @Test
    fun tcProf02_editProfile_allowsUpdatingNamePhoneAndBio() {
        ActivityScenario.launch<ProfileActivity>(
            buildFreshLaunchIntent(ProfileActivity::class.java)
        ).use {
            ProfilePage()
                .verifyProfileScreenLoaded()
                .updateProfile(
                    name = TestData.UPDATED_NAME,
                    phone = TestData.UPDATED_PHONE,
                    bio = TestData.UPDATED_BIO
                )
                .verifyProfileValues(
                    name = TestData.UPDATED_NAME,
                    phone = TestData.UPDATED_PHONE,
                    bio = TestData.UPDATED_BIO
                )
        }
    }

    @SmokeTest
    @Test
    fun tcProf03_saveProfileChanges_displaysSuccessConfirmation() {
        ActivityScenario.launch<ProfileActivity>(
            buildFreshLaunchIntent(ProfileActivity::class.java)
        ).use {
            ProfilePage()
                .updateProfile(
                    name = TestData.UPDATED_NAME,
                    phone = TestData.UPDATED_PHONE,
                    bio = TestData.UPDATED_BIO
                )
                .tapSave()
                .verifySaveSuccess(TestData.MSG_PROFILE_SAVED)
        }
    }

    @NegativeTest
    @Test
    fun tcProf04_emptyFullName_showsRequiredFieldError() {
        ActivityScenario.launch<ProfileActivity>(
            buildFreshLaunchIntent(ProfileActivity::class.java)
        ).use {
            ProfilePage()
                .updateProfile(
                    name = TestData.EMPTY_VALUE,
                    phone = TestData.UPDATED_PHONE,
                    bio = TestData.UPDATED_BIO
                )
                .tapSave()
                .verifyNameError(TestData.ERR_EMPTY_NAME)
        }
    }

    @Test
    fun tcProf05_savedProfileChanges_persistAcrossScreenReopen() {
        ActivityScenario.launch<HomeActivity>(
            buildFreshLaunchIntent(HomeActivity::class.java)
        ).use {
            HomePage()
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
                .openProfile()
                .verifyProfileValues(
                    name = TestData.UPDATED_NAME,
                    phone = TestData.UPDATED_PHONE,
                    bio = TestData.UPDATED_BIO
                )
        }
    }
}
