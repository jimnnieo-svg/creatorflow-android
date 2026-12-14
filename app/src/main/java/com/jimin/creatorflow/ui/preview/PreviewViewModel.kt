package com.jimin.creatorflow.ui.preview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class PreviewUiState(
    val items: List<PreviewContent> = emptyList(),
    val filter: PreviewFilter = PreviewFilter(),
    val mode: PreviewMode = PreviewMode.READY,
) {
    val shownItems get() = if (mode == PreviewMode.EMPTY) emptyList() else items
    val filteredItems get() = PreviewRules.filter(shownItems, filter)
}
class PreviewViewModel : ViewModel() {
    private val source = PreviewSource()
    val items = source.items
    private val filter = MutableStateFlow(PreviewFilter())
    private val mode = MutableStateFlow(PreviewMode.READY)
    val state = combine(source.items, filter, mode, ::PreviewUiState)
        .stateIn(viewModelScope, SharingStarted.Eagerly, PreviewUiState(source.items.value))

    fun applyDraft(id: Long?, draft: EditorDraft) = source.applyDraft(id, draft)
    fun setContentStatus(id: Long, value: PreviewStatus) = source.setStatus(id, value)
    fun setViews(id: Long, text: String) = source.setViews(id, text)
    fun toggleTask(id: Long, taskId: Long, checked: Boolean) = source.toggleTask(id, taskId, checked)
    fun addTask(id: Long, name: String) = source.addTask(id, name)
    fun remove(id: Long) = source.remove(id)
    fun setQuery(value: String) { filter.update { it.copy(query = value) } }
    fun setChannel(value: PreviewChannel?) { filter.update { it.copy(channel = value) } }
    fun setStatus(value: PreviewStatus?) { filter.update { it.copy(status = value) } }
    fun clearFilters() { filter.value = PreviewFilter() }
    fun setMode(value: PreviewMode) { mode.value = value }
    fun reset(stress: Boolean = false) { source.resetFixtures(stress); mode.value = PreviewMode.READY }
}
