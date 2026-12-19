package com.jimin.creatorflow

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.recyclerview.widget.RecyclerView
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.android.material.chip.Chip
import com.jimin.creatorflow.databinding.ItemGrowthHeaderBinding
import com.jimin.creatorflow.ui.preview.GrowthMetric
import com.jimin.creatorflow.ui.preview.GrowthComparisonMode
import com.jimin.creatorflow.ui.preview.PreviewChannel
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith

/** UI-only filter/legend verification; uses whatever records are already present and never writes them. */
@RunWith(AndroidJUnit4::class)
class GrowthDashboardUiTest {
    private fun header(activity:MainActivity):ItemGrowthHeaderBinding {
        val list=activity.findViewById<RecyclerView>(R.id.growth_list)
        list.scrollToPosition(0)
        val holder=list.findViewHolderForAdapterPosition(0)
        assertNotNull("Growth dashboard header is not attached",holder)
        return ItemGrowthHeaderBinding.bind(requireNotNull(holder).itemView)
    }
    @Test fun channelRangeModeAndLegendControlsRemainUsable() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withId(R.id.growthInsightsFragment)).perform(androidx.test.espresso.action.ViewActions.click())
            scenario.onActivity { activity ->
                val h=header(activity)
                val modeGroup=h.comparisonFilters
                (0 until modeGroup.childCount).map { modeGroup.getChildAt(it) as Chip }
                    .first { it.tag==GrowthComparisonMode.RATE }.performClick()
                val rangeGroup=h.periodFilters
                (0 until rangeGroup.childCount).map { rangeGroup.getChildAt(it) as Chip }
                    .first { it.text==activity.getString(R.string.days_30) }.performClick()
                val group=h.channelFilters
                (0 until group.childCount).map { group.getChildAt(it) as Chip }
                    .first { it.tag==PreviewChannel.INSTAGRAM }.performClick()
            }
            scenario.onActivity { activity ->
                val group=header(activity).metricFilters
                assertTrue((0 until group.childCount).map { group.getChildAt(it) as Chip }
                    .any { it.tag==GrowthMetric.VIEWS && it.isChecked })
            }
            scenario.onActivity { activity ->
                val h=header(activity)
                val modeGroup=h.comparisonFilters
                (0 until modeGroup.childCount).map { modeGroup.getChildAt(it) as Chip }
                    .first { it.tag==GrowthComparisonMode.ACTUAL }.performClick()
                val rangeGroup=h.periodFilters
                (0 until rangeGroup.childCount).map { rangeGroup.getChildAt(it) as Chip }
                    .first { it.text==activity.getString(R.string.days_7) }.performClick()
            }
            scenario.onActivity { activity ->
                val h=header(activity)
                val chart=h.comparisonChart
                assertNotEquals("A populated chart or the compact empty state must be shown", chart.isShown, h.chartEmpty.isShown)
                val group=h.chartLegend
                val chip=(0 until group.childCount).map { group.getChildAt(it) as Chip }
                    .first { it.tag==PreviewChannel.INSTAGRAM }
                val wasChecked=chip.isChecked
                chip.performClick()
                assertEquals(!wasChecked,chip.isChecked)
            }
        }
    }
}
