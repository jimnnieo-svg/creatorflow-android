package com.jimin.creatorflow

import com.jimin.creatorflow.data.CoreRules
import com.jimin.creatorflow.ui.preview.PreviewStatus
import com.jimin.creatorflow.data.MetricRevision
import com.jimin.creatorflow.data.MetricWritePolicy
import com.jimin.creatorflow.ui.common.CalendarLayoutPolicy
import org.junit.Assert.*
import org.junit.Test

class Step04RegressionTest {
    @Test fun narrowCalendarWrapsSundayInsteadOfHidingIt() {
        val columns = CalendarLayoutPolicy.columns(288f, 1f)
        assertEquals(4, columns); assertEquals(2, CalendarLayoutPolicy.rows(columns))
        assertTrue(6 / columns < CalendarLayoutPolicy.rows(columns))
        assertTrue(288f / columns >= 48)
    }
    @Test fun wideCalendarFitsSevenAccessibleTargets() {
        assertEquals(7, CalendarLayoutPolicy.columns(336f, 1f))
        assertEquals(1, CalendarLayoutPolicy.rows(7))
    }
    @Test fun largeFontUsesMoreRowsAndPreservesTargets() {
        assertEquals(3, CalendarLayoutPolicy.columns(288f, 1.8f))
        assertEquals(3, CalendarLayoutPolicy.rows(3))
    }
    @Test fun splitScreenCalendarKeepsAllSevenDaysInBounds() {
        for (width in listOf(160f, 200f, 240f, 288f, 336f, 480f)) {
            val columns = CalendarLayoutPolicy.columns(width, 1f)
            for (index in 0..6) {
                assertTrue(index / columns < CalendarLayoutPolicy.rows(columns))
                assertTrue((index % columns + 1) * width / columns <= width)
            }
        }
    }
    @Test fun newMetricNeedsNoOverwriteConsent() { assertTrue(MetricWritePolicy.mayReplace(null, null)) }
    @Test fun existingMetricRequiresConsent() { assertFalse(MetricWritePolicy.mayReplace(MetricRevision(1,10,100), null)) }
    @Test fun exactSnapshotCanBeUpdated() {
        val revision = MetricRevision(1,10,100)
        assertTrue(MetricWritePolicy.mayReplace(revision, revision.copy()))
    }
    @Test fun newerWriteInvalidatesConsentEvenWhenValueIsEqual() {
        assertFalse(MetricWritePolicy.mayReplace(MetricRevision(1,11,100), MetricRevision(1,10,100)))
    }
    @Test fun recreatedRowInvalidatesConsent() {
        assertFalse(MetricWritePolicy.mayReplace(MetricRevision(2,10,100), MetricRevision(1,10,100)))
    }
    @Test(expected = IllegalArgumentException::class) fun deletedRowCannotBeResurrectedByStaleConsent() {
        MetricWritePolicy.mayReplace(null, MetricRevision(1,10,100))
    }

    @Test fun publishedReadyTransitionCannotReuseOldSchedule() {
        assertFalse(CoreRules.validStatusTransition(PreviewStatus.PUBLISHED, PreviewStatus.READY_TO_PUBLISH, true))
    }
    @Test fun incompleteContentCannotBeMarkedReady() {
        assertFalse(CoreRules.validStatusTransition(PreviewStatus.PRODUCING, PreviewStatus.READY_TO_PUBLISH, false))
    }
    @Test fun validUnpublishedContentCanBecomeReady() {
        assertTrue(CoreRules.validStatusTransition(PreviewStatus.PRODUCING, PreviewStatus.READY_TO_PUBLISH, true))
    }
    @Test fun reopeningToProductionIsAllowedForRescheduling() {
        assertTrue(CoreRules.validStatusTransition(PreviewStatus.PUBLISHED, PreviewStatus.PRODUCING, false))
    }
    @Test fun genericStatusActionCannotBypassPublishConfirmation() {
        assertFalse(CoreRules.validStatusTransition(PreviewStatus.READY_TO_PUBLISH, PreviewStatus.PUBLISHED, true))
    }
}
