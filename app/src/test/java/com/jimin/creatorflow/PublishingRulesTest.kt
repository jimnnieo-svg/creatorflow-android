package com.jimin.creatorflow

import com.jimin.creatorflow.ui.preview.*
import com.jimin.creatorflow.ui.add.EditorViewModel
import java.time.*
import org.junit.Assert.*
import org.junit.Test

class PublishingRulesTest {
    private val today = LocalDate.of(2026, 12, 15)
    private val item = PreviewFixtures.examples(today).first()
    @Test fun publishingReadyIsAnIndependentFourthState() {
        assertEquals(4, PreviewStatus.entries.size)
        assertTrue(PreviewStatus.entries.contains(PreviewStatus.READY_TO_PUBLISH))
    }
    @Test fun overdueDoesNotReplaceProductionState() {
        val overdue = item.copy(targetDate = today, targetTime = LocalTime.of(10, 0), timeZoneId = "Asia/Seoul")
        assertTrue(PublishingRules.overdue(overdue, today.atTime(11, 0).atZone(ZoneId.of("Asia/Seoul"))))
        assertEquals(PreviewStatus.PRODUCING, overdue.status)
    }
    @Test fun publishedAndUnscheduledItemsAreNeverOverdue() {
        val now = today.plusDays(1).atStartOfDay(ZoneOffset.UTC)
        assertFalse(PublishingRules.overdue(item.copy(status = PreviewStatus.PUBLISHED), now))
        assertFalse(PublishingRules.overdue(item.copy(scheduleSpecified = false), now))
    }
    @Test fun overdueComparesInstantsAcrossTimeZones() {
        val post = item.copy(targetTime = LocalTime.of(10, 0), timeZoneId = "Asia/Seoul")
        assertFalse(PublishingRules.overdue(post, today.atTime(0, 59).atZone(ZoneOffset.UTC)))
        assertTrue(PublishingRules.overdue(post, today.atTime(1, 1).atZone(ZoneOffset.UTC)))
    }
    @Test fun optionalTagsThumbnailAndChecklistDoNotBlockVideoReadiness() {
        val post = item.copy(caption = "", description = "", hashtags = "", media = listOf(MediaExamples.video()), tasks = emptyList())
        assertTrue(post.readiness.ready)
        assertFalse(post.readiness.hashtagsWritten)
    }
    @Test fun videoNeedsAccessibleVideoNotJustThumbnail() {
        assertFalse(item.copy(media = listOf(MediaExamples.photo(1, true))).readiness.ready)
        assertFalse(item.copy(media = listOf(MediaExamples.video().copy(access = MediaAccess.UNAVAILABLE))).readiness.ready)
    }
    @Test fun blogNeedsWritingButImagesAreOptional() {
        val blog = item.copy(channel = PreviewChannel.BLOG, type = PreviewType.BLOG_POST, media = emptyList(), caption = "", description = "블로그 원고")
        assertTrue(blog.readiness.ready)
        assertFalse(blog.copy(description = "").readiness.ready)
    }
    @Test fun completedChecklistDoesNotPublishAnything() {
        val source = PreviewSource(today)
        source.items.value.first().tasks.forEach { source.toggleTask(1, it.id, true) }
        assertEquals(100, source.items.value.first().progress)
        assertEquals(PreviewStatus.PRODUCING, source.items.value.first().status)
        assertNull(source.items.value.first().publishedAt)
    }
    @Test fun reminderSelectionSupportsMultipleOffsetsWithoutDuplicates() {
        val settings = ReminderSettings().toggle(30).toggle(60)
        assertEquals(setOf(30, 0), settings.offsets)
        assertEquals(setOf(60, 30, 0), settings.toggle(60).offsets)
    }
    @Test fun disabledRemindersRetainUserChoicesAndProduceNoTimes() {
        val settings = ReminderSettings(false, setOf(1440, 10))
        assertTrue(PublishingRules.reminderTimes(item.copy(reminders = settings)).isEmpty())
        assertEquals(setOf(1440, 10), settings.copy(enabled = true).offsets)
    }
    @Test fun reminderTimesAreBasedOnPublishingZoneAndOffsets() {
        val post = item.copy(targetTime = LocalTime.of(18, 30), timeZoneId = "Asia/Seoul", reminders = ReminderSettings(true, setOf(60, 0)))
        val times = PublishingRules.reminderTimes(post)
        assertEquals(listOf(LocalTime.of(17, 30), LocalTime.of(18, 30)), times.map { it.toLocalTime() })
        assertEquals(setOf(ZoneId.of("Asia/Seoul")), times.map { it.zone }.toSet())
    }
    @Test fun timeAndPublishedUrlValidationRejectInvalidInput() {
        assertTrue(PreviewRules.validTime("00:00"))
        assertFalse(PreviewRules.validTime("24:00"))
        assertFalse(PreviewRules.validTime("9:00"))
        assertTrue(PreviewRules.validUrl("https://example.com/post/1"))
        assertTrue(PreviewRules.validUrl(""))
        assertFalse(PreviewRules.validUrl("javascript:alert(1)"))
        assertFalse(PreviewRules.validUrl("https://user:secret@example.com"))
    }
    @Test fun editorInitializationDoesNotResetEditedReminderChoices() {
        val editor = EditorViewModel()
        editor.initialize(item)
        editor.update { copy(reminders = ReminderSettings(false, setOf(30)), time = "09:15", media = emptyList()) }
        editor.initialize(item, ReminderSettings(true, setOf(60, 0)))
        assertFalse(editor.draft.value.reminders.enabled)
        assertEquals(setOf(30), editor.draft.value.reminders.offsets)
        assertEquals("09:15", editor.draft.value.time)
        assertTrue(editor.draft.value.media.isEmpty())
        assertTrue(editor.dirty)
    }
    @Test fun draftRoundTripKeepsMediaDescriptionTimeAndReminders() {
        val source = PreviewSource(today)
        val draft = EditorDraft(title = "발행 자료", date = today.toString(), time = "14:10",
            description = "설명란 검색어", media = listOf(MediaExamples.video()), reminders = ReminderSettings(true, setOf(10, 0)))
        val id = source.applyDraft(null, draft)!!
        val post = source.items.value.single { it.id == id }
        assertEquals(LocalTime.of(14, 10), post.targetTime)
        assertEquals(draft.media, post.media)
        assertEquals(draft.reminders, post.reminders)
        assertEquals(listOf(id), PreviewRules.filter(source.items.value, PreviewFilter("설명란 검색어")).map { it.id })
    }
    @Test fun mediaReorderRetainsIdentityAndHandlesEdges() {
        val files = listOf(MediaExamples.photo(1), MediaExamples.video(2), MediaExamples.photo(3, true))
        assertEquals(listOf(2L, 1L, 3L), PublishingRules.moveMedia(files, 1, -1).map { it.id })
        assertEquals(files, PublishingRules.moveMedia(files, 0, -1))
        assertEquals(files, PublishingRules.moveMedia(files, 9, 1))
    }
    @Test fun mediaExamplesDistinguishMissingAvailableAndUnavailable() {
        assertNull(item.copy(media = emptyList()).primaryMedia)
        assertEquals(MediaAccess.AVAILABLE, item.primaryMedia?.access)
        assertEquals(MediaAccess.UNAVAILABLE, item.copy(media = listOf(MediaExamples.video().copy(access = MediaAccess.UNAVAILABLE))).primaryMedia?.access)
    }
    @Test fun manualPublishingRequiresExplicitCommandAndValidUrl() {
        val source = PreviewSource(today)
        assertFalse(source.markPublished(1, today.atTime(12, 0), "file:///private"))
        assertEquals(PreviewStatus.PRODUCING, source.items.value.first().status)
        assertTrue(source.markPublished(1, today.atTime(12, 0), "https://example.com/post"))
        assertEquals(PreviewStatus.PUBLISHED, source.items.value.first().status)
        assertEquals(today.atTime(12, 0), source.items.value.first().publishedAt)
    }
    @Test fun scheduleWithoutAssignedTimeIsNotPublishReady() {
        assertFalse(item.copy(scheduleSpecified = false).readiness.scheduleReady)
        assertTrue(PublishingRules.reminderTimes(item.copy(scheduleSpecified = false)).isEmpty())
    }
    @Test fun unscheduledDraftIsNotInventedAsCalendarPublishing() {
        assertNull(PublishingRules.calendarDate(item.copy(scheduleSpecified = false)))
        assertNull(PublishingRules.displayedDateTime(item.copy(scheduleSpecified = false)))
    }
    @Test fun publishedCalendarUsesConfirmedTimeNotPlannedTime() {
        val confirmed = today.minusDays(2).atTime(10, 15)
        val post = item.copy(status = PreviewStatus.PUBLISHED, publishedAt = confirmed)
        assertEquals(confirmed.toLocalDate(), PublishingRules.calendarDate(post))
        assertEquals(confirmed, PublishingRules.displayedDateTime(post))
    }
    @Test fun publishedWithoutConfirmedTimestampDoesNotInventAStreak() {
        assertNull(PublishingRules.calendarDate(item.copy(status = PreviewStatus.PUBLISHED, publishedAt = null)))
    }
    @Test fun plannedCalendarRetainsDateAndTime() {
        assertEquals(item.targetDate, PublishingRules.calendarDate(item))
        assertEquals(item.targetDate.atTime(item.targetTime), PublishingRules.displayedDateTime(item))
    }
}
