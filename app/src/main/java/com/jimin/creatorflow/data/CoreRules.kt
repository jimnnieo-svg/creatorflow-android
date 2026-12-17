package com.jimin.creatorflow.data

import com.jimin.creatorflow.ui.preview.*
import java.time.*

object CoreRules {
    fun validStatusTransition(from: PreviewStatus, to: PreviewStatus, ready: Boolean): Boolean =
        to != PreviewStatus.PUBLISHED && (to != PreviewStatus.READY_TO_PUBLISH || from != PreviewStatus.PUBLISHED && ready)

    /** Reject gaps and ambiguous overlap times until the user chooses an unambiguous local time. */
    fun instant(date: String, time: String, zone: String): Long {
        val local = LocalDate.parse(date).atTime(LocalTime.parse(time))
        val id = ZoneId.of(zone)
        val offsets = id.rules.getValidOffsets(local)
        require(offsets.size == 1) { "선택한 시간대에서 존재하지 않거나 두 번 발생하는 시각입니다. 다른 시각을 선택해 주세요." }
        return local.toInstant(offsets.single()).toEpochMilli()
    }
    fun reminderTimes(at: Long?, settings: ReminderSettings): Map<Int, Long> {
        require(settings.offsets.all { it in PublishingRules.reminderOptions }) { "지원하지 않는 알림 간격입니다." }
        return if (at == null) emptyMap() else settings.offsets.associateWith { Math.subtractExact(at, it * 60000L) }
    }
    fun ready(draft: EditorDraft): Boolean = PreviewRules.validTitle(draft.title) && draft.scheduleSpecified &&
        (if (draft.type == PreviewType.BLOG_POST) draft.caption.isNotBlank() || draft.description.isNotBlank()
        else draft.media.any { it.kind == MediaKind.VIDEO && !it.isThumbnail && it.access == MediaAccess.AVAILABLE })
    fun metric(channel: PreviewChannel, type: GrowthMetric, date: String, value: String): Long {
        require(type in GrowthMetric.forChannel(channel)) { "채널에 맞는 지표를 선택해 주세요." }
        require(PreviewRules.validDate(date) && !LocalDate.parse(date).isAfter(LocalDate.now())) { "오늘 이전의 올바른 날짜를 입력해 주세요." }
        return requireNotNull(PreviewRules.views(value)) { "0~9,999,999,999 범위의 정수를 입력해 주세요." }
    }
    fun alarmIdentity(id: Long) = "creatorflow://reminder/$id"
    fun futureReminder(at: Long, enabled: Boolean, delivered: Long?, published: Boolean, now: Long) =
        enabled && delivered == null && !published && at > now
    fun reminderMatches(row: ReminderEntity, content: ContentEntity?): Boolean = content != null &&
        content.status != PreviewStatus.PUBLISHED && content.scheduledAt != null && row.contentId == content.id &&
        row.isEnabled && row.deliveredAt == null && content.scheduledAt - row.offsetMinutes * 60000L == row.scheduledAt
    fun deliverable(row: ReminderEntity, content: ContentEntity?, expected: Long, now: Long) =
        reminderMatches(row, content) && row.scheduledAt == expected && expected <= now && now - expected <= 30 * 60000L
    fun publishingText(item: PreviewContent): String = when (item.channel) {
        PreviewChannel.INSTAGRAM -> listOf(item.caption, item.hashtags)
        PreviewChannel.YOUTUBE -> listOf(item.title, item.caption, item.description, item.hashtags)
        PreviewChannel.BLOG -> listOf(item.title, item.caption, item.description, item.hashtags)
    }.filter { it.isNotBlank() }.joinToString("\n\n")
    fun copyText(item: PreviewContent) = listOf(item.caption, item.description, item.hashtags).filter { it.isNotBlank() }.joinToString("\n\n")
}
