package com.jimin.creatorflow.ui.preview

import java.time.LocalDate
import java.time.LocalDateTime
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
    val growthRecordsEnabled: Boolean = true,
) {
    val shownItems get() = if (mode == PreviewMode.EMPTY) emptyList() else items
    val metrics get() = if (growthRecordsEnabled) GrowthFixtures.records(shownItems, LocalDate.now()) else emptyList()
    val filteredItems get() = PreviewRules.filter(shownItems, filter)
}
class PreviewViewModel : ViewModel() {
    private val source = PreviewSource()
    val items = source.items
    private val filter = MutableStateFlow(PreviewFilter())
    private val mode = MutableStateFlow(PreviewMode.READY)
    val homeDate = MutableStateFlow(LocalDate.now())
    private val growthRecordsEnabled = MutableStateFlow(true)
    private val growthFilter = MutableStateFlow(GrowthFilter())
    val reminderDefaults = MutableStateFlow(ReminderSettings())
    val state = combine(source.items, filter, mode, growthRecordsEnabled, ::PreviewUiState)
        .stateIn(viewModelScope, SharingStarted.Eagerly, PreviewUiState(source.items.value))

    val growthState = combine(state, growthFilter) { state, selected -> GrowthUiState(selected, state.metrics) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, GrowthUiState(records = GrowthFixtures.records(source.items.value, LocalDate.now())))
    fun setGrowthChannel(value: PreviewChannel?) { growthFilter.update { it.copy(channel = value).normalized() } }
    fun setGrowthMetric(value: GrowthMetric) { growthFilter.update { it.copy(metric = value).normalized() } }
    fun setGrowthDays(value: Int) { growthFilter.update { it.copy(days = value).normalized() } }
    fun setGrowthRecordsEnabled(value: Boolean) { growthRecordsEnabled.value = value }
    fun updateDefaults(value: ReminderSettings) { reminderDefaults.value = value }
    fun markPublished(id: Long, at: LocalDateTime, url: String) = source.markPublished(id, at, url)
    fun setPublishedUrl(id: Long, url: String) = source.setPublishedUrl(id, url)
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
