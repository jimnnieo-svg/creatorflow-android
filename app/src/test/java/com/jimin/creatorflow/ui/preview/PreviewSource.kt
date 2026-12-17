package com.jimin.creatorflow.ui.preview

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Ephemeral UI sandbox, deliberately separate from the future Room Repository. */
class PreviewSource(private val today: LocalDate = LocalDate.now()) {
    private val _items = MutableStateFlow(PreviewFixtures.examples(today))
    val items = _items.asStateFlow()
    private var nextId = 10000L

    fun applyDraft(id: Long?, draft: EditorDraft): Long? {
        if (!PreviewRules.validDraft(draft)) return null
        val previous = id?.let { value -> _items.value.find { it.id == value } }
        if (id != null && previous == null) return null
        val resultId = previous?.id ?: nextId++
        val content = PreviewContent(
            resultId, draft.channel, draft.type, draft.title.trim(), LocalDate.parse(draft.date),
            previous?.status ?: PreviewStatus.PLANNING,
            draft.caption, draft.hashtags, previous?.views ?: 0, previous?.tasks.orEmpty(), false,
            description = draft.description, targetTime = LocalTime.parse(draft.time),
            media = draft.media, reminders = draft.reminders, scheduleSpecified = draft.scheduleSpecified,
            timeZoneId = previous?.timeZoneId ?: java.time.ZoneId.systemDefault().id,
            publishedAt = previous?.publishedAt, publishedUrl = previous?.publishedUrl.orEmpty(),
        )
        _items.update { current -> if (previous == null) current + content else current.map { if (it.id == resultId) content else it } }
        return resultId
    }

    fun setStatus(id: Long, status: PreviewStatus) = change(id) { it.copy(status = status) }
    fun markPublished(id: Long, at: LocalDateTime, url: String): Boolean {
        if (!PreviewRules.validUrl(url) || _items.value.none { it.id == id }) return false
        change(id) { it.copy(status = PreviewStatus.PUBLISHED, publishedAt = at, publishedUrl = url.trim()) }
        return true
    }
    fun setPublishedUrl(id: Long, url: String): Boolean {
        if (!PreviewRules.validUrl(url)) return false
        change(id) { it.copy(publishedUrl = url.trim()) }
        return true
    }
    fun setViews(id: Long, text: String): Boolean {
        val views = PreviewRules.views(text) ?: return false
        if (_items.value.none { it.id == id && it.status == PreviewStatus.PUBLISHED }) return false
        change(id) { it.copy(views = views) }
        return true
    }
    fun toggleTask(contentId: Long, taskId: Long, checked: Boolean) = change(contentId) { content ->
        content.copy(tasks = content.tasks.map { if (it.id == taskId) it.copy(completed = checked) else it })
    }
    fun addTask(id: Long, name: String): Boolean {
        if (name.trim().isEmpty() || name.length > PreviewRules.TASK_LIMIT || _items.value.none { it.id == id }) return false
        change(id) { it.copy(tasks = it.tasks + PreviewTask((it.tasks.maxOfOrNull { task -> task.id } ?: 0) + 1, name.trim())) }
        return true
    }
    fun remove(id: Long) { _items.update { items -> items.filterNot { it.id == id } } }
    fun resetFixtures(stress: Boolean = false) {
        val fixtures = if (stress) PreviewFixtures.stress(today) else PreviewFixtures.examples(today)
        _items.update { current ->
            val edited = current.filterNot { it.isFixture }
            edited + fixtures.filterNot { sample -> edited.any { it.id == sample.id } }
        }
    }
    private fun change(id: Long, transform: (PreviewContent) -> PreviewContent) {
        _items.update { items -> items.map { if (it.id == id) transform(it).copy(isFixture = false) else it } }
    }
}
