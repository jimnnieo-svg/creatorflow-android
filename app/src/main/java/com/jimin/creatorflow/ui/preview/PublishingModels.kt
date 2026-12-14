package com.jimin.creatorflow.ui.preview

import com.jimin.creatorflow.R
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

enum class MediaKind(val label: Int, val icon: Int) {
    VIDEO(R.string.media_video, R.drawable.ic_video),
    PHOTO(R.string.media_photo, R.drawable.ic_photo),
}
enum class MediaAccess { EXAMPLE, UNAVAILABLE }
data class PreviewMedia(
    val id: Long,
    val kind: MediaKind,
    val fileName: String,
    val fileSize: Long,
    val durationMs: Long? = null,
    val isThumbnail: Boolean = false,
    val access: MediaAccess = MediaAccess.EXAMPLE,
    val width: Int = if (kind == MediaKind.VIDEO) 1080 else 1200,
    val height: Int = if (kind == MediaKind.VIDEO) 1920 else 900,
)
data class ReminderSettings(val enabled: Boolean = true, val offsets: Set<Int> = setOf(60, 0)) {
    fun toggle(offset: Int) = copy(offsets = if (offset in offsets) offsets - offset else offsets + offset)
}
data class PublishingReadiness(
    val mediaReady: Boolean,
    val writingReady: Boolean,
    val scheduleReady: Boolean,
    val captionWritten: Boolean,
    val hashtagsWritten: Boolean,
    val reminderEnabled: Boolean,
) {
    val ready get() = mediaReady && writingReady && scheduleReady
}
object PublishingRules {
    fun calendarDate(item: PreviewContent): java.time.LocalDate? = when {
        item.status == PreviewStatus.PUBLISHED -> item.publishedAt?.toLocalDate()
        item.scheduleSpecified -> item.targetDate
        else -> null
    }
    fun displayedDateTime(item: PreviewContent): LocalDateTime? =
        if (item.status == PreviewStatus.PUBLISHED) item.publishedAt
        else if (item.scheduleSpecified) item.scheduledDateTime else null

    val reminderOptions = listOf(1440, 180, 60, 30, 10, 0)
    fun readiness(item: PreviewContent): PublishingReadiness {
        val video = item.type != PreviewType.BLOG_POST
        return PublishingReadiness(
            mediaReady = !video || item.media.any { it.kind == MediaKind.VIDEO && !it.isThumbnail && it.access == MediaAccess.EXAMPLE },
            writingReady = PreviewRules.validTitle(item.title) &&
                (video || item.description.isNotBlank() || item.caption.isNotBlank()),
            scheduleReady = item.scheduleSpecified,
            captionWritten = item.caption.isNotBlank() || item.description.isNotBlank(),
            hashtagsWritten = item.hashtags.isNotBlank(),
            reminderEnabled = item.reminders.enabled && item.reminders.offsets.isNotEmpty(),
        )
    }
    fun overdue(item: PreviewContent, now: ZonedDateTime): Boolean =
        item.scheduleSpecified && item.status != PreviewStatus.PUBLISHED &&
            item.scheduledDateTime.atZone(ZoneId.of(item.timeZoneId)).toInstant().isBefore(now.toInstant())
    fun reminderTimes(item: PreviewContent): List<ZonedDateTime> =
        if (!item.reminders.enabled || !item.scheduleSpecified || item.status == PreviewStatus.PUBLISHED) emptyList() else item.reminders.offsets.sortedDescending()
            .map { item.scheduledDateTime.atZone(ZoneId.of(item.timeZoneId)).minusMinutes(it.toLong()) }
    fun moveMedia(media: List<PreviewMedia>, index: Int, direction: Int): List<PreviewMedia> {
        val target = index + direction
        if (index !in media.indices || target !in media.indices) return media
        return media.toMutableList().apply { add(target, removeAt(index)) }.toList()
    }
}
object MediaExamples {
    fun video(id: Long = 1) = PreviewMedia(id, MediaKind.VIDEO, "workspace_preview.mp4", 18432000, 32000)
    fun photo(id: Long = 1, thumbnail: Boolean = false) = PreviewMedia(id, MediaKind.PHOTO,
        if (thumbnail) "thumbnail_preview.jpg" else "photo_preview_$id.jpg", 1240000, isThumbnail = thumbnail)
}
