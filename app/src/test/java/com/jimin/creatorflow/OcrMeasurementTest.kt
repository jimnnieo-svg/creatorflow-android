package com.jimin.creatorflow

import com.jimin.creatorflow.ocr.*
import com.jimin.creatorflow.ui.preview.*
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class OcrMeasurementTest {
    private val day=LocalDate.of(2020,1,30)
    private val channel=PreviewChannel.YOUTUBE
    private fun period(value: Long,start: String,end: String)=MetricRecord(channel,LocalDate.parse(end),GrowthMetric.VIEWS,value,kind=MeasurementKind.PERIOD_TOTAL,periodStart=start,periodEnd=end)
    @Test fun snapshotAndPeriodKeysNeverCollide() { assertNotEquals(Measurement.key(MeasurementKind.CUMULATIVE_SNAPSHOT,"2020-01-30"),Measurement.key(MeasurementKind.PERIOD_TOTAL,"2020-01-30","2020-01-01","2020-01-30")) }
    @Test fun samePeriodOnDifferentCaptureDatesHasSameKey() { assertEquals(Measurement.key(MeasurementKind.PERIOD_TOTAL,"2020-01-30","2020-01-01","2020-01-28"),Measurement.key(MeasurementKind.PERIOD_TOTAL,"2020-02-01","2020-01-01","2020-01-28")) }
    @Test fun periodRowsNeverEnterLegacyCumulativeGrowth() { assertTrue(GrowthCalculator.points(listOf(period(100,"2020-01-01","2020-01-28")),GrowthFilter(channel),day).isEmpty()) }
    @Test fun overlappingRollingPeriodsAreNotComparedOrSummed() {
        val rows=listOf(period(100,"2020-01-01","2020-01-28"),period(120,"2020-01-03","2020-01-30"))
        val filter=GrowthFilter(channel,kind=MeasurementKind.PERIOD_TOTAL,windowDays=28)
        assertEquals(listOf(100L,120L),GrowthCalculator.points(rows,filter,day).map { it.value });assertNull(GrowthCalculator.summary(rows,filter,day).change)
    }
    @Test fun differentMeasurementWindowsDoNotShareSeries() {
        val filter=GrowthFilter(channel,days=30,kind=MeasurementKind.PERIOD_TOTAL,windowDays=7)
        assertEquals(listOf(200L),GrowthCalculator.points(listOf(period(100,"2020-01-01","2020-01-28"),period(200,"2020-01-24","2020-01-30")),filter,day).map { it.value })
    }
    @Test fun subscribersFollowersAndNeighborsRemainSeparate() { assertFalse(GrowthMetric.FOLLOWERS.supports(channel));assertTrue(GrowthMetric.LIKES.supports(channel));assertFalse(GrowthMetric.LIKES.supports(PreviewChannel.BLOG)) }
    @Test(expected=IllegalArgumentException::class) fun negativeAbsoluteCountIsRejected() { Measurement.validate(channel,GrowthMetric.VIEWS,-1,MeasurementKind.CUMULATIVE_SNAPSHOT,MetricUnit.COUNT,"2020-01-30",null,null) }
    @Test fun negativeNetAudienceIsAllowedOnlyInExplicitPeriod() { Measurement.validate(channel,GrowthMetric.SUBSCRIBERS,-1,MeasurementKind.PERIOD_DELTA,MetricUnit.COUNT,"2020-01-30","2020-01-24","2020-01-30") }
    @Test(expected=IllegalArgumentException::class) fun timeCannotBeStoredAsCount() { Measurement.validate(channel,GrowthMetric.WATCH_TIME,3600000,MeasurementKind.PERIOD_TOTAL,MetricUnit.COUNT,"2020-01-30","2020-01-24","2020-01-30") }
    @Test(expected=IllegalArgumentException::class) fun unknownSemanticsCannotBePersisted() { Measurement.key(MeasurementKind.UNKNOWN,"2020-01-30") }
    @Test(expected=IllegalArgumentException::class) fun missingChannelConfirmationBlocksCandidateSave() { OcrCandidate("id","hash",channel,GrowthMetric.VIEWS,ParsedNumber(1,MetricUnit.COUNT,false,"1"),"조회수",OcrBox(0,0,1,1),MeasurementKind.CUMULATIVE_SNAPSHOT,"2020-01-30").validated() }
    @Test(expected=IllegalArgumentException::class) fun reversedPeriodIsRejected() { Measurement.validate(channel,GrowthMetric.VIEWS,1,MeasurementKind.PERIOD_TOTAL,MetricUnit.COUNT,"2020-01-30","2020-01-30","2020-01-01") }
}
