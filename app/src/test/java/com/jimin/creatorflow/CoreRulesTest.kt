package com.jimin.creatorflow

import com.jimin.creatorflow.data.CoreRules
import com.jimin.creatorflow.ui.preview.*
import org.junit.Assert.*
import org.junit.Test
import java.time.*

class CoreRulesTest {
    @Test fun utcAndStoredZoneDescribeTheSameInstant() {
        val epoch = CoreRules.instant("2026-12-15", "18:00", "Asia/Seoul")
        assertEquals(Instant.parse("2026-12-15T09:00:00Z").toEpochMilli(), epoch)
        assertEquals(LocalDate.of(2026,12,15), Instant.ofEpochMilli(epoch).atZone(ZoneId.of("Asia/Seoul")).toLocalDate())
    }
    @Test(expected = IllegalArgumentException::class) fun dstGapIsRejected() { CoreRules.instant("2026-03-08", "02:30", "America/New_York") }
    @Test(expected = IllegalArgumentException::class) fun dstOverlapIsRejectedWithoutGuessingOffset() { CoreRules.instant("2026-11-01", "01:30", "America/New_York") }
    @Test fun systemZoneDoesNotMoveSavedEpoch() {
        val at = CoreRules.instant("2026-12-15", "18:00", "Asia/Seoul")
        assertEquals(at, Instant.ofEpochMilli(at).atZone(ZoneId.of("America/New_York")).toInstant().toEpochMilli())
    }
    @Test fun allSixOffsetsUseAbsoluteMinutes() {
        val at = 2000000000000L
        val result = CoreRules.reminderTimes(at, ReminderSettings(true, PublishingRules.reminderOptions.toSet()))
        assertEquals(6, result.size)
        assertEquals(at-86400000L, result[1440]); assertEquals(at, result[0])
    }
    @Test(expected = IllegalArgumentException::class) fun unsupportedOffsetCannotEnterRepository() { CoreRules.reminderTimes(100L, ReminderSettings(true, setOf(-1))) }
    @Test fun unscheduledContentHasNoAlarmEpochs() { assertTrue(CoreRules.reminderTimes(null, ReminderSettings()).isEmpty()) }
    @Test fun onlyFutureEnabledUndeliveredUnpublishedRowsAreCandidates() {
        assertTrue(CoreRules.futureReminder(101, true, null, false, 100))
        assertFalse(CoreRules.futureReminder(100, true, null, false, 100))
        assertFalse(CoreRules.futureReminder(99, true, null, false, 100))
        assertFalse(CoreRules.futureReminder(101, false, null, false, 100))
        assertFalse(CoreRules.futureReminder(101, true, 90, false, 100))
        assertFalse(CoreRules.futureReminder(101, true, null, true, 100))
    }
    @Test fun pendingIntentIdentityUsesAllLongBits() {
        assertNotEquals(CoreRules.alarmIdentity(1), CoreRules.alarmIdentity(4294967297))
        assertEquals(CoreRules.alarmIdentity(1), CoreRules.alarmIdentity(1))
    }
    @Test fun videoNeedsAvailableImportedAttachment() {
        val draft = EditorDraft(title="영상", media=listOf(MediaExamples.video()))
        assertTrue(CoreRules.ready(draft))
        assertFalse(CoreRules.ready(draft.copy(media=listOf(MediaExamples.video().copy(access=MediaAccess.EXAMPLE)))))
        assertFalse(CoreRules.ready(draft.copy(media=listOf(MediaExamples.video().copy(access=MediaAccess.UNAVAILABLE)))))
    }
    @Test fun actualBlogBodyDoesNotRequireMedia() {
        val draft=EditorDraft(channel=PreviewChannel.BLOG,type=PreviewType.BLOG_POST,title="블로그",description="원고")
        assertTrue(CoreRules.ready(draft)); assertFalse(CoreRules.ready(draft.copy(description="")))
    }
    @Test fun copyPreservesNewlinesAndSkipsEmptySections() {
        val content=PreviewFixtures.examples(LocalDate.now()).first().copy(caption="첫째\n둘째",description="",hashtags="#기록")
        assertEquals("첫째\n둘째\n\n#기록", CoreRules.copyText(content))
    }
    @Test fun metricAllowsZeroAndMaximumLongInputPolicy() {
        assertEquals(0L, CoreRules.metric(PreviewChannel.YOUTUBE,GrowthMetric.SUBSCRIBERS,"2020-01-01","0"))
        assertEquals(9999999999L, CoreRules.metric(PreviewChannel.YOUTUBE,GrowthMetric.VIEWS,"2020-01-01","9999999999"))
    }
    @Test(expected = IllegalArgumentException::class) fun incompatibleMetricIsRejected() { CoreRules.metric(PreviewChannel.BLOG,GrowthMetric.SUBSCRIBERS,"2020-01-01","2") }
    @Test(expected = IllegalArgumentException::class) fun negativeMetricIsRejected() { CoreRules.metric(PreviewChannel.BLOG,GrowthMetric.VIEWS,"2020-01-01","-1") }
    @Test(expected = IllegalArgumentException::class) fun metricOverflowIsRejected() { CoreRules.metric(PreviewChannel.BLOG,GrowthMetric.VIEWS,"2020-01-01","10000000000") }
    @Test(expected = IllegalArgumentException::class) fun futureRecordIsRejected() { CoreRules.metric(PreviewChannel.BLOG,GrowthMetric.VIEWS,LocalDate.now().plusDays(1).toString(),"1") }
    @Test fun missingMediaNeverBecomesReadyThroughChecklist() {
        val item=PreviewFixtures.examples(LocalDate.now()).first().copy(media=emptyList(),tasks=listOf(PreviewTask(1,"완료",true)))
        assertEquals(100,item.progress); assertFalse(item.readiness.ready); assertNotEquals(PreviewStatus.PUBLISHED,item.status)
    }
    @Test fun platformPublishingTextIncludesRelevantSections() {
        val item=PreviewFixtures.examples(LocalDate.now()).first().copy(title="제목",caption="캡션",description="설명",hashtags="#태그")
        assertEquals("캡션\n\n#태그",CoreRules.publishingText(item.copy(channel=PreviewChannel.INSTAGRAM)))
        assertEquals("제목\n\n캡션\n\n설명\n\n#태그",CoreRules.publishingText(item.copy(channel=PreviewChannel.YOUTUBE)))
        assertTrue(CoreRules.publishingText(item.copy(channel=PreviewChannel.BLOG)).startsWith("제목"))
    }
}
