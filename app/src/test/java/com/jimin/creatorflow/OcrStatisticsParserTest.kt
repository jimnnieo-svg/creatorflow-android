package com.jimin.creatorflow

import com.jimin.creatorflow.ocr.*
import com.jimin.creatorflow.ui.preview.*
import org.junit.Assert.*
import org.junit.Test

/** Synthetic engine-line fixtures, not real OCR execution or SNS screenshots. */
class OcrStatisticsParserTest {
    private fun document(vararg text: String)=OcrDocument(text.mapIndexed { i,t->OcrLine(t,OcrBox(0,i*200,400,i*200+60)) },1000,2400)
    @Test fun commonViewsLabelDoesNotGuessPlatform() { assertNull(StatisticsParser.platform("조회수 1,234")) }
    @Test fun threePlatformsSupportKoreanAndEnglishEvidence() {
        assertEquals(PreviewChannel.YOUTUBE,StatisticsParser.platform("YouTube Studio views"));assertEquals(PreviewChannel.INSTAGRAM,StatisticsParser.platform("Instagram insights"));assertEquals(PreviewChannel.BLOG,StatisticsParser.platform("네이버 블로그 통계"))
    }
    @Test fun contradictoryPlatformsRequireConfirmation() { assertNull(StatisticsParser.platform("YouTube 구독자 Instagram 팔로워")) }
    @Test fun explicitPeriodViewsAreNeverCumulative() {
        val c=StatisticsParser.parse(document("YouTube Studio","최근 28일","2020.01.01 ~ 2020.01.28","조회수 1.5만"),"hash").single()
        assertEquals(MeasurementKind.PERIOD_TOTAL,c.kind);assertEquals(15000L,c.number!!.value);assertEquals("2020-01-01",c.periodStart);assertEquals("2020-01-28",c.recordedDate)
    }
    @Test fun lifetimeViewsAreCumulative() {
        val c=StatisticsParser.parse(document("유튜브 전체 기간","2020-01-28 기준","조회수 1,234"),"hash").single()
        assertEquals(MeasurementKind.CUMULATIVE_SNAPSHOT,c.kind);assertNull(c.periodStart)
    }
    @Test fun totalFollowersArePointInTimeEvenOnPeriodPage() {
        val c=StatisticsParser.parse(document("Instagram","최근 7일","2020-01-07","총 팔로워 1,000"),"hash").single()
        assertEquals(MeasurementKind.POINT_IN_TIME,c.kind);assertNull(c.periodStart)
    }
    @Test fun subscriberDeltaIsNotHoldings() {
        val c=StatisticsParser.parse(document("YouTube Studio","최근 7일","2020-01-07","구독자 순증감 -20"),"hash").single()
        assertEquals(MeasurementKind.PERIOD_DELTA,c.kind);assertEquals(-20L,c.number!!.value)
    }
    @Test fun ambiguousAudiencePeriodIsNotAssumedToBeDelta() {
        val c=StatisticsParser.parse(document("YouTube Studio","최근 7일","구독자 120"),"hash").single()
        assertEquals(MeasurementKind.UNKNOWN,c.kind);assertNull(c.recordedDate)
    }
    @Test fun missingDatesStayMissing() {
        val c=StatisticsParser.parse(document("네이버 블로그","최근 30일","조회수 100"),"hash").single()
        assertNull(c.recordedDate);assertNull(c.periodStart);assertEquals(30,c.periodDays)
    }
    @Test fun displayedDurationWithoutAnEndDateDoesNotInventDates() { assertNull(StatisticsParser.dates("Last 28 days").recorded) }
    @Test fun monthEndAndLeapDaysUseInclusiveRanges() {
        val dates=StatisticsParser.dates("최근 7일 2020-03-02")
        assertEquals("2020-02-25",dates.start);assertEquals(7,dates.days)
    }
    @Test fun conflictingRangeAndDurationRequireReview() { assertNull(StatisticsParser.dates("최근 28일 2020-01-01 ~ 2020-01-30").recorded) }
    @Test fun invalidDatesAreNotNormalized() { assertNull(StatisticsParser.dates("2020-02-31").recorded) }
    @Test fun englishDateIsRecognizedWithoutDeviceLocale() { assertEquals("2020-01-28",StatisticsParser.dates("Jan 28, 2020").recorded) }
    @Test fun percentAnnotationIsNotSelectedAsViews() {
        val c=StatisticsParser.parse(document("YouTube","누적","2020-01-28","조회수 1,234 +2.5%"),"hash").single();assertEquals(1234L,c.number!!.value)
    }
    @Test fun ambiguousNearbyValuesRequireReview() {
        val d=OcrDocument(listOf(OcrLine("조회수",OcrBox(100,100,300,150)),OcrLine("100",OcrBox(100,50,300,80)),OcrLine("200",OcrBox(100,170,300,200))),1000,2000)
        assertNull(StatisticsParser.parse(d,"hash").single().number)
    }
    @Test fun coordinatesPairAnUnambiguousValueBelowItsLabel() {
        val d=OcrDocument(listOf(OcrLine("조회수",OcrBox(100,100,300,150)),OcrLine("1,234",OcrBox(100,170,300,230)),OcrLine("999",OcrBox(700,170,900,230))),1000,2000)
        assertEquals(1234L,StatisticsParser.parse(d,"hash").single().number!!.value)
    }
    @Test fun distantContentViewCountIsNotAssignedToCommentLabel() {
        val d=OcrDocument(listOf(OcrLine("조회수",OcrBox(100,100,300,150)),OcrLine("518",OcrBox(100,170,300,230)),
            OcrLine("댓글",OcrBox(100,300,300,350))),1000,2400)
        val candidates=StatisticsParser.parse(d,"hash")
        val candidate=candidates.first { it.metric==GrowthMetric.VIEWS }
        assertEquals(GrowthMetric.VIEWS,candidate.metric)
        assertEquals(518L,candidate.number!!.value)
        assertNull(candidates.first { it.metric==GrowthMetric.COMMENTS }.number)
        val farComment=OcrDocument(listOf(OcrLine("YouTube",OcrBox(0,0,300,60)),OcrLine("조회수",OcrBox(100,100,300,150)),
            OcrLine("518",OcrBox(100,170,300,230)),OcrLine("댓글",OcrBox(100,800,300,850))),1000,2400)
        val comments=StatisticsParser.parse(farComment,"hash").first { it.metric==GrowthMetric.COMMENTS }
        assertNull(comments.number)
    }
    @Test fun noStatisticLabelsProduceNoInventedCandidates() { assertTrue(StatisticsParser.parse(document("개인 사진", "2020-01-01"),"hash").isEmpty()) }

    @Test fun sharedEnglishRangeYearIsReadFromTheImageNotTheClock() {
        val dates=StatisticsParser.dates("Last 28 days Dec 1 – Dec 28, 2020")
        assertEquals("2020-12-01",dates.start);assertEquals("2020-12-28",dates.end)
    }
    @Test fun fullEnglishMonthNameIsRecognized() { assertEquals("2020-01-28",StatisticsParser.dates("January 28, 2020").recorded) }
    @Test fun mixedLifetimeAndPeriodContextRequiresReview() {
        val c=StatisticsParser.parse(document("YouTube Lifetime","Last 7 days","2020-01-07","Views 123"),"hash").single()
        assertEquals(MeasurementKind.UNKNOWN,c.kind)
    }
    @Test fun visibleDatesAreRetainedForAmbiguousAudienceMeaning() {
        val c=StatisticsParser.parse(document("YouTube","Last 7 days","2020-01-07","Subscribers 123"),"hash").single()
        assertEquals(MeasurementKind.UNKNOWN,c.kind);assertEquals("2020-01-01",c.periodStart);assertEquals("2020-01-07",c.periodEnd)
    }
    @Test fun percentageIsRetainedAsAnnotationWithoutChangingCount() {
        val c=StatisticsParser.parse(document("YouTube","Lifetime","2020-01-01","Views 1,234 +2.5%"),"hash").single()
        assertEquals(1234L,c.number!!.value);assertEquals(listOf("+2.5%"),c.annotations)
    }
    @Test fun koreanWatchTimeLabelUnitGivesExplicitDecimalHours() {
        val c=StatisticsParser.parse(document("YouTube","Last 7 days","2020-01-07","시청 시간(단위: 시간) 1.5"),"hash").single()
        assertEquals(5400000L,c.number!!.value);assertEquals(MetricUnit.DURATION_MS,c.number.unit)
    }
    @Test fun overviewWordIsNotAMetricLabel() { assertTrue(StatisticsParser.parse(document("YouTube Studio Overview","1234"),"hash").isEmpty()) }
}
