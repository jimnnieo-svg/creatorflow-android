package com.jimin.creatorflow

import com.jimin.creatorflow.ui.preview.*
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class PreviewRulesTest {
    private val today = LocalDate.of(2026, 12, 15)
    private val examples = PreviewFixtures.examples(today)
    @Test fun filtersCombineQueryChannelAndStatus() {
        val result = PreviewRules.filter(examples, PreviewFilter("편집", PreviewChannel.YOUTUBE, PreviewStatus.PRODUCING))
        assertEquals(listOf(2L), result.map { it.id })
    }
    @Test fun querySearchesCaptionAndHashtags() {
        assertEquals(listOf(1L), PreviewRules.filter(examples, PreviewFilter("커피")).map { it.id })
        assertEquals(listOf(4L), PreviewRules.filter(examples, PreviewFilter("#데스크셋업")).map { it.id })
    }
    @Test fun queryTrimsWhitespaceAndIgnoresLatinCase() {
        val item = examples.first().copy(title = "Creator Work")
        assertEquals(listOf(item), PreviewRules.filter(listOf(item), PreviewFilter("  CREATOR  ")))
    }
    @Test fun noMatchingCombinationReturnsEmpty() {
        assertTrue(PreviewRules.filter(examples, PreviewFilter(channel = PreviewChannel.BLOG, status = PreviewStatus.READY_TO_PUBLISH)).isEmpty())
    }
    @Test fun channelTypesNeverMix() {
        assertEquals(listOf(PreviewType.SHORTS, PreviewType.LONG_FORM), PreviewType.forChannel(PreviewChannel.YOUTUBE))
        assertFalse(PreviewRules.validDraft(EditorDraft(channel = PreviewChannel.BLOG, type = PreviewType.REELS, title = "초안")))
    }
    @Test fun blankAndOverlongTitlesAreRejected() {
        assertFalse(PreviewRules.validTitle(" \n "))
        assertFalse(PreviewRules.validTitle("가".repeat(121)))
        assertTrue(PreviewRules.validTitle("가".repeat(120)))
    }
    @Test fun dateRequiresRealIsoCalendarDate() {
        assertTrue(PreviewRules.validDate("2028-02-29"))
        assertFalse(PreviewRules.validDate("2026-02-29"))
        assertFalse(PreviewRules.validDate("2026-2-9"))
    }
    @Test fun viewsRejectNegativeDecimalOverflowAndLetters() {
        listOf("-1", "1.2", "abc", "10000000000", "999999999999999999999").forEach { assertNull(PreviewRules.views(it)) }
        assertEquals(0L, PreviewRules.views("0"))
        assertEquals(9999999999L, PreviewRules.views("9999999999"))
    }
    @Test fun deadlineDistinguishesTodayFutureAndOverdue() {
        assertEquals(0L, PreviewRules.daysUntil(today, today))
        assertEquals(2L, PreviewRules.daysUntil(today.plusDays(2), today))
        assertEquals(-1L, PreviewRules.daysUntil(today.minusDays(1), today))
    }
    @Test fun progressHandlesEmptyAndMixedChecklists() {
        assertEquals(0, examples.first().copy(tasks = emptyList()).progress)
        assertEquals(50, examples.first().progress)
        assertEquals(100, examples.first().copy(tasks = examples.first().tasks.map { it.copy(completed = true) }).progress)
    }
    @Test fun draftBoundsIncludeLongTextAndDateValidation() {
        assertTrue(PreviewRules.validDraft(EditorDraft(title = "내용", caption = "가".repeat(10000), hashtags = "나".repeat(2000))))
        assertFalse(PreviewRules.validDraft(EditorDraft(title = "내용", caption = "가".repeat(10001))))
        assertFalse(PreviewRules.validDraft(EditorDraft(title = "내용", date = "2026-13-01")))
    }
    @Test fun stressExamplesHaveStableUniqueIdsAndLongKoreanText() {
        val data = PreviewFixtures.stress(today)
        assertEquals(50, data.size)
        assertEquals(50, data.map { it.id }.toSet().size)
        assertTrue(data.all { it.title.length > 60 && it.caption.length > 1000 })
    }
}
