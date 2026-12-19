package com.jimin.creatorflow

import android.content.res.Configuration
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.view.ContextThemeWrapper
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jimin.creatorflow.databinding.ItemGrowthHeaderBinding
import com.jimin.creatorflow.databinding.ItemHomeHeaderBinding
import com.jimin.creatorflow.databinding.ItemWeekDayBinding
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Android measurement/Insets regressions. APK compilation alone does not execute these assertions. */
@RunWith(AndroidJUnit4::class)
class Step04UiRegressionTest {
    @Test fun sevenCalendarDaysRemainVisibleAtNarrowWidthsAndLargeFonts() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario -> scenario.onActivity { activity ->
            for (font in listOf(1f, 1.3f, 2f)) for (dp in listOf(320, 360, 412)) {
                val config = Configuration(activity.resources.configuration).apply { fontScale = font }
                val context = ContextThemeWrapper(activity.createConfigurationContext(config), R.style.Theme_CreatorFlow)
                val input = ItemHomeHeaderBinding.inflate(LayoutInflater.from(context))
                repeat(7) { index ->
                    val day = ItemWeekDayBinding.inflate(LayoutInflater.from(context), input.weekDays, false)
                    day.dayWeekday.text = "일"
                    day.dayNumber.text = (index + 1).toString()
                    input.weekDays.addView(day.root)
                }
                val width = (dp * context.resources.displayMetrics.density).toInt()
                input.root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
                input.root.layout(0, 0, width, input.root.measuredHeight)
                for (index in 0..6) {
                    val child = input.weekDays.getChildAt(index)
                    assertTrue("font=$font width=$dp index=$index", child.left >= 0 && child.right <= input.weekDays.width && child.bottom <= input.weekDays.height)
                    assertTrue(child.width >= 48 * context.resources.displayMetrics.density)
                    assertTrue(child.height >= 48 * context.resources.displayMetrics.density)
                    if (dp == 412) assertEquals("Seven days must share a row at phone width", input.weekDays.getChildAt(0).top, child.top)
                }
            }
        } }
    }
    @Test fun comparisonChartAndFilterRowsFitNarrowWidthsAndLargeFonts() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario -> scenario.onActivity { activity ->
            for (font in listOf(1f, 1.3f, 2f)) for (dp in listOf(320, 360, 412)) {
                val config = Configuration(activity.resources.configuration).apply { fontScale = font }
                val context = ContextThemeWrapper(activity.createConfigurationContext(config), R.style.Theme_CreatorFlow)
                val input = ItemGrowthHeaderBinding.inflate(LayoutInflater.from(context))
                val width = (dp * context.resources.displayMetrics.density).toInt()
                input.root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
                input.root.layout(0, 0, width, input.root.measuredHeight)
                assertTrue("font=$font width=$dp", input.comparisonChart.measuredWidth > 0)
                assertTrue("font=$font width=$dp", input.comparisonChart.right <= width)
                listOf(input.channelFilters, input.periodFilters, input.metricFilters, input.comparisonFilters, input.basisFilters, input.windowFilters)
                    .forEach { assertTrue("filter outside screen font=$font width=$dp", it.left >= 0 && it.right <= width) }
            }
        } }
    }
    @Test fun systemAndKeyboardInsetsAreOwnedOnlyByRoot() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario -> scenario.onActivity { activity ->
            val root = activity.findViewById<View>(R.id.main_root)
            val synthetic = WindowInsetsCompat.Builder().setInsets(WindowInsetsCompat.Type.systemBars(), Insets.of(0,24,0,24))
                .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0,0,0,200)).setVisible(WindowInsetsCompat.Type.ime(), true).build()
            ViewCompat.dispatchApplyWindowInsets(root, synthetic)
            assertEquals(24, root.paddingTop); assertEquals(200, root.paddingBottom)
            assertEquals(0, activity.findViewById<View>(R.id.nav_host).paddingBottom)
            assertEquals(View.GONE, activity.findViewById<View>(R.id.bottom_navigation).visibility)
            ViewCompat.requestApplyInsets(root)
        } }
    }
}
