package com.jimin.creatorflow.ui.growth

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.view.isEmpty
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.FragmentGrowthInsightsBinding
import com.jimin.creatorflow.databinding.ItemGrowthHeaderBinding
import com.jimin.creatorflow.ocr.*
import com.jimin.creatorflow.ui.adapter.SingleBindingAdapter
import com.jimin.creatorflow.ui.adapter.StateAdapter
import com.jimin.creatorflow.ui.adapter.previewModeState
import com.jimin.creatorflow.ui.common.*
import com.jimin.creatorflow.ui.preview.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private data class RangeChoice(val days: Int?, val custom: Boolean = false)

class GrowthInsightsFragment : BindingFragment<FragmentGrowthInsightsBinding>(FragmentGrowthInsightsBinding::inflate) {
    private val model: WorkspaceViewModel by activityViewModels()
    private val header=SingleBindingAdapter(ItemGrowthHeaderBinding::inflate)
    private val loadingState=StateAdapter()
    private var dialog: AlertDialog?=null
    private var selectedDate: LocalDate?=null
    private var visibleChannels: Set<PreviewChannel>?=null
    private var latestState: GrowthDashboardState?=null
    private var lastCards: ItemGrowthHeaderBinding?=null

    override fun onViewCreated(view: View,savedInstanceState: Bundle?) {
        binding.growthList.layoutManager=LinearLayoutManager(requireContext())
        binding.growthList.adapter=sections(header,loadingState)
        collectStarted {
            model.growthDashboardState.collect { state ->
                latestState=state
                loadingState.render(previewModeState(state.mode,model::retry))
                header.render { h -> lastCards=h;renderDashboard(h,state) }
            }
        }
    }

    private fun renderDashboard(h: ItemGrowthHeaderBinding,state: GrowthDashboardState) {
        val filter=state.filter.normalized()
        val calculator=GrowthDashboardCalculator
        val channels=filter.channel?.let(::listOf)?:PreviewChannel.entries
        if(visibleChannels==null) visibleChannels=channels.toSet()
        else visibleChannels=visibleChannels!!.intersect(channels.toSet())
        choiceChips(h.channelFilters,listOf<PreviewChannel?>(null)+PreviewChannel.entries,filter.channel,
            { requireContext().channelFilterLabel(it) },model::setDashboardChannel)
        val ranges=listOf(RangeChoice(7),RangeChoice(30),RangeChoice(90),RangeChoice(null,true))
        val selectedRange=if(filter.isCustom)RangeChoice(null,true)else RangeChoice(filter.days)
        choiceChips(h.periodFilters,ranges,selectedRange,{ choice ->
            if(choice.custom) getString(R.string.growth_custom_range)
            else getString(when(choice.days) { 7->R.string.days_7;30->R.string.days_30;else->R.string.days_90 })
        }) { choice -> if(!choice.custom) model.setDashboardDays(requireNotNull(choice.days)) else showDateRangePicker(filter) }
        h.customRange.isVisible = filter.isCustom
        h.customRange.text=if(filter.isCustom)getString(R.string.growth_date_range_format,filter.customStart.toString(),filter.customEnd.toString()) else getString(R.string.growth_custom_range)
        h.customRange.setOnClickListener { showDateRangePicker(filter) }

        val metrics=calculator.availableMetrics(filter.channel)
        h.metricFiltersLabel.isVisible = metrics.size > 1
        h.metricFilters.isVisible = metrics.size > 1
        choiceChips(h.metricFilters,metrics,filter.metric,{ getString(it.label) },model::setDashboardMetric)
        choiceChips(h.comparisonFilters,GrowthComparisonMode.entries,filter.comparison,
            { getString(if(it==GrowthComparisonMode.ACTUAL)R.string.growth_mode_actual else R.string.growth_mode_rate) },model::setDashboardComparison)

        val kinds=calculator.availableKinds(state.records,filter)
        choiceChips(h.basisFilters,kinds,filter.kind,{ getString(when(it) {
            MeasurementKind.PERIOD_TOTAL -> R.string.growth_basis_period_total
            MeasurementKind.PERIOD_DELTA -> R.string.growth_basis_period_delta
            else -> R.string.growth_basis_snapshot
        }) }) { kind ->
            val windows=calculator.availableWindows(state.records,filter.copy(kind=kind))
            model.setDashboardBasis(kind,windows.firstOrNull())
        }
        val periodKind=filter.kind in setOf(MeasurementKind.PERIOD_TOTAL,MeasurementKind.PERIOD_DELTA)
        h.windowFilterSection.isVisible=periodKind
        val windows=calculator.availableWindows(state.records,filter)
        val effectiveWindow=filter.windowDays?.takeIf { it in windows } ?: windows.firstOrNull()
        if(periodKind && windows.isNotEmpty() && filter.windowDays != effectiveWindow) model.setDashboardBasis(filter.kind,effectiveWindow)
        if(periodKind && windows.isNotEmpty()) choiceChips(h.windowFilters,windows,effectiveWindow,
            { getString(R.string.growth_period_days,it) }) { model.setDashboardBasis(filter.kind,it) }
        else h.windowFilters.removeAllViews()
        val effectiveFilter=if(periodKind && effectiveWindow!=null) filter.copy(windowDays=effectiveWindow) else filter
        val result=calculator.build(state.records,effectiveFilter,state.today,selectedDate)
        selectedDate=result.selectedDate

        h.openOcr.isEnabled=state.mode==PreviewMode.READY||state.mode==PreviewMode.EMPTY
        h.openOcr.setOnClickListener { requireActivity().showOcr() }
        h.addMetric.isEnabled=h.openOcr.isEnabled
        h.addMetric.setOnClickListener { editMetric(model) }
        h.manageMetrics.isEnabled=h.openOcr.isEnabled
        h.manageMetrics.setOnClickListener { manageRecords(state.records) }

        val unit=if(filter.metric==GrowthMetric.WATCH_TIME)MetricUnit.DURATION_MS else MetricUnit.COUNT
        val dateFormat=java.time.format.DateTimeFormatter.ofPattern("M/d")
        val rangeLabel=getString(R.string.growth_date_range_format,result.range.start.format(dateFormat),result.range.endInclusive.format(dateFormat))
        h.chartTitle.text=getString(R.string.growth_chart_title,rangeLabel,getString(filter.metric.label))
        h.comparisonNote.setText(if(filter.comparison==GrowthComparisonMode.RATE)R.string.growth_rate_explanation else R.string.growth_actual_explanation)
        h.metricCompareNote.isVisible=filter.metric==GrowthMetric.VIEWS && filter.channel==null
        h.totalExplanation.isVisible=filter.metric==GrowthMetric.VIEWS && filter.channel==null && filter.comparison==GrowthComparisonMode.ACTUAL
        h.totalSummary.isVisible=h.totalExplanation.isVisible
        h.basisLabel.isVisible=kinds.size>1 || filter.kind !in setOf(Measurement.defaultKind(filter.metric))
        h.basisFilters.isVisible=h.basisLabel.isVisible

        renderSummary(h,state,result,unit)
        renderLegend(h,channels,result,effectiveFilter,unit)
        val shownSeries=result.series.filter { it.channel in visibleChannels.orEmpty() }
        h.comparisonChart.submit(shownSeries,result.range.start,result.range.endInclusive,selectedDate,effectiveFilter.comparison,unit)
        h.comparisonChart.onDateSelected={ date ->
            selectedDate=date
            latestState?.let { current -> lastCards?.let { renderDashboard(it,current) } }
        }
        val rateWithoutBaseline=filter.comparison==GrowthComparisonMode.RATE && result.series.all { it.baselineValue==null || it.baselineValue==0L }
        val noWindow=periodKind && filter.windowDays !in windows
        h.chartEmpty.isVisible=!result.hasData
        h.comparisonChart.isVisible=result.hasData
        h.chartEmpty.layoutParams = h.chartEmpty.layoutParams.apply {
            height = if (result.hasData) resources.getDimensionPixelSize(R.dimen.space_8)
                else resources.getDimensionPixelSize(R.dimen.chart_empty_height)
        }
        h.chartEmpty.setText(when {
            state.mode==PreviewMode.ERROR -> R.string.growth_empty_body
            noWindow -> R.string.growth_period_mismatch
            rateWithoutBaseline -> R.string.growth_no_comparable_rate
            else -> R.string.growth_no_records_for_range
        })
        renderSelection(h,result,filter,unit)
        renderChannelDetails(h,state.records,channels)
        renderHistory(h,state.records,state.today)
    }

    private fun renderSummary(h: ItemGrowthHeaderBinding,state: GrowthDashboardState,result: GrowthDashboardResult,unit: MetricUnit) {
        h.channelSummary.removeAllViews()
        result.series.forEach { series ->
            val color=ContextCompat.getColor(requireContext(),channelColor(series.channel))
            val latestPoint=series.points.lastOrNull()
            val value=when {
                latestPoint==null -> "—"
                state.filter.comparison==GrowthComparisonMode.RATE -> formatRate(latestPoint.value)
                else -> requireContext().metricNumber(latestPoint.actualValue,unit)
            }
            val date=latestPoint?.date?.toString()?:getString(R.string.growth_no_records_for_range)
            val row=TextView(requireContext()).apply {
                layoutParams=LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT)
                text=getString(R.string.growth_channel_latest_source,getString(series.channel.label),date,value,
                    series.latestSource?.let { getString(R.string.growth_latest_source,it,date) }.orEmpty())
                setTextColor(color);textSize=15f;setPadding(0,resources.getDimensionPixelSize(R.dimen.space_8),0,resources.getDimensionPixelSize(R.dimen.space_8))
                contentDescription=text
            }
            h.channelSummary.addView(row)
            if(state.filter.comparison==GrowthComparisonMode.RATE && series.baselineDate!=null) {
                val baseline=TextView(requireContext()).apply {
                    layoutParams=LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT)
                    text=getString(R.string.growth_channel_baseline,series.baselineDate.toString(),requireContext().metricNumber(series.baselineValue,unit))
                    setTextColor(ContextCompat.getColor(requireContext(),R.color.cf_text_secondary));textSize=12f
                    setPadding(resources.getDimensionPixelSize(R.dimen.space_16),0,0,resources.getDimensionPixelSize(R.dimen.space_4))
                };h.channelSummary.addView(baseline)
            }
        }
        if(state.filter.channel==null && state.filter.metric==GrowthMetric.VIEWS && state.filter.comparison==GrowthComparisonMode.ACTUAL) {
            val date=result.selectedDate
            h.totalSummary.text=if(result.totalOnSelectedDate!=null && date!=null)
                getString(R.string.growth_total_selected,requireContext().metricNumber(result.totalOnSelectedDate,MetricUnit.COUNT))+" · "+date
            else getString(R.string.growth_total_unavailable)
        }
    }

    private fun renderLegend(h: ItemGrowthHeaderBinding,channels: List<PreviewChannel>,result: GrowthDashboardResult,
        filter: GrowthDashboardFilter,unit: MetricUnit) {
        val old=(0 until h.chartLegend.childCount).mapNotNull { index ->
            val child=h.chartLegend.getChildAt(index)
            val channel=child.tag as? PreviewChannel
            val checked=(child as? Chip)?.isChecked
            if(channel!=null && checked!=null) channel to checked else null
        }.toMap()
        h.chartLegend.removeAllViews()
        channels.forEach { channel ->
            val checked=old[channel]?: (channel in visibleChannels.orEmpty())
            val symbol=when(channel) { PreviewChannel.YOUTUBE->"●";PreviewChannel.INSTAGRAM->"■";PreviewChannel.BLOG->"◆" }
            h.chartLegend.addView(Chip(requireContext()).apply {
                tag=channel;text=getString(R.string.growth_legend_label,symbol,getString(channel.label));isCheckable=true;isChecked=checked
                setTextColor(ContextCompat.getColor(requireContext(),channelColor(channel)))
                contentDescription=getString(R.string.growth_legend_accessibility,getString(channel.label),if(checked)getString(R.string.visible)else getString(R.string.hidden))
                setOnCheckedChangeListener { _,shown ->
                    visibleChannels=visibleChannels.orEmpty().toMutableSet().also { if(shown)it.add(channel) else it.remove(channel) }
                    val series=result.series.filter { it.channel in visibleChannels.orEmpty() }
                    h.comparisonChart.submit(series,result.range.start,result.range.endInclusive,selectedDate,filter.comparison,unit)
                    h.chartEmpty.isVisible=series.none { it.points.isNotEmpty() }
                }
            })
        }
    }

    private fun renderSelection(h: ItemGrowthHeaderBinding,result: GrowthDashboardResult,filter: GrowthDashboardFilter,unit: MetricUnit) {
        h.selectedValues.removeAllViews()
        val date=result.selectedDate
        h.selectedDate.isVisible=result.hasData
        h.selectedValues.isVisible=result.hasData
        if(date==null) { h.selectedDate.text=getString(R.string.growth_empty_title);return }
        h.selectedDate.text=getString(R.string.growth_selected_date,date.toString())
        result.series.forEach { series ->
            val point=series.points.firstOrNull { it.date==date }
            val line=if(point==null)getString(R.string.growth_selected_missing,getString(series.channel.label)) else {
                val value=if(filter.comparison==GrowthComparisonMode.RATE)formatRate(point.value) else requireContext().metricNumber(point.actualValue,unit)
                getString(R.string.growth_selected_value,getString(series.channel.label),value)
            }
            h.selectedValues.addView(TextView(requireContext()).apply {
                text=line;setTextColor(ContextCompat.getColor(requireContext(),channelColor(series.channel)));textSize=14f
                setPadding(0,resources.getDimensionPixelSize(R.dimen.space_4),0,resources.getDimensionPixelSize(R.dimen.space_4))
            })
        }
    }

    private fun renderChannelDetails(h: ItemGrowthHeaderBinding,records: List<MetricRecord>,channels: List<PreviewChannel>) {
        h.channelDetails.removeAllViews()
        channels.forEach { channel ->
            val rows=GrowthDashboardCalculator.availableMetrics(channel).mapNotNull { metric ->
                GrowthDashboardCalculator.latestMetric(records,channel,metric)?.let { metric to it }
            }
            if(rows.isEmpty()) return@forEach
            h.channelDetails.addView(TextView(requireContext()).apply {
                text=getString(channel.label);setTextColor(ContextCompat.getColor(requireContext(),channelColor(channel)))
                textSize=16f;setPadding(0,resources.getDimensionPixelSize(R.dimen.space_12),0,resources.getDimensionPixelSize(R.dimen.space_4))
            })
            rows.forEach { (metric,row) ->
                val unit=if(metric==GrowthMetric.WATCH_TIME)MetricUnit.DURATION_MS else MetricUnit.COUNT
                val day=if(row.kind in setOf(MeasurementKind.PERIOD_TOTAL,MeasurementKind.PERIOD_DELTA)) row.periodEnd?:row.date.toString() else row.date.toString()
                val scope=getString(row.kind.label())+Measurement.days(row.periodStart,row.periodEnd)?.let { " · ${it}일" }.orEmpty()
                h.channelDetails.addView(TextView(requireContext()).apply {
                    text=getString(R.string.growth_detail_item,getString(metric.label),requireContext().metricNumber(row.value,unit),day,scope,row.source.name)
                    setTextColor(ContextCompat.getColor(requireContext(),R.color.cf_text_primary));textSize=14f
                    setPadding(0,resources.getDimensionPixelSize(R.dimen.space_4),0,resources.getDimensionPixelSize(R.dimen.space_4))
                })
            }
        }
    }

    private fun renderHistory(h: ItemGrowthHeaderBinding,records: List<MetricRecord>,today: LocalDate) {
        val history=records.sortedWith(compareByDescending<MetricRecord> { it.chartDate }.thenByDescending { it.updatedAt }).take(8)
        h.recentRecords.text=history.joinToString("\n\n") { record ->
            val unit=if(record.metric==GrowthMetric.WATCH_TIME)MetricUnit.DURATION_MS else MetricUnit.COUNT
            val scope=getString(record.kind.label())+Measurement.days(record.periodStart,record.periodEnd)?.let { " · ${it}일" }.orEmpty()
            getString(R.string.growth_history_item,getString(record.channel.label),record.chartDate.toString(),getString(record.metric.label),
                requireContext().metricNumber(record.value,unit),scope,record.source.name)
        }.ifBlank { "" }
    }

    private fun showDateRangePicker(filter: GrowthDashboardFilter) {
        val range=filter.range(LocalDate.now())
        val picker=MaterialDatePicker.Builder.dateRangePicker().setTitleText(R.string.growth_custom_range_title)
            .setSelection(androidx.core.util.Pair(range.start.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),range.endInclusive.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())).build()
        picker.addOnPositiveButtonClickListener { selected ->
            if(selected?.first!=null && selected.second!=null) model.setDashboardRange(
                Instant.ofEpochMilli(selected.first!!).atZone(ZoneOffset.UTC).toLocalDate(),
                Instant.ofEpochMilli(selected.second!!).atZone(ZoneOffset.UTC).toLocalDate())
        }
        picker.show(childFragmentManager,"growth-custom-range")
    }

    private fun manageRecords(records: List<MetricRecord>) {
        if(records.isEmpty()) { editMetric(model);return }
        val sorted=records.sortedWith(compareByDescending<MetricRecord> { it.chartDate }.thenByDescending { it.updatedAt })
        dialog=MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.manage_metrics)
            .setItems(sorted.map { "${getString(it.channel.label)} · ${it.chartDate} · ${getString(it.metric.label)} ${it.value} (${it.source.name})" }.toTypedArray()) { _,index ->
                val record=sorted[index]
                dialog=MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.metric_editor)
                    .setItems(arrayOf(getString(R.string.edit_heading),getString(R.string.delete_content))) { _,action ->
                        if(action==0) editMetric(model,record)
                        else dialog=MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.delete_title).setMessage(R.string.metric_delete_body)
                            .setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.confirm) { _,_->model.mutate { model.graph.repository.deleteMetric(record) } }.show()
                    }.show()
            }.show()
    }

    private fun formatRate(value: Double)="${java.text.DecimalFormat("+#,##0.0;-#,##0.0").format(value)}%"
    private fun channelColor(channel: PreviewChannel)=when(channel) {
        PreviewChannel.YOUTUBE -> R.color.cf_youtube
        PreviewChannel.INSTAGRAM -> R.color.cf_instagram
        PreviewChannel.BLOG -> R.color.cf_blog
    }
    override fun onDestroyView() {
        dialog?.dismiss();dialog=null;latestState=null;lastCards=null;binding.growthList.adapter=null
        super.onDestroyView()
    }
}
