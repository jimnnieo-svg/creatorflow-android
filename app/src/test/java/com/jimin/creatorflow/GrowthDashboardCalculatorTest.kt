package com.jimin.creatorflow

import com.jimin.creatorflow.ocr.MeasurementKind
import com.jimin.creatorflow.ocr.Measurement
import com.jimin.creatorflow.ocr.MetricUnit
import com.jimin.creatorflow.ui.growth.GrowthDashboardCalculator
import com.jimin.creatorflow.ui.preview.*
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class GrowthDashboardCalculatorTest {
    private val today=LocalDate.of(2026,12,18)
    private fun row(channel: PreviewChannel,date: LocalDate,value: Long,updated: Long=0,
        metric: GrowthMetric=GrowthMetric.VIEWS,kind: MeasurementKind=Measurement.defaultKind(metric),
        start: LocalDate?=null,end: LocalDate?=null)=MetricRecord(
        channel=channel,date=date,metric=metric,value=value,source=MetricSource.OCR,isExample=false,
        id=updated,updatedAt=updated,kind=kind,
        unit=if(metric==GrowthMetric.WATCH_TIME) MetricUnit.DURATION_MS else MetricUnit.COUNT,
        periodStart=start?.toString(),periodEnd=end?.toString())

    @Test fun missingDatesStayMissingAndChannelsRemainIndependent() {
        val date=today.minusDays(1)
        val result=GrowthDashboardCalculator.build(listOf(
            row(PreviewChannel.YOUTUBE,date,100),row(PreviewChannel.YOUTUBE,today,120),
            row(PreviewChannel.INSTAGRAM,date,40),row(PreviewChannel.BLOG,today,70),
        ),GrowthDashboardFilter(days=7),today)
        assertEquals(listOf(date,today),result.series.first { it.channel==PreviewChannel.YOUTUBE }.points.map { it.date })
        assertFalse(result.series.first { it.channel==PreviewChannel.INSTAGRAM }.points.any { it.date==today })
        assertNull(result.totalOnSelectedDate)
        assertFalse(result.selectedValues.values.any { it==0L })
    }

    @Test fun totalExistsOnlyWhenAllThreeViewsWereRecordedOnSameDay() {
        val data=listOf(row(PreviewChannel.YOUTUBE,today,100),row(PreviewChannel.INSTAGRAM,today,50),
            row(PreviewChannel.BLOG,today,25))
        val result=GrowthDashboardCalculator.build(data,GrowthDashboardFilter(days=7),today)
        assertEquals(today,result.selectedDate)
        assertEquals(175L,result.totalOnSelectedDate)
        assertEquals(mapOf(PreviewChannel.YOUTUBE to 100L,PreviewChannel.INSTAGRAM to 50L,PreviewChannel.BLOG to 25L),result.selectedValues)
    }

    @Test fun duplicateChannelAndDateUsesLatestRevisionWithoutSumming() {
        val data=listOf(row(PreviewChannel.YOUTUBE,today,100,1),row(PreviewChannel.YOUTUBE,today,125,2))
        val result=GrowthDashboardCalculator.build(data,GrowthDashboardFilter(channel=PreviewChannel.YOUTUBE),today)
        assertEquals(1,result.series.single().points.size)
        assertEquals(125L,result.series.single().points.single().actualValue)
    }

    @Test fun growthRateUsesFirstPositiveRecordInSelectedRangeAsBaseline() {
        val first=today.minusDays(4)
        val result=GrowthDashboardCalculator.build(listOf(row(PreviewChannel.YOUTUBE,first,200),row(PreviewChannel.YOUTUBE,today,250)),
            GrowthDashboardFilter(channel=PreviewChannel.YOUTUBE,comparison=GrowthComparisonMode.RATE),today)
        val series=result.series.single()
        assertEquals(first,series.baselineDate)
        assertEquals(200L,series.baselineValue)
        assertEquals(25.0,series.points.last().value,0.0001)
    }

    @Test fun absentOrZeroBaselineDoesNotInventRate() {
        val result=GrowthDashboardCalculator.build(listOf(
            row(PreviewChannel.YOUTUBE,today.minusDays(2),0),row(PreviewChannel.YOUTUBE,today,150)),
            GrowthDashboardFilter(channel=PreviewChannel.YOUTUBE,comparison=GrowthComparisonMode.RATE),today)
        assertTrue(result.series.single().points.isEmpty())
    }

    @Test fun dateAndRangeFiltersExcludeRowsOutsideTheSelectedPeriod() {
        val result=GrowthDashboardCalculator.build(listOf(
            row(PreviewChannel.YOUTUBE,today.minusDays(31),10),row(PreviewChannel.YOUTUBE,today.minusDays(10),20),
            row(PreviewChannel.YOUTUBE,today,30)),
            GrowthDashboardFilter(channel=PreviewChannel.YOUTUBE,days=7),today)
        assertEquals(listOf(today),result.series.single().points.map { it.date })
        val custom=GrowthDashboardCalculator.build(listOf(
            row(PreviewChannel.YOUTUBE,today.minusDays(10),20),row(PreviewChannel.YOUTUBE,today,30)),
            GrowthDashboardFilter(channel=PreviewChannel.YOUTUBE,customStart=today.minusDays(11),customEnd=today.minusDays(1)),today)
        assertEquals(listOf(today.minusDays(10)),custom.series.single().points.map { it.date })
    }

    @Test fun periodTotalWindowIsFilteredAndAvailableWindowIsListed() {
        val date=today.minusDays(1)
        val data=listOf(
            row(PreviewChannel.YOUTUBE,date,30,1,kind=MeasurementKind.PERIOD_TOTAL,start=date.minusDays(6),end=date),
            row(PreviewChannel.YOUTUBE,date,50,2,kind=MeasurementKind.PERIOD_TOTAL,start=date.minusDays(29),end=date))
        val filter=GrowthDashboardFilter(channel=PreviewChannel.YOUTUBE,kind=MeasurementKind.PERIOD_TOTAL,windowDays=7)
        assertEquals(listOf(7,30),GrowthDashboardCalculator.availableWindows(data,filter))
        assertEquals(30L,GrowthDashboardCalculator.build(data,filter,today).series.single().points.single().actualValue)
    }

    @Test fun metricsAreRestrictedToTheirChannelAndNoMixedMetricTotal() {
        assertEquals(listOf(GrowthMetric.VIEWS),GrowthDashboardCalculator.availableMetrics(null))
        assertEquals(listOf(GrowthMetric.VIEWS,GrowthMetric.SUBSCRIBERS,GrowthMetric.WATCH_TIME),
            GrowthDashboardCalculator.availableMetrics(PreviewChannel.YOUTUBE))
        assertFalse(GrowthDashboardCalculator.availableMetrics(PreviewChannel.BLOG).contains(GrowthMetric.FOLLOWERS))
        val records=listOf(row(PreviewChannel.YOUTUBE,today,25,metric=GrowthMetric.SUBSCRIBERS),
            row(PreviewChannel.INSTAGRAM,today,50,metric=GrowthMetric.FOLLOWERS),
            row(PreviewChannel.BLOG,today,70,metric=GrowthMetric.NEIGHBORS))
        val result=GrowthDashboardCalculator.build(records,GrowthDashboardFilter(),today)
        assertNull(result.totalOnSelectedDate)
    }

    @Test fun kindAndUnitRemainDistinctAndPeriodDaysAreInclusive() {
        val date=today
        val data=listOf(
            row(PreviewChannel.YOUTUBE,date,100,kind=MeasurementKind.CUMULATIVE_SNAPSHOT),
            row(PreviewChannel.YOUTUBE,date,40,kind=MeasurementKind.PERIOD_TOTAL,start=date.minusDays(6),end=date))
        assertEquals(7,Measurement.days(data.last().periodStart,data.last().periodEnd))
        val result=GrowthDashboardCalculator.build(data,
            GrowthDashboardFilter(channel=PreviewChannel.YOUTUBE,kind=MeasurementKind.PERIOD_TOTAL,windowDays=7),today)
        assertEquals(40L,result.series.single().points.single().actualValue)
    }
}
