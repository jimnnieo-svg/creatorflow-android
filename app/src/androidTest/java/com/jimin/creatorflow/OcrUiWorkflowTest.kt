package com.jimin.creatorflow

import android.content.Intent
import android.net.Uri
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.*
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.assertTrue

/** UI runtime tests compile in cloud; no fixture recognition result is injected into product paths. */
@RunWith(AndroidJUnit4::class)
class OcrUiWorkflowTest {
    private val app get()=ApplicationProvider.getApplicationContext<CreatorFlowApp>()
    @Test fun primaryOcrActionOpensEmptyReviewWithoutInventedResults() {
        runBlocking { app.graph.awaitReady() }
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.growthInsightsFragment)).perform(click())
            // Use Espresso's real coordinate/input dispatch so FragmentManager transactions
            // and the resulting DialogFragment window are observed by the test idler.
            onView(withId(R.id.open_ocr)).perform(click())
            onView(withId(R.id.ocr_status)).check(matches(withText(R.string.ocr_empty)))
            onView(withId(R.id.save_ocr)).check(matches(isNotEnabled()))
            onView(withId(R.id.manual_fallback)).check(matches(isEnabled()))
            onView(withId(R.id.close_ocr)).perform(click())
        }
    }
    @Test fun emptyOcrDialogSurvivesActivityRecreation() {
        runBlocking { app.graph.awaitReady() }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withId(R.id.growthInsightsFragment)).perform(click());onView(withId(R.id.open_ocr)).perform(click())
            scenario.recreate();onView(withId(R.id.ocr_status)).check(matches(withText(R.string.ocr_empty)))
            onView(withId(R.id.close_ocr)).perform(click())
        }
    }
    @Test fun fileSchemeShareDoesNotOpenAnImportOrReadPrivateFiles() {
        val intent=Intent(app,MainActivity::class.java).setAction(Intent.ACTION_SEND).setType("image/png")
            .putExtra(Intent.EXTRA_STREAM,Uri.parse("file:///synthetic-nonexistent.png"))
        assertTrue(incomingImageUris(intent,app.packageName).isEmpty())
    }
}
