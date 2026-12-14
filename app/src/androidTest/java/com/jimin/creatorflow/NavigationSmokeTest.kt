package com.jimin.creatorflow

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.*
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.coroutines.runBlocking
import java.util.UUID
import com.jimin.creatorflow.ui.preview.*

@RunWith(AndroidJUnit4::class)
class NavigationSmokeTest {
    private fun awaitStore() = runBlocking {
        val app=androidx.test.core.app.ApplicationProvider.getApplicationContext<CreatorFlowApp>()
        app.graph.ready.await()
    }
    @Test fun sixDestinationsAndBackNavigation() {
        awaitStore()
        val app=androidx.test.core.app.ApplicationProvider.getApplicationContext<CreatorFlowApp>()
        val id=runBlocking { app.graph.repository.save(null,EditorDraft(channel=PreviewChannel.BLOG,type=PreviewType.BLOG_POST,title="QA-"+UUID.randomUUID(),description="테스트 본문")) }
        try { ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withId(R.id.toolbar_add)).perform(click())
            onView(withId(R.id.bottom_navigation)).check(matches(withEffectiveVisibility(Visibility.GONE)))
            androidx.test.espresso.Espresso.pressBack()
            onView(withId(R.id.contentListFragment)).perform(click())
            scenario.onActivity { activity ->
                val host=activity.supportFragmentManager.findFragmentById(R.id.nav_host) as androidx.navigation.fragment.NavHostFragment
                host.navController.navigate(R.id.action_list_to_detail,androidx.core.os.bundleOf("contentId" to id))
            }
            onView(withId(R.id.bottom_navigation)).check(matches(withEffectiveVisibility(Visibility.GONE)))
            androidx.test.espresso.Espresso.pressBack();onView(withId(R.id.growthInsightsFragment)).perform(click())
            onView(withId(R.id.toolbar)).check(matches(hasDescendant(withText(R.string.growth_title))))
            onView(withId(R.id.channelSettingsFragment)).perform(click());scenario.recreate()
            onView(withId(R.id.toolbar)).check(matches(hasDescendant(withText(R.string.settings_title))))
        } } finally { runBlocking { app.graph.repository.remove(id) } }
    }
    @Test fun blankTitleKeepsEditorOpenAndShowsError() {
        awaitStore()
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.toolbar_add)).perform(click())
            onView(withId(R.id.save)).perform(scrollTo(),click())
            onView(withText(R.string.title_error)).check(matches(isDisplayed()))
            onView(withId(R.id.bottom_navigation)).check(matches(withEffectiveVisibility(Visibility.GONE)))
        }
    }
    @Test fun notificationColdStartWithDeletedIdShowsSafeMissingState() {
        awaitStore()
        val context=androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val intent=android.content.Intent(context,MainActivity::class.java).putExtra("contentId",Long.MAX_VALUE)
        ActivityScenario.launch<MainActivity>(intent).use {
            onView(withText(R.string.missing_title)).check(matches(isDisplayed()))
            onView(withId(R.id.state_action)).perform(click())
            onView(withId(R.id.bottom_navigation)).check(matches(isDisplayed()))
        }
    }
}
