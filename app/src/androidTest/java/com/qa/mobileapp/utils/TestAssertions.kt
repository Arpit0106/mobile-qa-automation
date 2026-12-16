package com.qa.mobileapp.utils

import android.text.InputType
import android.view.View
import android.widget.EditText
import androidx.annotation.IdRes
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isChecked
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isEnabled
import androidx.test.espresso.matcher.ViewMatchers.isNotChecked
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import org.hamcrest.Description
import org.hamcrest.Matcher
import org.hamcrest.Matchers.containsString
import org.hamcrest.TypeSafeMatcher

/**
 * Reusable Espresso assertion helpers that keep Page Objects and Test Classes
 * concise, readable, and consistent across all suites.
 */
object TestAssertions {

    fun assertDisplayed(@IdRes viewId: Int) {
        onView(withId(viewId)).check(matches(isDisplayed()))
    }

    fun assertEnabled(@IdRes viewId: Int) {
        onView(withId(viewId)).check(matches(isEnabled()))
    }

    fun assertTextEquals(@IdRes viewId: Int, expectedText: String) {
        onView(withId(viewId)).check(matches(withText(expectedText)))
    }

    fun assertTextContains(@IdRes viewId: Int, expectedSubstring: String) {
        onView(withId(viewId)).check(matches(withText(containsString(expectedSubstring))))
    }

    fun assertChecked(@IdRes viewId: Int, shouldBeChecked: Boolean) {
        val matcher = if (shouldBeChecked) isChecked() else isNotChecked()
        onView(withId(viewId)).check(matches(matcher))
    }

    fun assertTextVisible(text: String) {
        onView(withText(text)).check(matches(isDisplayed()))
    }

    fun assertViewDoesNotExist(@IdRes viewId: Int) {
        onView(withId(viewId)).check(doesNotExist())
    }

    fun assertPasswordMasked(@IdRes editTextId: Int) {
        onView(withId(editTextId)).check(matches(isPasswordInputType()))
    }

    /**
     * Custom Hamcrest matcher verifying that an [EditText] uses an Android
     * password inputType variation (masked characters rather than plaintext).
     */
    private fun isPasswordInputType(): Matcher<View> = object : TypeSafeMatcher<View>() {
        override fun describeTo(description: Description) {
            description.appendText("EditText with masked password inputType")
        }

        override fun matchesSafely(view: View): Boolean {
            if (view !is EditText) return false
            val variation = view.inputType and InputType.TYPE_MASK_VARIATION
            val inputClass = view.inputType and InputType.TYPE_MASK_CLASS
            return (inputClass == InputType.TYPE_CLASS_TEXT &&
                (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)) ||
                (inputClass == InputType.TYPE_CLASS_NUMBER &&
                    variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)
        }
    }
}
