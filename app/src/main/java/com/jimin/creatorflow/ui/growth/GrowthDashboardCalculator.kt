package com.jimin.creatorflow.ui.growth

import com.jimin.creatorflow.ocr.Measurement
import com.jimin.creatorflow.ocr.MeasurementKind
import com.jimin.creatorflow.ocr.MetricUnit
import com.jimin.creatorflow.ui.preview.GrowthComparisonMode
import com.jimin.creatorflow.ui.preview.GrowthDashboardFilter
import com.jimin.creatorflow.ui.preview.GrowthMetric
import com.jimin.creatorflow.ui.preview.MetricRecord
import com.jimin.creatorflow.ui.preview.PreviewChannel
import java.time.LocalDate

data class GrowthDashboardPoint(
    val date: LocalDate,
    val value: Double,
    val actualValue: Long,
    val estimated: Boolean,
)

data class GrowthDashboardSeries(
    val channel: PreviewChannel,
    val points: List<GrowthDashboardPoint>,
    val baselineDate: LocalDate?,
    val baselineValue: Long?,
    val latestDate: LocalDate?,
    val latestValue: Long?,
    val latestSource: String?,
)

data class GrowthDashboardResult(
    val range: ClosedRange<LocalDate>,
    val series: List<GrowthDashboardSeries>,
    val selectedDate: LocalDate?,
    val selectedValues: Map<PreviewChannel,Long>,
    val totalOnSelectedDate: Long?,
) {
    val hasData get() = series.any { it.points.isNotEmpty() }
}

/** Keeps each platform and each measurement basis separate; missing dates never become zeroes. */
object GrowthDashboardCalculator {
    private fun targetChannels(filter: GrowthDashboardFilter) = filter.channel?.let(::listOf) ?: PreviewChannel.entries

    fun availableKinds(records: List<MetricRecord>, filter: GrowthDashboardFilter): List<MeasurementKind> {
        val channels=targetChannels(filter).toSet()
        val found=records.asSequence().filter { it.metric==filter.metric && it.channel in channels }
            .map { it.kind }.toSet()
        val default=Measurement.defaultKind(filter.metric)
        return (listOf(default)+found.sortedBy { it.ordinal }).distinct()
    }

    fun availableWindows(records: List<MetricRecord>, filter: GrowthDashboardFilter): List<Int> {
        if (filter.kind !in setOf(MeasurementKind.PERIOD_TOTAL,MeasurementKind.PERIOD_DELTA)) return emptyList()
        val channels=targetChannels(filter).toSet()
        return records.asSequence().filter { it.metric==filter.metric && it.channel in channels && it.kind==filter.kind }
            .mapNotNull { Measurement.days(it.periodStart,it.periodEnd) }.distinct().sorted().toList()
    }

    fun availableMetrics(channel: PreviewChannel?) = when(channel) {
        null -> listOf(GrowthMetric.VIEWS)
        PreviewChannel.YOUTUBE -> listOf(GrowthMetric.VIEWS,GrowthMetric.SUBSCRIBERS,GrowthMetric.WATCH_TIME)
        PreviewChannel.INSTAGRAM -> listOf(GrowthMetric.VIEWS,GrowthMetric.REACH,GrowthMetric.FOLLOWERS)
        PreviewChannel.BLOG -> listOf(GrowthMetric.VIEWS,GrowthMetric.VISITORS,GrowthMetric.NEIGHBORS)
    }

    fun build(
        records: List<MetricRecord>, rawFilter: GrowthDashboardFilter, today: LocalDate,
        selectedDate: LocalDate? = null,
    ): GrowthDashboardResult {
        val filter=rawFilter.normalized()
        val range=filter.range(today)
        val channels=targetChannels(filter)
        val expectedUnit=if(filter.metric==GrowthMetric.WATCH_TIME) MetricUnit.DURATION_MS else MetricUnit.COUNT
        val kind=filter.kind
        val compatible=if(kind in setOf(MeasurementKind.PERIOD_TOTAL,MeasurementKind.PERIOD_DELTA)) filter.windowDays else null
        val grouped=channels.associateWith { channel ->
            records.asSequence().filter { row ->
                row.channel==channel && row.metric==filter.metric && row.kind==kind && row.unit==expectedUnit &&
                    (compatible==null || Measurement.days(row.periodStart,row.periodEnd)==compatible) &&
                    row.chartDate in range
            }.groupBy { it.chartDate }.mapValues { (_,sameDay) ->
                // Never sum multiple observations for one channel/date: select the latest revision.
                sameDay.maxWith(compareBy<MetricRecord> { it.updatedAt }.thenBy { it.id })
            }.toSortedMap()
        }
        val series=channels.map { channel ->
            val rows=grouped.getValue(channel)
            val baseline=rows.values.firstOrNull()
            val canCalculateRate=filter.comparison!=GrowthComparisonMode.RATE || baseline?.value?.let { it>0 }==true
            val points=if(!canCalculateRate) emptyList() else rows.map { (date,row) ->
                val display=if(filter.comparison==GrowthComparisonMode.RATE)
                    (row.value.toDouble()-baseline!!.value.toDouble())*100.0/baseline.value.toDouble()
                else row.value.toDouble()
                GrowthDashboardPoint(date,display,row.value,row.estimated)
            }
            val latest=rows.values.lastOrNull()
            GrowthDashboardSeries(channel,points,baseline?.chartDate,baseline?.value,latest?.chartDate,latest?.value,latest?.source?.name)
        }
        val allDates=grouped.values.flatMap { it.keys }.distinct().sorted()
        val commonDate=allDates.lastOrNull { date -> channels.all { grouped.getValue(it).containsKey(date) } }
        val requestedDate=selectedDate?.takeIf { it in range }
        val selection=requestedDate ?: commonDate ?: allDates.lastOrNull()
        val selectedValues=selection?.let { date -> grouped.mapNotNull { (channel,rows) -> rows[date]?.let { channel to it.value } }.toMap() }.orEmpty()
        val total=if(filter.channel==null && filter.metric==GrowthMetric.VIEWS && filter.comparison==GrowthComparisonMode.ACTUAL &&
            selection!=null && channels.all { selectedValues.containsKey(it) })
            channels.sumOf { selectedValues.getValue(it) } else null
        return GrowthDashboardResult(range,series,selection,selectedValues,total)
    }

    fun latestMetric(records: List<MetricRecord>, channel: PreviewChannel, metric: GrowthMetric): MetricRecord? =
        records.asSequence().filter { it.channel==channel && it.metric==metric }
            .maxWithOrNull(compareBy<MetricRecord> { it.chartDate }.thenBy { it.updatedAt }.thenBy { it.id })
}
