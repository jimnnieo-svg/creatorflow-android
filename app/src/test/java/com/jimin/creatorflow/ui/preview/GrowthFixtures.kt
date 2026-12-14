package com.jimin.creatorflow.ui.preview
import java.time.LocalDate
/** Deterministic cumulative snapshots derived from the same UI content source. */
object GrowthFixtures {
    fun records(items: List<PreviewContent>, today: LocalDate): List<MetricRecord> =
        PreviewChannel.entries.flatMap { channel ->
            val views = items.filter { it.channel == channel }.sumOf { it.views }
            val audience = if (views == 0L) 0 else views / 12 + 120
            val metric = GrowthMetric.forChannel(channel).last()
            (0..60).flatMap { day ->
                val date = today.minusDays(60L - day)
                listOf(
                    MetricRecord(channel, date, GrowthMetric.VIEWS, views * (30 + day * 70 / 60) / 100),
                    MetricRecord(channel, date, metric, audience * (70 + day * 30 / 60) / 100),
                )
            }
        }
}
