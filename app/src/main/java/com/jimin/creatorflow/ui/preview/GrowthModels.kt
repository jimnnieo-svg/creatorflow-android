package com.jimin.creatorflow.ui.preview

import com.jimin.creatorflow.R
import java.time.LocalDate

enum class GrowthMetric(val label: Int, val channel: PreviewChannel?) {
    VIEWS(R.string.metric_views, null),
    SUBSCRIBERS(R.string.metric_subscribers, PreviewChannel.YOUTUBE),
    FOLLOWERS(R.string.metric_followers, PreviewChannel.INSTAGRAM),
    NEIGHBORS(R.string.metric_neighbors, PreviewChannel.BLOG);
    companion object {
        fun forChannel(channel: PreviewChannel?) = entries.filter { it == VIEWS || channel != null && it.channel == channel }
    }
}
enum class MetricSource { MANUAL, OCR }
data class MetricRecord(
    val channel: PreviewChannel, val date: LocalDate, val metric: GrowthMetric,
    val value: Long, val source: MetricSource = MetricSource.MANUAL, val isExample: Boolean = true,
    val id: Long = 0, val updatedAt: Long = 0,
)
data class GrowthFilter(val channel: PreviewChannel? = null, val metric: GrowthMetric = GrowthMetric.VIEWS, val days: Int = 7) {
    fun normalized(): GrowthFilter = copy(
        metric = if (metric in GrowthMetric.forChannel(channel)) metric else GrowthMetric.VIEWS,
        days = if (days == 30) 30 else 7,
    )
}
data class ChartPoint(val date: LocalDate, val value: Long)
data class GrowthSummary(val latest: Long?, val change: Long?, val percent: Double?)
data class GrowthUiState(val filter: GrowthFilter = GrowthFilter(), val records: List<MetricRecord> = emptyList(),
    val today: LocalDate = LocalDate.now(), val mode: PreviewMode = PreviewMode.READY)
object GrowthCalculator {
    fun points(records: List<MetricRecord>, raw: GrowthFilter, today: LocalDate): List<ChartPoint> {
        val filter = raw.normalized()
        val start = today.minusDays(filter.days - 1L)
        val expected = filter.channel?.let { setOf(it) } ?: PreviewChannel.entries.toSet()
        return records.filter {
            it.metric == filter.metric && it.channel in expected && it.date in start..today
        }.groupBy { it.date }.toSortedMap().mapNotNull { (date, rows) ->
            if (rows.size != expected.size || rows.map { it.channel }.toSet() != expected) null
            else ChartPoint(date, rows.sumOf { it.value })
        }
    }
    fun summary(records: List<MetricRecord>, raw: GrowthFilter, today: LocalDate): GrowthSummary {
        val filter = raw.normalized()
        val lastPoint = points(records, filter, today).lastOrNull() ?: return GrowthSummary(null, null, null)
        val latest = lastPoint.value
        if (lastPoint.date != today) return GrowthSummary(latest, null, null)
        val baselineDate = today.minusDays(filter.days.toLong())
        val channels = filter.channel?.let { setOf(it) } ?: PreviewChannel.entries.toSet()
        val prior = records.filter { it.date == baselineDate && it.metric == filter.metric && it.channel in channels }
        if (prior.size != channels.size || prior.map { it.channel }.toSet() != channels) return GrowthSummary(latest, null, null)
        val previous = prior.sumOf { it.value }
        return GrowthSummary(latest, latest - previous, if (previous > 0) (latest - previous) * 100.0 / previous else null)
    }
}
