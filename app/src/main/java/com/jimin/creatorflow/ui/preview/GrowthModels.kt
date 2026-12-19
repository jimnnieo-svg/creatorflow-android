package com.jimin.creatorflow.ui.preview

import com.jimin.creatorflow.R
import java.time.LocalDate
import com.jimin.creatorflow.ocr.*

enum class GrowthMetric(val label: Int, val channel: PreviewChannel?) {
    VIEWS(R.string.metric_views, null),
    SUBSCRIBERS(R.string.metric_subscribers, PreviewChannel.YOUTUBE),
    FOLLOWERS(R.string.metric_followers, PreviewChannel.INSTAGRAM),
    NEIGHBORS(R.string.metric_neighbors, PreviewChannel.BLOG),
    WATCH_TIME(R.string.metric_watch_time, PreviewChannel.YOUTUBE),
    LIKES(R.string.metric_likes, null), COMMENTS(R.string.metric_comments, null),
    REACH(R.string.metric_reach, PreviewChannel.INSTAGRAM), SAVES(R.string.metric_saves, PreviewChannel.INSTAGRAM),
    SHARES(R.string.metric_shares, PreviewChannel.INSTAGRAM), VISITORS(R.string.metric_visitors, PreviewChannel.BLOG);
    fun supports(target: PreviewChannel) = when (this) {
        VIEWS -> true
        LIKES, COMMENTS -> target != PreviewChannel.BLOG
        else -> target == channel
    }
    companion object {
        fun forChannel(channel: PreviewChannel?) = entries.filter { it == VIEWS || it in setOf(SUBSCRIBERS,FOLLOWERS,NEIGHBORS) && it.channel == channel && channel != null }
        fun availableForChannel(channel: PreviewChannel?) = if (channel == null) listOf(VIEWS) else entries.filter { it.supports(channel) }
    }
}
enum class MetricSource { MANUAL, OCR, API }
data class MetricRecord(
    val channel: PreviewChannel, val date: LocalDate, val metric: GrowthMetric,
    val value: Long, val source: MetricSource = MetricSource.MANUAL, val isExample: Boolean = true,
    val id: Long = 0, val updatedAt: Long = 0,
    val kind: MeasurementKind = Measurement.defaultKind(metric), val unit: MetricUnit = MetricUnit.COUNT,
    val periodStart: String? = null, val periodEnd: String? = null, val estimated: Boolean = false,
    val rawNumberText: String = "",
) {
    val chartDate get() = if(kind in setOf(MeasurementKind.PERIOD_TOTAL,MeasurementKind.PERIOD_DELTA)) periodEnd?.let(LocalDate::parse)?:date else date
}
data class GrowthFilter(val channel: PreviewChannel? = null, val metric: GrowthMetric = GrowthMetric.VIEWS, val days: Int = 7, val kind: MeasurementKind? = null, val windowDays: Int? = null) {
    val resolvedKind get() = kind ?: Measurement.defaultKind(metric)
    fun normalized(): GrowthFilter = copy(
        metric = if (metric in GrowthMetric.availableForChannel(channel)) metric else GrowthMetric.VIEWS,
        days = if (days == 30) 30 else 7,
    )
}
data class ChartPoint(val date: LocalDate, val value: Long, val estimated: Boolean = false)
data class GrowthSummary(val latest: Long?, val change: Long?, val percent: Double?)
data class GrowthUiState(val filter: GrowthFilter = GrowthFilter(), val records: List<MetricRecord> = emptyList(),
    val today: LocalDate = LocalDate.now(), val mode: PreviewMode = PreviewMode.READY)
enum class GrowthComparisonMode { ACTUAL, RATE }
data class GrowthDashboardFilter(
    val channel: PreviewChannel? = null,
    val metric: GrowthMetric = GrowthMetric.VIEWS,
    val days: Int = 7,
    val customStart: LocalDate? = null,
    val customEnd: LocalDate? = null,
    val comparison: GrowthComparisonMode = GrowthComparisonMode.ACTUAL,
    val kind: MeasurementKind = Measurement.defaultKind(GrowthMetric.VIEWS),
    val windowDays: Int? = null,
) {
    val isCustom get() = customStart != null && customEnd != null
    fun range(today: LocalDate): ClosedRange<LocalDate> = if (isCustom) customStart!!..customEnd!! else today.minusDays(days - 1L)..today
    fun normalized(): GrowthDashboardFilter {
        val allowed = when (channel) {
            null -> listOf(GrowthMetric.VIEWS)
            PreviewChannel.YOUTUBE -> listOf(GrowthMetric.VIEWS,GrowthMetric.SUBSCRIBERS,GrowthMetric.WATCH_TIME)
            PreviewChannel.INSTAGRAM -> listOf(GrowthMetric.VIEWS,GrowthMetric.REACH,GrowthMetric.FOLLOWERS)
            PreviewChannel.BLOG -> listOf(GrowthMetric.VIEWS,GrowthMetric.VISITORS,GrowthMetric.NEIGHBORS)
        }
        val metric = metric.takeIf { it in allowed } ?: GrowthMetric.VIEWS
        val defaultKind = Measurement.defaultKind(metric)
        return copy(metric=metric,days=days.takeIf { it in setOf(7,30,90) } ?: 7,
            customStart=if (customStart != null && customEnd != null && customStart <= customEnd) customStart else null,
            customEnd=if (customStart != null && customEnd != null && customStart <= customEnd) customEnd else null,
            kind=kind.takeIf { it in setOf(MeasurementKind.CUMULATIVE_SNAPSHOT,MeasurementKind.POINT_IN_TIME,MeasurementKind.PERIOD_TOTAL,MeasurementKind.PERIOD_DELTA) } ?: defaultKind)
    }
}
data class GrowthDashboardState(
    val filter: GrowthDashboardFilter = GrowthDashboardFilter(),
    val records: List<MetricRecord> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val mode: PreviewMode = PreviewMode.LOADING,
)
object GrowthCalculator {
    fun matches(row: MetricRecord, filter: GrowthFilter) = row.kind == filter.resolvedKind &&
        (row.kind !in setOf(MeasurementKind.PERIOD_TOTAL,MeasurementKind.PERIOD_DELTA) ||
            filter.channel != null && Measurement.days(row.periodStart,row.periodEnd) == filter.windowDays) &&
        row.unit == if (filter.metric == GrowthMetric.WATCH_TIME) MetricUnit.DURATION_MS else MetricUnit.COUNT

    fun points(records: List<MetricRecord>, raw: GrowthFilter, today: LocalDate): List<ChartPoint> {
        val filter = raw.normalized()
        val start = today.minusDays(filter.days - 1L)
        val expected = filter.channel?.let { setOf(it) } ?: PreviewChannel.entries.toSet()
        return records.filter {
            it.metric == filter.metric && it.channel in expected && it.chartDate in start..today && matches(it,filter)
        }.groupBy { it.chartDate }.toSortedMap().mapNotNull { (date, rows) ->
            if (rows.size != expected.size || rows.map { it.channel }.toSet() != expected) null
            else ChartPoint(date, rows.sumOf { it.value }, rows.any { it.estimated })
        }
    }
    fun summary(records: List<MetricRecord>, raw: GrowthFilter, today: LocalDate): GrowthSummary {
        val filter = raw.normalized()
        val lastPoint = points(records, filter, today).lastOrNull() ?: return GrowthSummary(null, null, null)
        val latest = lastPoint.value
        if (filter.resolvedKind in setOf(MeasurementKind.PERIOD_TOTAL,MeasurementKind.PERIOD_DELTA)) {
            // Rolling windows are displayed as distinct observations, never summed or compared while overlapping.
            val rows = records.filter { it.channel == filter.channel && it.metric == filter.metric && matches(it,filter) }.sortedBy { it.periodEnd }
            val last = rows.lastOrNull() ?: return GrowthSummary(latest,null,null)
            val prior = rows.dropLast(1).lastOrNull { it.periodEnd != null && last.periodStart != null &&
                LocalDate.parse(it.periodEnd).plusDays(1).toString() == last.periodStart }
            return if (prior == null) GrowthSummary(latest,null,null) else GrowthSummary(latest,latest-prior.value,
                if (prior.value > 0) (latest-prior.value)*100.0/prior.value else null)
        }
        if (lastPoint.date != today) return GrowthSummary(latest, null, null)
        val baselineDate = today.minusDays(filter.days.toLong())
        val channels = filter.channel?.let { setOf(it) } ?: PreviewChannel.entries.toSet()
        val prior = records.filter { it.date == baselineDate && it.metric == filter.metric && it.channel in channels && matches(it,filter) }
        if (prior.size != channels.size || prior.map { it.channel }.toSet() != channels) return GrowthSummary(latest, null, null)
        val previous = prior.sumOf { it.value }
        return GrowthSummary(latest, latest - previous, if (previous > 0) (latest - previous) * 100.0 / previous else null)
    }
}
