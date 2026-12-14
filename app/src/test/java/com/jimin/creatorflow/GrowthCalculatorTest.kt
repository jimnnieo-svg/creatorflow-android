package com.jimin.creatorflow

import com.jimin.creatorflow.ui.preview.*
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class GrowthCalculatorTest {
    private val today = LocalDate.of(2026, 12, 15)
    private val items = PreviewFixtures.examples(today)
    private val records = GrowthFixtures.records(items, today)
    @Test fun allChannelsOnlyAggregateViews() {
        assertEquals(listOf(GrowthMetric.VIEWS), GrowthMetric.forChannel(null))
        assertEquals(GrowthMetric.VIEWS, GrowthFilter(metric = GrowthMetric.FOLLOWERS).normalized().metric)
    }
    @Test fun channelMetricsRemainDistinct() {
        assertEquals(listOf(GrowthMetric.VIEWS, GrowthMetric.SUBSCRIBERS), GrowthMetric.forChannel(PreviewChannel.YOUTUBE))
        assertEquals(listOf(GrowthMetric.VIEWS, GrowthMetric.FOLLOWERS), GrowthMetric.forChannel(PreviewChannel.INSTAGRAM))
        assertEquals(listOf(GrowthMetric.VIEWS, GrowthMetric.NEIGHBORS), GrowthMetric.forChannel(PreviewChannel.BLOG))
    }
    @Test fun periodFiltersProduceExactlySevenOrThirtyDailySnapshots() {
        assertEquals(7, GrowthCalculator.points(records, GrowthFilter(), today).size)
        assertEquals(30, GrowthCalculator.points(records, GrowthFilter(days = 30), today).size)
        assertEquals(today.minusDays(6), GrowthCalculator.points(records, GrowthFilter(), today).first().date)
    }
    @Test fun latestViewsMatchSharedContentSourceAcrossScreens() {
        assertEquals(items.sumOf { it.views }, GrowthCalculator.summary(records, GrowthFilter(), today).latest)
        PreviewChannel.entries.forEach { channel ->
            assertEquals(items.filter { it.channel == channel }.sumOf { it.views },
                GrowthCalculator.summary(records, GrowthFilter(channel), today).latest)
        }
    }
    @Test fun emptyRecordsDoNotInventPerformanceOrGrowth() {
        val summary = GrowthCalculator.summary(emptyList(), GrowthFilter(), today)
        assertNull(summary.latest); assertNull(summary.change); assertNull(summary.percent)
        assertTrue(GrowthCalculator.points(emptyList(), GrowthFilter(), today).isEmpty())
    }
    @Test fun cumulativeSnapshotsUsePriorBoundaryForChange() {
        val data = listOf(
            MetricRecord(PreviewChannel.YOUTUBE, today.minusDays(7), GrowthMetric.VIEWS, 100),
            MetricRecord(PreviewChannel.YOUTUBE, today, GrowthMetric.VIEWS, 125),
        )
        val summary = GrowthCalculator.summary(data, GrowthFilter(PreviewChannel.YOUTUBE), today)
        assertEquals(125L, summary.latest)
        assertEquals(25L, summary.change)
        assertEquals(25.0, summary.percent!!, 0.001)
    }
    @Test fun zeroBaselineHasNoFabricatedPercentage() {
        val data = listOf(
            MetricRecord(PreviewChannel.YOUTUBE, today.minusDays(7), GrowthMetric.VIEWS, 0),
            MetricRecord(PreviewChannel.YOUTUBE, today, GrowthMetric.VIEWS, 125),
        )
        assertNull(GrowthCalculator.summary(data, GrowthFilter(PreviewChannel.YOUTUBE), today).percent)
    }
    @Test fun missingChannelsOrDaysAreNotFilledWithZeros() {
        val data = records.filterNot { it.channel == PreviewChannel.BLOG && it.date == today }
        assertFalse(GrowthCalculator.points(data, GrowthFilter(), today).any { it.date == today })
        assertNull(GrowthCalculator.summary(data, GrowthFilter(), today).change)
    }
    @Test fun duplicateSnapshotsAreNotDoubleCounted() {
        val row = records.first { it.channel == PreviewChannel.YOUTUBE && it.metric == GrowthMetric.VIEWS && it.date == today }
        assertFalse(GrowthCalculator.points(records + row, GrowthFilter(PreviewChannel.YOUTUBE), today).any { it.date == today })
    }
    @Test fun previewDoesNotClaimOcrRecords() {
        assertTrue(records.all { it.source == MetricSource.MANUAL && it.isExample })
    }
}
