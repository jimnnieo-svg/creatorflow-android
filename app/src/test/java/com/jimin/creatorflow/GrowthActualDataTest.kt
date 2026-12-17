package com.jimin.creatorflow

import com.jimin.creatorflow.ui.preview.*
import com.jimin.creatorflow.ui.growth.ChartRules
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class GrowthActualDataTest {
    private val today=LocalDate.of(2026,12,15)
    private val filter=GrowthFilter(PreviewChannel.YOUTUBE)
    private fun record(day:LocalDate,value:Long)=MetricRecord(PreviewChannel.YOUTUBE,day,GrowthMetric.VIEWS,value,isExample=false)
    @Test fun negativeChangeIsShownAsDecline() {
        val summary=GrowthCalculator.summary(listOf(record(today.minusDays(7),100),record(today,50)),filter,today)
        assertEquals(-50L,summary.change);assertEquals(-50.0,summary.percent!!,0.001)
    }
    @Test fun maximumSupportedValueDoesNotOverflowAcrossChannels() {
        val rows=PreviewChannel.entries.map { MetricRecord(it,today,GrowthMetric.VIEWS,9999999999L,isExample=false) }
        assertEquals(29999999997L,GrowthCalculator.summary(rows,GrowthFilter(),today).latest)
    }
    @Test fun oneActualRecordHasNoInventedComparison() {
        val summary=GrowthCalculator.summary(listOf(record(today,0)),filter,today)
        assertEquals(0L,summary.latest);assertNull(summary.change);assertNull(summary.percent)
    }
    @Test fun thirtyDayFilterExcludesOlderAndFutureRecords() {
        val rows=listOf(record(today.minusDays(30),1),record(today.minusDays(29),2),record(today,3),record(today.plusDays(1),4))
        assertEquals(listOf(2L,3L),GrowthCalculator.points(rows,filter.copy(days=30),today).map { it.value })
    }
    @Test fun actualRecordsAreChronologicallySorted() {
        val points=GrowthCalculator.points(listOf(record(today,3),record(today.minusDays(2),1)),filter,today)
        assertEquals(listOf(today.minusDays(2),today),points.map { it.date })
    }
    @Test fun datePositionsReflectActualSpacing() {
        val points=listOf(ChartPoint(today.minusDays(6),0),ChartPoint(today.minusDays(5),1),ChartPoint(today,3))
        assertEquals(1f/6f,ChartRules.fraction(points,1),0.0001f)
    }
    @Test fun missingDaysBreakBothLineAndAreaSegments() {
        val points=listOf(ChartPoint(today.minusDays(3),1),ChartPoint(today.minusDays(2),2),ChartPoint(today,4))
        assertEquals(listOf(0..1,2..2),ChartRules.segments(points))
    }
    @Test fun emptyAndSinglePointAreExplicit() {
        assertTrue(ChartRules.segments(emptyList()).isEmpty())
        assertEquals(0.5f,ChartRules.fraction(listOf(ChartPoint(today,0)),0))
        assertEquals(listOf(0..0),ChartRules.segments(listOf(ChartPoint(today,0))))
    }
}
