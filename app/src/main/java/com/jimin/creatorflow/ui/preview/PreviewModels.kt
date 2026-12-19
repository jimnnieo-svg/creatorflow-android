package com.jimin.creatorflow.ui.preview

import com.jimin.creatorflow.R
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.net.URI
import java.time.temporal.ChronoUnit
import java.util.Locale

enum class PreviewChannel(val label: Int, val icon: Int, val color: Int, val background: Int) {
    INSTAGRAM(R.string.channel_instagram, R.drawable.ic_instagram, R.color.cf_instagram, R.color.cf_instagram_background),
    YOUTUBE(R.string.channel_youtube, R.drawable.ic_youtube, R.color.cf_youtube, R.color.cf_youtube_background),
    BLOG(R.string.channel_blog, R.drawable.ic_blog, R.color.cf_blog, R.color.cf_blog_background),
}
enum class PreviewType(val label: Int, val channel: PreviewChannel) {
    REELS(R.string.type_reels, PreviewChannel.INSTAGRAM),
    SHORTS(R.string.type_shorts, PreviewChannel.YOUTUBE),
    LONG_FORM(R.string.type_long_form, PreviewChannel.YOUTUBE),
    BLOG_POST(R.string.type_blog_post, PreviewChannel.BLOG);
    companion object {
        fun forChannel(channel: PreviewChannel) = entries.filter { it.channel == channel }
    }
}
enum class PreviewStatus(val label: Int, val color: Int, val background: Int) {
    PLANNING(R.string.status_planning, R.color.cf_planning, R.color.cf_planning_background),
    PRODUCING(R.string.status_producing, R.color.cf_producing, R.color.cf_producing_background),
    READY_TO_PUBLISH(R.string.status_ready, R.color.cf_ready, R.color.cf_primary_soft),
    PUBLISHED(R.string.status_published, R.color.cf_published, R.color.cf_published_background),
}
enum class PreviewMode { READY, EMPTY, LOADING, ERROR }
data class PreviewTask(val id: Long, val name: String, val completed: Boolean = false)
data class PreviewContent(
    val id: Long,
    val channel: PreviewChannel,
    val type: PreviewType,
    val title: String,
    val targetDate: LocalDate,
    val status: PreviewStatus = PreviewStatus.PLANNING,
    val caption: String = "",
    val hashtags: String = "",
    val views: Long = 0,
    val tasks: List<PreviewTask> = emptyList(),
    val isFixture: Boolean = true,
    val description: String = "",
    val targetTime: LocalTime = LocalTime.of(18, 0),
    val timeZoneId: String = ZoneId.systemDefault().id,
    val media: List<PreviewMedia> = emptyList(),
    val reminders: ReminderSettings = ReminderSettings(),
    val publishedAt: LocalDateTime? = null,
    val publishedUrl: String = "",
    val scheduleSpecified: Boolean = true,
    val revision: Long? = null,

) {
    val scheduledDateTime: LocalDateTime get() = targetDate.atTime(targetTime)
    val primaryMedia: PreviewMedia? get() = media.firstOrNull { !it.isThumbnail }
    val readiness: PublishingReadiness get() = PublishingRules.readiness(this)
    val completedCount: Int get() = tasks.count { it.completed }
    val progress: Int get() = if (tasks.isEmpty()) 0 else completedCount * 100 / tasks.size
}
data class PreviewFilter(
    val query: String = "",
    val channel: PreviewChannel? = null,
    val status: PreviewStatus? = null,
    val contentType: PreviewType? = null,
    val librarySection: LibrarySection = LibrarySection.ALL,
    val sortOrder: LibrarySort = LibrarySort.DEFAULT,
    val publicationRange: PublicationRange = PublicationRange.ALL,
    val publicationStart: LocalDate? = null,
    val publicationEnd: LocalDate? = null,
    val upcomingOnly: Boolean = false,
)
enum class PublicationRange { ALL, PUBLISHED, DAYS_7, DAYS_30, DAYS_90, CUSTOM }
enum class LibrarySection { ALL, WORKING, PUBLISHED }
enum class LibrarySort { DEFAULT, PUBLISHED_NEWEST, TARGET_DATE_OLDEST }
data class EditorDraft(
    val channel: PreviewChannel = PreviewChannel.INSTAGRAM,
    val type: PreviewType = PreviewType.REELS,
    val title: String = "",
    val date: String = LocalDate.now().plusDays(1).toString(),
    val caption: String = "",
    val hashtags: String = "",
    val description: String = "",
    val time: String = "18:00",
    val media: List<PreviewMedia> = emptyList(),
    val reminders: ReminderSettings = ReminderSettings(),
    val scheduleSpecified: Boolean = true,
    val revision: Long? = null,
    val timeZoneId: String = ZoneId.systemDefault().id,
)
object PreviewRules {
    const val TITLE_LIMIT = 120
    const val CAPTION_LIMIT = 10000
    const val HASHTAG_LIMIT = 2000
    const val TASK_LIMIT = 80
    const val MAX_VIEWS = 9999999999L
    fun filter(items: List<PreviewContent>, filter: PreviewFilter, today: LocalDate = LocalDate.now()): List<PreviewContent> {
        val query = filter.query.trim().lowercase(Locale.ROOT)
        val matches = items.filter {
            (filter.channel == null || it.channel == filter.channel) &&
                (filter.status == null || it.status == filter.status) &&
                (filter.contentType == null || it.type == filter.contentType) &&
                when (filter.librarySection) {
                    LibrarySection.ALL -> true
                    LibrarySection.WORKING -> it.status != PreviewStatus.PUBLISHED
                    LibrarySection.PUBLISHED -> it.status == PreviewStatus.PUBLISHED
                } &&
                (!filter.upcomingOnly || (it.status != PreviewStatus.PUBLISHED && it.scheduleSpecified && it.targetDate >= today)) &&
                publicationDateMatches(it, filter, today) &&
                (query.isEmpty() || listOf(it.title, it.caption, it.description, it.hashtags).any { value ->
                    value.lowercase(Locale.ROOT).contains(query)
                })
        }
        return when (if (filter.sortOrder == LibrarySort.DEFAULT && filter.librarySection == LibrarySection.PUBLISHED) LibrarySort.PUBLISHED_NEWEST else filter.sortOrder) {
            LibrarySort.DEFAULT -> matches
            LibrarySort.PUBLISHED_NEWEST -> matches.sortedWith(compareBy<PreviewContent> { it.publishedAt == null }
                .thenByDescending { it.publishedAt }.thenByDescending { it.id })
            LibrarySort.TARGET_DATE_OLDEST -> matches.sortedWith(compareBy<PreviewContent> { it.targetDate }.thenBy { it.scheduledDateTime })
        }
    }
    private fun publicationDateMatches(item: PreviewContent, filter: PreviewFilter, today: LocalDate): Boolean {
        val publishedDate = item.publishedAt?.toLocalDate()
        return when (filter.publicationRange) {
            PublicationRange.ALL -> true
            PublicationRange.PUBLISHED -> publishedDate != null
            PublicationRange.DAYS_7 -> publishedDate?.let { it >= today.minusDays(6) && it <= today } == true
            PublicationRange.DAYS_30 -> publishedDate?.let { it >= today.minusDays(29) && it <= today } == true
            PublicationRange.DAYS_90 -> publishedDate?.let { it >= today.minusDays(89) && it <= today } == true
            PublicationRange.CUSTOM -> publishedDate != null &&
                (filter.publicationStart == null || publishedDate >= filter.publicationStart) &&
                (filter.publicationEnd == null || publishedDate <= filter.publicationEnd)
        }
    }
    fun validTitle(title: String) = title.trim().isNotEmpty() && title.length <= TITLE_LIMIT
    fun startsPublicationDateGroup(items: List<PreviewContent>, index: Int): Boolean {
        if (index !in items.indices) return false
        val currentDate = items[index].publishedAt?.toLocalDate()
        val previousDate = items.getOrNull(index - 1)?.publishedAt?.toLocalDate()
        return index == 0 || currentDate != previousDate
    }
    fun validDate(date: String): Boolean = runCatching {
        LocalDate.parse(date).toString() == date
    }.getOrDefault(false)
    fun validTime(time: String): Boolean = runCatching { LocalTime.parse(time).toString() == time }.getOrDefault(false)
    fun validUrl(value: String): Boolean = value.isBlank() || runCatching {
        val uri = URI(value)
        uri.scheme in listOf("https", "http") && !uri.host.isNullOrBlank() && uri.userInfo == null
    }.getOrDefault(false)
    fun validDraft(draft: EditorDraft) = validTitle(draft.title) && validDate(draft.date) && validTime(draft.time) &&
        draft.type.channel == draft.channel &&
        draft.caption.length <= CAPTION_LIMIT && draft.description.length <= CAPTION_LIMIT && draft.hashtags.length <= HASHTAG_LIMIT
    fun views(text: String): Long? = text.trim().takeIf { it.matches(Regex("[0-9]+")) }
        ?.toLongOrNull()?.takeIf { it in 0..MAX_VIEWS }
    fun daysUntil(date: LocalDate, today: LocalDate): Long = ChronoUnit.DAYS.between(today, date)
}
