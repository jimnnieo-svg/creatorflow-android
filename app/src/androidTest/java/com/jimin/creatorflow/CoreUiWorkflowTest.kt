package com.jimin.creatorflow

import android.graphics.Rect
import android.view.View
import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.recyclerview.widget.RecyclerView
import com.jimin.creatorflow.ui.preview.*
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.flow.first
import org.hamcrest.Matchers.allOf
import org.hamcrest.Description
import org.hamcrest.TypeSafeMatcher
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.util.UUID

/** Real UI/Room integration, intentionally NOT RUN on the device-less cloud. Only synthetic owned records are cleaned. */
@RunWith(AndroidJUnit4::class)
class CoreUiWorkflowTest {
    private val app get() = ApplicationProvider.getApplicationContext<CreatorFlowApp>()
    private fun windowFocusedView() = object : TypeSafeMatcher<View>() {
        override fun describeTo(description: Description) { description.appendText("view has window focus") }
        override fun matchesSafely(view: View) = view.hasWindowFocus()
    }
    private fun waitEnabled(scenario:ActivityScenario<MainActivity>, id:Int) {
        val deadline=SystemClock.uptimeMillis()+5000
        while(SystemClock.uptimeMillis()<deadline) {
            var ready=false
            scenario.onActivity { ready=it.findViewById<View>(id)?.isEnabled==true }
            if(ready)return
            SystemClock.sleep(25)
        }
        fail("View did not become enabled")
    }
    private fun reveal()=object:androidx.test.espresso.ViewAction {
        override fun getConstraints():org.hamcrest.Matcher<View> = isAssignableFrom(View::class.java)
        override fun getDescription()="Reveal item in parent scrolling container"
        override fun perform(controller:androidx.test.espresso.UiController,view:View) {
            view.requestRectangleOnScreen(Rect(0,0,view.width,view.height),true);controller.loopMainThreadUntilIdle()
        }
    }
    @Test fun registerEditChecklistAndDeleteThroughActualScreens() {
        runBlocking { app.graph.ready.await() }
        val title="UI-"+UUID.randomUUID();var id:Long?=null
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                onView(withId(R.id.toolbar_add)).perform(click());waitEnabled(scenario,R.id.save)
                onView(withId(R.id.title_input)).perform(replaceText(title),closeSoftKeyboard())
                onView(withId(R.id.reminder_switch)).perform(scrollTo(),object:androidx.test.espresso.ViewAction {
                    override fun getConstraints()=isAssignableFrom(android.widget.CompoundButton::class.java)
                    override fun getDescription()="Disable this test content's reminder without touching global preferences"
                    override fun perform(controller:androidx.test.espresso.UiController,view:View) { (view as android.widget.CompoundButton).isChecked=false }
                })
                onView(withId(R.id.save)).perform(scrollTo(),click())
                id=runBlocking { withTimeout(5000) { app.graph.repository.contents.first { rows -> rows.any { it.title==title } }.single { it.title==title }.id } }
                // The successful-save Snackbar overlays the bottom navigation until it closes.
                // Wait for its actual dismissal before tapping the next destination.
                val snackbarDeadline = SystemClock.uptimeMillis() + 5000
                var snackbarVisible = true
                while (SystemClock.uptimeMillis() < snackbarDeadline) {
                    scenario.onActivity { activity ->
                        snackbarVisible = activity.findViewById<View>(com.google.android.material.R.id.snackbar_text)?.isShown == true
                    }
                    if (!snackbarVisible) break
                    SystemClock.sleep(50)
                }
                assertFalse("Save confirmation Snackbar did not dismiss", snackbarVisible)
                onView(withId(R.id.contentListFragment)).perform(click())
                onView(allOf(withId(R.id.search),windowFocusedView())).perform(replaceText(title),closeSoftKeyboard())
                onView(allOf(withId(R.id.content_title),withText(title))).perform(click())
                scenario.onActivity { it.findViewById<RecyclerView>(R.id.detail_list).scrollToPosition(1) }
                onView(withText("아이디어 정리")).perform(reveal(),click())
                runBlocking { withTimeout(5000) { app.graph.repository.contents.first { rows -> rows.any { it.id==id && it.completedCount==1 } } } }
                scenario.onActivity { val list=it.findViewById<RecyclerView>(R.id.detail_list);list.scrollToPosition(list.adapter!!.itemCount-1) }
                onView(withId(R.id.edit)).perform(reveal(),click());waitEnabled(scenario,R.id.save)
                onView(withId(R.id.title_input)).perform(replaceText(title+"-수정"),closeSoftKeyboard())
                onView(withId(R.id.save)).perform(scrollTo(),click())
                runBlocking { withTimeout(5000) { app.graph.repository.contents.first { rows -> rows.any { it.id==id && it.title==title+"-수정" } } } }
                scenario.onActivity { val list=it.findViewById<RecyclerView>(R.id.detail_list);list.scrollToPosition(list.adapter!!.itemCount-1) }
                onView(withId(R.id.delete)).perform(reveal(),click());onView(withText(R.string.delete_content)).perform(click())
                runBlocking { withTimeout(5000) { app.graph.repository.contents.first { rows -> rows.none { it.id==id } } } }
                assertNull(runBlocking { app.graph.repository.get(id!!) })
            }
        } finally { id?.let { runBlocking { app.graph.repository.remove(it) } } }
    }
    @Test fun mediaReminderControlsRetainDraftAcrossRecreation() {
        runBlocking { app.graph.ready.await() }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withId(R.id.toolbar_add)).perform(click());waitEnabled(scenario,R.id.save)
            onView(withId(R.id.add_video)).check(matches(isEnabled()))
            onView(withId(R.id.add_photos)).check(matches(isEnabled()))
            onView(withId(R.id.title_input)).perform(replaceText("회전 전 작성"),closeSoftKeyboard())
            onView(withId(R.id.reminder_switch)).perform(scrollTo(),object:androidx.test.espresso.ViewAction {
                    override fun getConstraints()=isAssignableFrom(android.widget.CompoundButton::class.java)
                    override fun getDescription()="Disable this test content's reminder without touching global preferences"
                    override fun perform(controller:androidx.test.espresso.UiController,view:View) { (view as android.widget.CompoundButton).isChecked=false }
                })
            scenario.recreate();waitEnabled(scenario,R.id.save)
            onView(withId(R.id.title_input)).check(matches(withText("회전 전 작성")))
            onView(withId(R.id.reminder_switch)).check(matches(isNotChecked()))
        }
    }
    @Test fun manualMetricEntryUpdatesRealRoomData() {
        runBlocking { app.graph.ready.await() }
        val channel=PreviewChannel.YOUTUBE;val date=LocalDate.now().minusYears(10)
        // Never overwrite a pre-existing user record at the same key.
        val existing=runBlocking { app.graph.repository.metrics.first().any { it.channel==channel && it.date==date && it.metric==GrowthMetric.VIEWS } }
        org.junit.Assume.assumeFalse(existing)
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                onView(withId(R.id.growthInsightsFragment)).perform(click())
                scenario.onActivity { it.findViewById<RecyclerView>(R.id.growth_list).scrollToPosition(0) }
                onView(withId(R.id.add_metric)).perform(reveal(),click())
                onView(withId(R.id.metric_date)).perform(click())
                onView(withId(com.google.android.material.R.id.mtrl_picker_header_toggle)).perform(click())
                onView(allOf(isAssignableFrom(android.widget.EditText::class.java), isDescendantOfA(withId(com.google.android.material.R.id.mtrl_picker_text_input_date)))).perform(replaceText(
                java.time.format.DateTimeFormatter.ofPattern("yyyy. M. d.",java.util.Locale.getDefault()).format(date)),closeSoftKeyboard())
                onView(withId(com.google.android.material.R.id.confirm_button)).perform(click())
                onView(withId(R.id.metric_value)).perform(replaceText("123"),closeSoftKeyboard())
                onView(withText(R.string.save_content)).perform(click())
                val rows=runBlocking { withTimeout(5000) { app.graph.repository.metrics.first { rows -> rows.any { it.channel==channel && it.date==date && it.value==123L } } } }
                assertTrue(rows.any { it.channel==channel && it.date==date && it.source==MetricSource.MANUAL && !it.isExample })
            }
        } finally {
            runBlocking { app.graph.repository.metrics.first().find { it.channel==channel && it.date==date && it.metric==GrowthMetric.VIEWS }?.let { app.graph.repository.deleteMetric(it) } }
        }
    }

    @Test fun metricDraftSurvivesActivityRecreationWithoutWriting() {
        runBlocking { app.graph.ready.await() }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withId(R.id.growthInsightsFragment)).perform(click())
            scenario.onActivity { it.findViewById<RecyclerView>(R.id.growth_list).scrollToPosition(0) }
            onView(withId(R.id.add_metric)).perform(reveal(),click())
            onView(withId(R.id.metric_value)).perform(replaceText("98765"),closeSoftKeyboard())
            scenario.recreate()
            var restoredValue: String? = null
            scenario.onActivity { activity ->
                val navHost = activity.supportFragmentManager.findFragmentById(R.id.nav_host) as androidx.navigation.fragment.NavHostFragment
                val editor = navHost.childFragmentManager.findFragmentByTag("metric-editor") as? androidx.fragment.app.DialogFragment
                assertNotNull("Metric editor dialog was not restored",editor?.dialog)
                val field = editor?.dialog?.findViewById<android.widget.EditText>(R.id.metric_value)
                assertNotNull("Metric editor value view was not restored",field)
                restoredValue = field?.text?.toString()
            }
            assertEquals("98765",restoredValue)
        }
    }
}
