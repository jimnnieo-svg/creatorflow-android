package com.jimin.creatorflow.ui.add

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jimin.creatorflow.AppGraph
import com.jimin.creatorflow.ui.preview.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// Fragment-scoped state survives rotation; imported files are staged in persistent internal storage.
class EditorViewModel : ViewModel() {
    private var initialized = false
    val loaded = MutableStateFlow(false)
    private var original = EditorDraft()
    private val _draft = MutableStateFlow(original)
    val draft = _draft.asStateFlow()
    val dirty get() = _draft.value != original
    val busy = MutableStateFlow(false)
    val message = MutableStateFlow<String?>(null)
    val saved = MutableStateFlow<Long?>(null)
    val importing = MutableStateFlow(false)
    val copiedBytes = MutableStateFlow(0L)
    private var importingJob: Job? = null
    private var graph: AppGraph? = null
    private val owned = mutableSetOf<String>()
    fun initialize(content: PreviewContent?, defaults: ReminderSettings = ReminderSettings()) {
        if (initialized) return
        original = content?.let { EditorDraft(it.channel, it.type, it.title, it.targetDate.toString(), it.caption,
            it.hashtags, it.description, it.targetTime.toString(), it.media, it.reminders, it.scheduleSpecified,
            it.revision, it.timeZoneId) } ?: EditorDraft(reminders = defaults)
        _draft.value = original; initialized = true; loaded.value = true
    }
    fun update(change: EditorDraft.() -> EditorDraft) {
        if (busy.value || importing.value) return
        val changed = _draft.value.change()
        _draft.value = if (changed.type.channel == changed.channel) changed else changed.copy(type = PreviewType.forChannel(changed.channel).first())
    }
    fun markApplied() { original = _draft.value }
    fun save(model: WorkspaceViewModel, id: Long?) {
        if (busy.value || importing.value) return
        busy.value = true
        viewModelScope.launch {
            model.save(id, draft.value).onSuccess {
                val kept = draft.value.media.mapNotNull { m -> m.localPath }.toSet()
                withContext(Dispatchers.IO) { (owned - kept).forEach(model.graph.media.files::remove) }
                owned.clear(); markApplied(); saved.value = it
            }.onFailure { message.value = it.message ?: "저장하지 못했습니다." }
            busy.value = false
        }
    }
    fun import(graph: AppGraph, uris: List<Uri>, thumbnail: Boolean = false, replacing: Long? = null) {
        if (busy.value || importing.value || uris.isEmpty()) return
        if (uris.size + draft.value.media.size - (if (replacing != null) 1 else 0) - (if (thumbnail) draft.value.media.count { it.isThumbnail } else 0) > 12) {
            message.value = "미디어는 최대12개까지 첨부할 수 있습니다."; return
        }
        this.graph = graph; importing.value = true; copiedBytes.value = 0
        importingJob = viewModelScope.launch {
            val added = mutableListOf<PreviewMedia>()
            try {
                uris.forEach { uri ->
                    val media = graph.media.import(uri, thumbnail) { copiedBytes.value = it }
                    // Already attached byte-identical selections are not silently duplicated.
                    if ((draft.value.media + added).any { it.digest != null && it.digest == media.digest && it.isThumbnail == media.isThumbnail && it.id != replacing }) {
                        withContext(Dispatchers.IO) { media.localPath?.let(graph.media.files::remove) }
                        error("이미 첨부한 파일입니다.")
                    }
                    added += media
                }
                owned += added.mapNotNull { it.localPath }
                val retained = draft.value.media.filterNot { it.id == replacing || thumbnail && it.isThumbnail }
                val next = if (replacing == null) retained + added else draft.value.media.flatMap { if (it.id == replacing) added else listOf(it) }
                _draft.value = _draft.value.copy(media = next)
            } catch (cancel: CancellationException) {
                withContext(NonCancellable + Dispatchers.IO) { added.mapNotNull { it.localPath }.forEach(graph.media.files::remove) }
                throw cancel
            } catch (e: Exception) {
                withContext(Dispatchers.IO) { added.mapNotNull { it.localPath }.forEach(graph.media.files::remove) }
                message.value = e.message ?: "파일을 가져오지 못했습니다. 접근 권한·형식·저장 공간을 확인해 주세요."
            } finally { importing.value = false }
        }
    }
    fun cancelImport() { importingJob?.cancel() }
    override fun onCleared() {
        val paths = owned.toList()
        graph?.let { g -> g.scope.launch { paths.forEach(g.media.files::remove) } }
        super.onCleared()
    }
}
