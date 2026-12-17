package com.jimin.creatorflow.ui.growth

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.FragmentGrowthInsightsBinding
import com.jimin.creatorflow.databinding.ItemGrowthHeaderBinding
import com.jimin.creatorflow.ui.adapter.SingleBindingAdapter
import com.jimin.creatorflow.ui.adapter.StateAdapter
import com.jimin.creatorflow.ui.adapter.previewModeState
import com.jimin.creatorflow.ui.common.*
import com.jimin.creatorflow.ui.preview.*
import java.time.LocalDate
import com.jimin.creatorflow.ocr.*
import com.google.android.material.snackbar.Snackbar

class GrowthInsightsFragment : BindingFragment<FragmentGrowthInsightsBinding>(FragmentGrowthInsightsBinding::inflate) {
    private val model: WorkspaceViewModel by activityViewModels()
    private val header = SingleBindingAdapter(ItemGrowthHeaderBinding::inflate)
    private var dialog: AlertDialog? = null
    private val loadingState = StateAdapter()
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.growthList.layoutManager = LinearLayoutManager(requireContext())
        binding.growthList.adapter = sections(header, loadingState)
        collectStarted {
            model.growthState.collect { state ->
                val today = state.today
                loadingState.render(previewModeState(state.mode, model::retry))
                val filter = state.filter
                val summary = GrowthCalculator.summary(state.records, filter, today)
                val points = GrowthCalculator.points(state.records, filter, today)
                header.render { h ->
                    choiceChips(h.channelFilters, listOf(null) + PreviewChannel.entries, filter.channel,
                        { requireContext().channelFilterLabel(it) }, model::setGrowthChannel)
                    choiceChips(h.metricFilters, GrowthMetric.availableForChannel(filter.channel), filter.metric,
                        { getString(it.label) }, model::setGrowthMetric)
                    choiceChips(h.periodFilters, listOf(7, 30), filter.days,
                        { getString(if (it == 7) R.string.days_7 else R.string.days_30) }, model::setGrowthDays)
                    val defaultSeries=Measurement.defaultKind(filter.metric) to null
                    val series=(listOf(defaultSeries)+state.records.filter { it.channel==filter.channel && it.metric==filter.metric }.map { it.kind to Measurement.days(it.periodStart,it.periodEnd) }).distinct()
                    choiceChips(h.seriesFilters,series,filter.resolvedKind to filter.windowDays,
                        { if(it.second==null)getString(it.first.label())else getString(R.string.ocr_series_format,getString(it.first.label()),it.second) },
                        { model.setGrowthSeries(it.first,it.second) })
                    h.openOcr.isEnabled=state.mode==PreviewMode.READY||state.mode==PreviewMode.EMPTY
                    h.openOcr.setOnClickListener { requireActivity().showOcr() }
                    h.primaryLabel.setText(filter.metric.label)
                    h.primaryValue.text = requireContext().metricNumber(summary.latest,if(filter.metric==GrowthMetric.WATCH_TIME)MetricUnit.DURATION_MS else MetricUnit.COUNT)
                    if(points.lastOrNull()?.estimated==true)h.primaryValue.text=getString(R.string.ocr_estimated_value,h.primaryValue.text)
                    h.primaryChange.text = requireContext().growthChange(summary, filter.days)
                    if (filter.channel == null) {
                        h.secondaryLabel.setText(R.string.all_channels)
                        h.secondaryValue.text = getString(R.string.growth_channels, PreviewChannel.entries.size)
                        h.secondaryChange.setText(R.string.growth_channels_note)
                    } else {
                        val other = if (filter.metric == GrowthMetric.VIEWS) GrowthMetric.forChannel(filter.channel).last() else GrowthMetric.VIEWS
                        val second = GrowthCalculator.summary(state.records, filter.copy(metric = other,kind=null,windowDays=null), today)
                        h.secondaryLabel.setText(other.label)
                        h.secondaryValue.text = requireContext().previewNumber(second.latest)
                        if(GrowthCalculator.points(state.records,filter.copy(metric=other,kind=null,windowDays=null),today).lastOrNull()?.estimated==true)h.secondaryValue.text=getString(R.string.ocr_estimated_value,h.secondaryValue.text)
                        h.secondaryChange.text = requireContext().growthChange(second, filter.days)
                    }
                    h.chartTitle.text = getString(R.string.period_chart_title, filter.days, getString(filter.metric.label))
                    h.chart.submit(points, getString(filter.metric.label),filter.resolvedKind in setOf(MeasurementKind.PERIOD_TOTAL,MeasurementKind.PERIOD_DELTA),if(filter.metric==GrowthMetric.WATCH_TIME)MetricUnit.DURATION_MS else MetricUnit.COUNT)
                    h.chartEmpty.isVisible = points.isEmpty()
                    h.chartEmpty.setText(R.string.growth_empty_body)
                    h.addMetric.isEnabled = state.mode == PreviewMode.READY || state.mode == PreviewMode.EMPTY
                    h.manageMetrics.isEnabled = h.addMetric.isEnabled
                    h.addMetric.setOnClickListener { editMetric(model) }
                    h.manageMetrics.setOnClickListener { manageRecords(state.records) }
                    val recent = state.records.filter { it.metric == filter.metric &&
                        (filter.channel == null || it.channel == filter.channel) && GrowthCalculator.matches(it,filter) && it.date in today.minusDays(filter.days - 1L)..today }
                        .sortedByDescending { it.date }.take(4)
                    h.recentRecords.text = recent.joinToString("\n\n") {
                        getString(R.string.ocr_record_format,getString(it.channel.label),it.date.toString(),getString(it.metric.label),requireContext().metricNumber(it.value,it.unit),it.source.name,if(it.estimated)getString(R.string.ocr_estimated)else "")
                    }.ifBlank { getString(R.string.growth_empty_title) }
                }
            }
        }
    }
    private fun manageRecords(records: List<MetricRecord>) {
        if (records.isEmpty()) { editMetric(model); return }
        val sorted = records.sortedByDescending { it.date }
        dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.manage_metrics)
            .setItems(sorted.map { "${getString(it.channel.label)} · ${it.date} · ${getString(it.metric.label)} ${it.value}" }.toTypedArray()) { _, index ->
                val record = sorted[index]
                dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.metric_editor)
                    .setItems(arrayOf(getString(R.string.edit_heading), getString(R.string.delete_content))) { _, action ->
                        if (action == 0) {
                            if(record.kind!=Measurement.defaultKind(record.metric)||record.unit!=MetricUnit.COUNT||record.metric !in GrowthMetric.forChannel(record.channel)) {
                                Snackbar.make(requireView(),R.string.ocr_edit_via_capture,Snackbar.LENGTH_LONG).show();requireActivity().showOcr()
                            } else editMetric(model, record)
                        }
                        else dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.delete_title).setMessage(R.string.metric_delete_body)
                            .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.confirm) { _, _ ->
                                model.mutate { model.graph.repository.deleteMetric(record) }
                            }.show()
                    }.show()
            }.show()
    }
    override fun onDestroyView() { dialog?.dismiss(); dialog = null; binding.growthList.adapter = null; super.onDestroyView() }
}
