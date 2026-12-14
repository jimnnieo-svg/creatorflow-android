package com.jimin.creatorflow

import com.jimin.creatorflow.data.*
import com.jimin.creatorflow.ui.preview.*
import org.junit.Assert.*
import org.junit.Test

class ReminderPolicyTest {
    private val content=ContentEntity(id=42,channelId=1,contentType=PreviewType.REELS,title="테스트",targetDate="2026-12-15",scheduledAt=10000000L,timeZoneId="UTC",createdAt=1,updatedAt=1)
    private val row=ReminderEntity(id=1,contentId=42,offsetMinutes=60,scheduledAt=6400000L)
    @Test fun currentExpectedUndeliveredScheduleCanDeliver() { assertTrue(CoreRules.deliverable(row,content,row.scheduledAt,row.scheduledAt+1000)) }
    @Test fun oldAlarmAfterScheduleChangeIsRejected() { assertFalse(CoreRules.deliverable(row,content.copy(scheduledAt=20000000),row.scheduledAt,row.scheduledAt)) }
    @Test fun deletedContentCannotNotify() { assertFalse(CoreRules.deliverable(row,null,row.scheduledAt,row.scheduledAt)) }
    @Test fun publishedContentCannotNotify() { assertFalse(CoreRules.deliverable(row,content.copy(status=PreviewStatus.PUBLISHED),row.scheduledAt,row.scheduledAt)) }
    @Test fun disabledOrDeliveredCannotNotify() {
        assertFalse(CoreRules.deliverable(row.copy(isEnabled=false),content,row.scheduledAt,row.scheduledAt))
        assertFalse(CoreRules.deliverable(row.copy(deliveredAt=1),content,row.scheduledAt,row.scheduledAt))
    }
    @Test fun expectedTimePreventsReplacedPendingIntentDelivery() { assertFalse(CoreRules.deliverable(row,content,row.scheduledAt-1,row.scheduledAt)) }
    @Test fun earlyAlarmAndExpiredBacklogAreSuppressed() {
        assertFalse(CoreRules.deliverable(row,content,row.scheduledAt,row.scheduledAt-1))
        assertFalse(CoreRules.deliverable(row,content,row.scheduledAt,row.scheduledAt+1800001))
    }
    @Test fun unscheduledAndWrongContentAreRejected() {
        assertFalse(CoreRules.reminderMatches(row,content.copy(scheduledAt=null)))
        assertFalse(CoreRules.reminderMatches(row.copy(contentId=43),content))
    }
}
