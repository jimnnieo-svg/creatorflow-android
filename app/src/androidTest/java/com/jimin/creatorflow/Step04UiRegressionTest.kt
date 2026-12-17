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
                    day.dayButton.text = context.getString(R.string.day_label_format, "일", index + 1, 12, 3)
                    input.weekDays.addView(day.root)
                }
                val width = (dp * context.resources.displayMetrics.density).toInt()
                input.root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
                input.root.layout(0, 0, width, input.root.measuredHeight)
                for (index in 0..6) {
                    val child = input.weekDays.getChildAt(index)
                    assertTrue("font=$font width=$dp index=$index", child.left >= 0 && child.right <= input.weekDays.width && child.bottom <= input.weekDays.height)
                    assertTrue(child.width >= 48 * context.resources.displayMetrics.density)
                }
            }
        } }
    }
    @Test fun statCardsHaveEqualHeightsAndAlignedValueSlots() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario -> scenario.onActivity { activity ->
            val input = ItemGrowthHeaderBinding.inflate(activity.layoutInflater)
            input.primaryLabel.text = "조회수"; input.secondaryLabel.text = "전체 채널"
            input.primaryValue.text = "9,999,999,999"; input.secondaryValue.text = "3개"
            input.primaryChange.text = "비교 기록 없음"; input.secondaryChange.text = "서로 다른 지표를 합산하지 않습니다"
            val width = (412 * activity.resources.displayMetrics.density).toInt()
            input.root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
            input.root.layout(0, 0, width, input.root.measuredHeight)
            assertEquals((input.primaryValue.parent as View).height, (input.secondaryValue.parent as View).height)
            assertEquals(input.primaryValue.top, input.secondaryValue.top)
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
