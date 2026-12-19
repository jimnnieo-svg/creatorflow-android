package com.jimin.creatorflow.ui.preview

import android.app.Application
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jimin.creatorflow.CreatorFlowApp
import com.jimin.creatorflow.data.ChannelEntity
import com.jimin.creatorflow.ocr.Measurement
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import java.time.LocalDateTime

data class WorkspaceUiState(
    val items: List<PreviewContent> = emptyList(), val filter: PreviewFilter = PreviewFilter(),
    val mode: PreviewMode = PreviewMode.LOADING, val metrics: List<MetricRecord> = emptyList(), val clockTick: Long = 0,
) {
    val shownItems get() = items
    val filteredItems get() = PreviewRules.filter(items, filter)
}
class WorkspaceViewModel(application: Application) : AndroidViewModel(application) {
    val graph = (application as CreatorFlowApp).graph
    private val repo get() = graph.repository
    val items = MutableStateFlow<List<PreviewContent>>(emptyList())
    val channels = MutableStateFlow<List<ChannelEntity>>(emptyList())
    private val filter = MutableStateFlow(PreviewFilter())
    private val mode = MutableStateFlow(PreviewMode.LOADING)
    private val metrics = MutableStateFlow<List<MetricRecord>>(emptyList())
    private val tick = MutableStateFlow(0L)
    val error = MutableStateFlow<String?>(null)
    val homeDate = MutableStateFlow(LocalDate.now())
    val homeWeekStart = MutableStateFlow(LocalDate.now().with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY)))
    val reminderDefaults = MutableStateFlow(ReminderSettings(
        graph.settings.getBoolean("enabled", true), graph.settings.getStringSet("offsets", setOf("60", "0")).orEmpty()
            .mapNotNull { it.toIntOrNull() }.filter { it in PublishingRules.reminderOptions }.toSet()))
    private val growthFilter = MutableStateFlow(GrowthFilter())
    private val growthDashboardFilter = MutableStateFlow(GrowthDashboardFilter())
    val state = combine(items, filter, mode, metrics, tick) { data, selected, status, records, minute ->
        WorkspaceUiState(data, selected, status, records, minute)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, WorkspaceUiState())
    val growthState = combine(state, growthFilter) { workspace, selected -> GrowthUiState(selected, workspace.metrics, LocalDate.now(), workspace.mode) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, GrowthUiState())
    val growthDashboardState = combine(state, growthDashboardFilter) { workspace, selected ->
        GrowthDashboardState(selected.normalized(),workspace.metrics,LocalDate.now(),workspace.mode)
    }.stateIn(viewModelScope,SharingStarted.Eagerly,GrowthDashboardState())
    private var observer: Job? = null
    private var ticker: Job? = null
    init { retry() }
    fun pause() { ticker?.cancel(); ticker = null }
    fun retry() {
        observer?.cancel()
        observer = viewModelScope.launch {
            mode.value = PreviewMode.LOADING
            try {
                graph.awaitReady()
                coroutineScope {
                    launch { repo.contents.collect { items.value = it; mode.value = if (it.isEmpty()) PreviewMode.EMPTY else PreviewMode.READY } }
                    launch { repo.metrics.collect { metrics.value = it } }
                    launch { repo.channels.collect { channels.value = it } }
                }
            } catch (cancel: CancellationException) { throw cancel }
            catch (_: Exception) { mode.value = PreviewMode.ERROR; error.value = "저장된 데이터를 불러오지 못했습니다. 다시 시도해 주세요." }
        }
    }
    fun resume() {
        if (ticker?.isActive != true) ticker = viewModelScope.launch { while (isActive) { delay(60000); tick.value++ } }
        tick.value++; viewModelScope.launch(Dispatchers.IO) { runCatching {
        graph.awaitReady(); graph.reminders.reconcile()
        items.update { current -> current.map { item -> item.copy(media = item.media.map { m ->
            m.copy(access = if (graph.media.file(m) != null) MediaAccess.AVAILABLE else MediaAccess.UNAVAILABLE)
        }) } }
    } } }
    suspend fun <T> write(block: suspend () -> T): Result<T> = withContext(Dispatchers.IO) {
        try { graph.awaitReady(); Result.success(block()) }
        catch (cancel: CancellationException) { throw cancel }
        catch (e: Exception) { Result.failure(e) }
    }
    fun mutate(block: suspend () -> Unit) { viewModelScope.launch { write(block).onFailure { error.value = it.message ?: "저장하지 못했습니다. 다시 시도해 주세요." } } }
    suspend fun save(id: Long?, draft: EditorDraft) = write { repo.save(id, draft) }
    fun setContentStatus(id: Long, value: PreviewStatus) = mutate { repo.status(id, value) }
    suspend fun markPublished(id: Long, at: LocalDateTime, url: String, views: String) = write { repo.publish(id, at, url, views) }
    suspend fun setPublishedUrl(id: Long, value: String) = write { repo.url(id, value) }
    suspend fun setViews(id: Long, text: String) = write { repo.views(id, text) }
    fun toggleTask(id: Long, taskId: Long, checked: Boolean) = mutate { repo.toggleTask(id, taskId, checked) }
    suspend fun addTask(id: Long, name: String) = write { repo.addTask(id, name) }
    suspend fun remove(id: Long) = write { repo.remove(id) }
    suspend fun reset() = write { repo.resetSamples() }
    fun createSamples() = mutate { repo.createSamples() }
    private val preferencesWrites = Mutex()
    fun updateDefaults(value: ReminderSettings) {
        reminderDefaults.value = value
        viewModelScope.launch { preferencesWrites.withLock { write {
        graph.settings.edit(commit = true) {
            putBoolean("enabled", value.enabled)
            putStringSet("offsets", value.offsets.map(Int::toString).toSet())
        }
        }.onFailure { error.value = "기본 알림 설정을 저장하지 못했습니다." } } }
    }
    fun setQuery(value: String) { filter.update { it.copy(query = value.take(10000)) } }
    fun setChannel(value: PreviewChannel?) { filter.update { it.copy(channel = value) } }
    fun setStatus(value: PreviewStatus?) { filter.update { it.copy(status = value) } }
    fun setLibrarySection(value: LibrarySection) { filter.update { it.copy(librarySection = value, upcomingOnly = false) } }
    fun setLibraryFilter(value: PreviewFilter) { filter.update { value.copy(query = it.query) } }
    fun setPublicationRange(value: PublicationRange) { filter.update { it.copy(publicationRange = value) } }
    fun setPublicationDates(start: LocalDate, end: LocalDate) {
        filter.update { it.copy(publicationRange = PublicationRange.CUSTOM, publicationStart = start, publicationEnd = end) }
    }
    fun clearFilters() { filter.value = PreviewFilter() }
    fun setUpcomingOnly(value: Boolean) { filter.update { it.copy(upcomingOnly = value, channel = null, status = null) } }
    fun shiftHomeWeek(weeks: Long) {
        val next = homeWeekStart.value.plusWeeks(weeks)
        homeWeekStart.value = next
        homeDate.value = next
    }
    fun setGrowthChannel(value: PreviewChannel?) {
        growthFilter.update { it.copy(channel = value, kind = null, windowDays = null).normalized() }
        growthDashboardFilter.update { it.copy(channel=value,metric=GrowthMetric.VIEWS,kind=Measurement.defaultKind(GrowthMetric.VIEWS),windowDays=null,customStart=null,customEnd=null).normalized() }
    }
    fun setGrowthMetric(value: GrowthMetric) {
        growthFilter.update { it.copy(metric = value, kind = null, windowDays = null).normalized() }
        growthDashboardFilter.update { it.copy(metric=value,kind=Measurement.defaultKind(value),windowDays=null).normalized() }
    }
    fun setGrowthSeries(kind: com.jimin.creatorflow.ocr.MeasurementKind, days: Int?) {
        growthFilter.update { it.copy(kind=kind,windowDays=days) }
        growthDashboardFilter.update { it.copy(kind=kind,windowDays=days) }
    }
    fun setGrowthDays(value: Int) {
        growthFilter.update { it.copy(days = value).normalized() }
        if (value in setOf(7,30,90)) growthDashboardFilter.update { it.copy(days=value,customStart=null,customEnd=null) }
    }
    fun setDashboardChannel(value: PreviewChannel?) = growthDashboardFilter.update {
        it.copy(channel=value,metric=GrowthMetric.VIEWS,kind=Measurement.defaultKind(GrowthMetric.VIEWS),windowDays=null).normalized()
    }
    fun setDashboardMetric(value: GrowthMetric) = growthDashboardFilter.update {
        it.copy(metric=value,kind=Measurement.defaultKind(value),windowDays=null).normalized()
    }
    fun setDashboardDays(value: Int) = growthDashboardFilter.update { it.copy(days=value,customStart=null,customEnd=null).normalized() }
    fun setDashboardRange(start: LocalDate,end: LocalDate) = growthDashboardFilter.update {
        it.copy(customStart=start,customEnd=end).normalized()
    }
    fun setDashboardComparison(value: GrowthComparisonMode) = growthDashboardFilter.update { it.copy(comparison=value) }
    fun setDashboardBasis(kind: com.jimin.creatorflow.ocr.MeasurementKind,windowDays: Int? = null) = growthDashboardFilter.update {
        it.copy(kind=kind,windowDays=windowDays)
    }
}
