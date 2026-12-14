package com.jimin.creatorflow.ui.add

import androidx.lifecycle.ViewModel
import com.jimin.creatorflow.ui.preview.EditorDraft
import com.jimin.creatorflow.ui.preview.PreviewContent
import com.jimin.creatorflow.ui.preview.PreviewType
import com.jimin.creatorflow.ui.preview.ReminderSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class EditorViewModel : ViewModel() {
    private var initialized = false
    private var original = EditorDraft()
    private val _draft = MutableStateFlow(original)
    val draft = _draft.asStateFlow()
    val dirty get() = _draft.value != original
    fun initialize(content: PreviewContent?, defaults: ReminderSettings = ReminderSettings()) {
        if (initialized) return
        original = content?.let { EditorDraft(it.channel, it.type, it.title, it.targetDate.toString(), it.caption, it.hashtags, it.description, it.targetTime.toString(), it.media, it.reminders, it.scheduleSpecified) } ?: EditorDraft(reminders = defaults)
        _draft.value = original
        initialized = true
    }
    fun update(change: EditorDraft.() -> EditorDraft) {
        val changed = _draft.value.change()
        _draft.value = if (changed.type.channel == changed.channel) changed else changed.copy(type = PreviewType.forChannel(changed.channel).first())
    }
    fun markApplied() { original = _draft.value }
}
