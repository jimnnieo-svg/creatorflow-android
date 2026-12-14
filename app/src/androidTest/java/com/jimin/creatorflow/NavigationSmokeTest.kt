package com.jimin.creatorflow

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationSmokeTest {
    private fun reveal() = object : androidx.test.espresso.ViewAction {
        override fun getConstraints(): org.hamcrest.Matcher<android.view.View> = isAssignableFrom(android.view.View::class.java)
        override fun getDescription() = "Reveal view in its scrolling parent"
        override fun perform(controller: androidx.test.espresso.UiController, view: android.view.View) {
            view.requestRectangleOnScreen(android.graphics.Rect(0, 0, view.width, view.height), true)
            controller.loopMainThreadUntilIdle()
        }
    }

    @Test fun sixDestinationsAndBackNavigation() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withId(R.id.toolbar)).check(matches(hasDescendant(withText(R.string.app_name))))
            onView(withId(R.id.toolbar_add)).perform(reveal(), click())
            onView(withId(R.id.heading)).check(matches(withText(R.string.add_heading)))
            onView(withId(R.id.bottom_navigation)).check(matches(withEffectiveVisibility(Visibility.GONE)))
            pressBack()
            onView(withId(R.id.toolbar)).check(matches(hasDescendant(withText(R.string.app_name))))
            onView(withId(R.id.bottom_navigation)).check(matches(isDisplayed()))
            onView(withId(R.id.contentListFragment)).perform(click())
            onView(withId(R.id.toolbar)).check(matches(hasDescendant(withText(R.string.library_title))))
            scenario.onActivity { activity ->
                val host = activity.supportFragmentManager.findFragmentById(R.id.nav_host) as androidx.navigation.fragment.NavHostFragment
                host.navController.navigate(R.id.action_list_to_detail, androidx.core.os.bundleOf("contentId" to 1L))
            }
            onView(withId(R.id.heading)).check(matches(withText(
                com.jimin.creatorflow.ui.preview.PreviewFixtures.examples(java.time.LocalDate.now()).first().title
            )))
            onView(withId(R.id.bottom_navigation)).check(matches(withEffectiveVisibility(Visibility.GONE)))
            pressBack()
            onView(withId(R.id.toolbar)).check(matches(hasDescendant(withText(R.string.library_title))))
            onView(withId(R.id.growthInsightsFragment)).perform(click())
            onView(withId(R.id.toolbar)).check(matches(hasDescendant(withText(R.string.growth_title))))
            onView(withId(R.id.channelSettingsFragment)).perform(click())
            onView(withId(R.id.toolbar)).check(matches(hasDescendant(withText(R.string.settings_title))))
            scenario.recreate()
            onView(withId(R.id.toolbar)).check(matches(hasDescendant(withText(R.string.settings_title))))
        }
    }
    @Test fun blankTitleKeepsEditorOpenAndShowsError() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.toolbar_add)).perform(reveal(), click())
            onView(withId(R.id.save)).perform(scrollTo(), click())
            onView(withText(R.string.title_error)).check(matches(isDisplayed()))
            onView(withId(R.id.bottom_navigation)).check(matches(withEffectiveVisibility(Visibility.GONE)))
        }
    }
    @Test fun previewErrorStateCanRetryWithoutDatabase() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.contentListFragment)).perform(click())
            onView(withId(R.id.channelSettingsFragment)).perform(click())
            it.onActivity { activity ->
                activity.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.settings_list).scrollToPosition(4)
            }
            onView(withId(R.id.developer_preview)).perform(reveal(), click())
            onView(withText(R.string.preview_mode_error)).perform(click())
            onView(withId(R.id.contentListFragment)).perform(click())
            it.onActivity { activity ->
                activity.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.content_list).scrollToPosition(1)
            }
            onView(withId(R.id.state_action)).perform(reveal(), click())
            onView(withId(R.id.toolbar)).check(matches(hasDescendant(withText(R.string.library_title))))
        }
    }
}
