package com.jimin.creatorflow.ui.growth

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.FragmentGrowthInsightsBinding
import com.jimin.creatorflow.databinding.ItemGrowthHeaderBinding
import com.jimin.creatorflow.ui.adapter.SingleBindingAdapter
import com.jimin.creatorflow.ui.common.*
import com.jimin.creatorflow.ui.preview.*
import java.time.LocalDate

class GrowthInsightsFragment : BindingFragment<FragmentGrowthInsightsBinding>(FragmentGrowthInsightsBinding::inflate) {
    private val model: PreviewViewModel by activityViewModels()
    private val header = SingleBindingAdapter(ItemGrowthHeaderBinding::inflate)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.growthList.layoutManager = LinearLayoutManager(requireContext())
        binding.growthList.adapter = sections(header)
        collectStarted {
            model.growthState.collect { state ->
                val today = LocalDate.now()
                val filter = state.filter
                val summary = GrowthCalculator.summary(state.records, filter, today)
                val points = GrowthCalculator.points(state.records, filter, today)
                header.render { h ->
                    choiceChips(h.channelFilters, listOf(null) + PreviewChannel.entries, filter.channel,
                        { requireContext().channelFilterLabel(it) }, model::setGrowthChannel)
                    choiceChips(h.metricFilters, GrowthMetric.forChannel(filter.channel), filter.metric,
                        { getString(it.label) }, model::setGrowthMetric)
                    choiceChips(h.periodFilters, listOf(7, 30), filter.days,
                        { getString(if (it == 7) R.string.days_7 else R.string.days_30) }, model::setGrowthDays)
                    h.primaryLabel.setText(filter.metric.label)
                    h.primaryValue.text = requireContext().previewNumber(summary.latest)
                    h.primaryChange.text = requireContext().growthChange(summary, filter.days)
                    if (filter.channel == null) {
                        h.secondaryLabel.setText(R.string.all_channels)
                        h.secondaryValue.text = getString(R.string.growth_channels, PreviewChannel.entries.size)
                        h.secondaryChange.setText(R.string.growth_channels_note)
                    } else {
                        val other = if (filter.metric == GrowthMetric.VIEWS) GrowthMetric.forChannel(filter.channel).last() else GrowthMetric.VIEWS
                        val second = GrowthCalculator.summary(state.records, filter.copy(metric = other), today)
                        h.secondaryLabel.setText(other.label)
                        h.secondaryValue.text = requireContext().previewNumber(second.latest)
                        h.secondaryChange.text = requireContext().growthChange(second, filter.days)
                    }
                    h.chartTitle.text = getString(R.string.period_chart_title, filter.days, getString(filter.metric.label))
                    h.chart.submit(points, getString(filter.metric.label))
                    h.chartEmpty.isVisible = points.isEmpty()
                    h.chartEmpty.setText(R.string.growth_empty_body)
                    h.restoreRecords.isVisible = points.isEmpty()
                    h.restoreRecords.setOnClickListener { model.setGrowthRecordsEnabled(true) }
                    val recent = state.records.filter { it.metric == filter.metric &&
                        (filter.channel == null || it.channel == filter.channel) && it.date in today.minusDays(filter.days - 1L)..today }
                        .sortedByDescending { it.date }.take(4)
                    h.recentRecords.text = recent.joinToString("\n\n") {
                        getString(R.string.growth_recent_format, getString(it.channel.label), it.date.toString(), getString(it.metric.label), requireContext().previewNumber(it.value))
                    }.ifBlank { getString(R.string.growth_empty_title) }
                }
            }
        }
    }
    override fun onDestroyView() { binding.growthList.adapter = null; super.onDestroyView() }
}
