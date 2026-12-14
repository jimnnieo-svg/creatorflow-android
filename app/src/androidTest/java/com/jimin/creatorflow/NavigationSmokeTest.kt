package com.jimin.creatorflow

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationSmokeTest {
    @Test fun fiveDestinationsAndBackNavigation() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.heading)).check(matches(withText(R.string.home_heading)))
            onView(withId(R.id.navigation_action)).perform(click())
            onView(withId(R.id.heading)).check(matches(withText(R.string.add_heading)))
            onView(withId(R.id.bottom_navigation)).check(matches(withEffectiveVisibility(Visibility.GONE)))
            pressBack()
            onView(withId(R.id.heading)).check(matches(withText(R.string.home_heading)))
            onView(withId(R.id.bottom_navigation)).check(matches(isDisplayed()))
            onView(withId(R.id.contentListFragment)).perform(click())
            onView(withId(R.id.heading)).check(matches(withText(R.string.list_heading)))
            onView(withId(R.id.navigation_action)).perform(click())
            onView(withId(R.id.heading)).check(matches(withText(R.string.detail_heading)))
            onView(withId(R.id.bottom_navigation)).check(matches(withEffectiveVisibility(Visibility.GONE)))
            pressBack()
            onView(withId(R.id.heading)).check(matches(withText(R.string.list_heading)))
            onView(withId(R.id.channelSettingsFragment)).perform(click())
            onView(withId(R.id.heading)).check(matches(withText(R.string.settings_heading)))
            it.recreate()
            onView(withId(R.id.heading)).check(matches(withText(R.string.settings_heading)))
        }
    }
}
