package com.jimin.creatorflow.ui.home

import android.os.Bundle
import androidx.core.view.isEmpty
import android.view.View
import android.content.res.ColorStateList
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.*
import com.jimin.creatorflow.ui.adapter.*
import com.jimin.creatorflow.ui.common.*
import com.jimin.creatorflow.ui.preview.*
import com.jimin.creatorflow.ocr.*
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlinx.coroutines.flow.combine

class HomeFragment : BindingFragment<FragmentHomeBinding>(FragmentHomeBinding::inflate) {
    private val model: WorkspaceViewModel by activityViewModels()
    private val header = SingleBindingAdapter(ItemHomeHeaderBinding::inflate)
    private val content = ContentAdapter(::openDetail)
    private val empty = StateAdapter(compact = true)
    private val extraTitle = StateAdapter(compact = true)
    private val extra = ContentAdapter(::openDetail)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.homeList.layoutManager = LinearLayoutManager(requireContext())
        binding.homeList.adapter = sections(header, content, empty, extraTitle, extra)
        collectStarted {
            combine(model.state, model.homeDate) { state, date -> state to date }.collect { (state, date) ->
                val items = state.shownItems
                val ready = state.mode == PreviewMode.READY || state.mode == PreviewMode.EMPTY
                val selected = if (ready) items.filter {
                    PublishingRules.calendarDate(it) == date
                }.sortedBy { PublishingRules.displayedDateTime(it)?.atZone(java.time.ZoneId.of(it.timeZoneId))?.toInstant() } else emptyList()
                val remaining = if (ready) items.filter { it.scheduleSpecified && it.status != PreviewStatus.PUBLISHED && it !in selected }
                    .sortedBy { it.scheduledDateTime.atZone(java.time.ZoneId.of(it.timeZoneId)).toInstant() }.take(3) else emptyList()
                header.render { h ->
                    h.today.text = LocalDate.now().format(DateTimeFormatter.ofPattern("M월 d일 EEEE", Locale.KOREAN))
                    val latestMetric = if(ready) state.metrics.filter { it.metric==GrowthMetric.VIEWS }.maxByOrNull { it.chartDate }
                        ?:state.metrics.maxByOrNull { it.chartDate } else null
                    val metricFilter = latestMetric?.let { GrowthFilter(it.channel,it.metric,kind=it.kind,windowDays=Measurement.days(it.periodStart,it.periodEnd)) }?:GrowthFilter()
                    val summary = GrowthCalculator.summary(if(ready)state.metrics else emptyList(),metricFilter,LocalDate.now())
                    h.heroLabel.text = if(latestMetric==null)getString(R.string.hero_label)else getString(R.string.hero_recorded_metric,
                        getString(latestMetric.channel.label),getString(latestMetric.metric.label),getString(latestMetric.kind.label()),latestMetric.chartDate.toString())
                    h.heroCard.setOnClickListener {
                        model.setGrowthChannel(latestMetric?.channel); model.setGrowthMetric(latestMetric?.metric?:GrowthMetric.VIEWS)
                        model.setGrowthSeries(metricFilter.resolvedKind,metricFilter.windowDays)
                        findNavController().navigate(R.id.action_home_to_growth)
                    }
                    h.heroViews.text = requireContext().metricNumber(latestMetric?.value?:summary.latest,latestMetric?.unit?:MetricUnit.COUNT)
                    if(latestMetric?.estimated==true)h.heroViews.text=getString(R.string.ocr_estimated_value,h.heroViews.text)
                    h.heroChange.text = requireContext().growthChange(summary, 7)
                    h.heroCounts.text = if (ready) getString(R.string.hero_counts_format, items.size,
                        items.count { it.status == PreviewStatus.PLANNING }, items.count { it.status == PreviewStatus.PRODUCING },
                        items.count { it.status == PreviewStatus.READY_TO_PUBLISH }, items.count { it.status == PreviewStatus.PUBLISHED },
                        items.count { PublishingRules.overdue(it, java.time.ZonedDateTime.now()) }) else getString(R.string.preview_unknown)
                    val monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                    h.weekSummary.text = getString(R.string.week_summary_format, monday.toString(), monday.plusDays(6).toString())
                    if (h.weekDays.isEmpty()) repeat(7) {
                        h.weekDays.addView(ItemWeekDayBinding.inflate(layoutInflater, h.weekDays, false).root,
                            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
                    }
                    repeat(7) { index ->
                        val day = monday.plusDays(index.toLong())
                        val button = ItemWeekDayBinding.bind(h.weekDays.getChildAt(index)).dayButton
                        val scheduled = items.count { it.status != PreviewStatus.PUBLISHED && it.scheduleSpecified && it.targetDate == day }
                        val published = items.count { it.status == PreviewStatus.PUBLISHED && it.publishedAt?.toLocalDate() == day }
                        button.text = getString(R.string.day_label_format, day.format(DateTimeFormatter.ofPattern("E", Locale.KOREAN)), day.dayOfMonth, scheduled, published)
                        button.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), if (day == date) R.color.cf_primary else R.color.cf_surface))
                        button.setTextColor(ContextCompat.getColor(requireContext(), if (day == date) R.color.cf_surface else R.color.cf_text_primary))
                        button.strokeWidth = if (day == LocalDate.now()) resources.getDimensionPixelSize(R.dimen.border_width) else 0
                        button.strokeColor = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.cf_primary))
                        button.isSelected = day == date
                        button.contentDescription = getString(R.string.calendar_day_accessibility, requireContext().dateLabel(day), scheduled, published)
                        button.setOnClickListener { model.homeDate.value = day }
                    }
                    h.timelineHeading.setText(if (date == LocalDate.now()) R.string.timeline_heading else R.string.selected_timeline)
                    h.selectedDay.text = getString(R.string.selected_day_format, requireContext().dateLabel(date), selected.size)
                    h.openLibrary.setOnClickListener { findNavController().navigate(R.id.action_home_to_list) }
                    listOf(h.instagramSummary to PreviewChannel.INSTAGRAM, h.youtubeSummary to PreviewChannel.YOUTUBE, h.blogSummary to PreviewChannel.BLOG).forEach { (button, channel) ->
                        button.channelName.setText(channel.label)
                        button.channelName.setTextColor(ContextCompat.getColor(requireContext(), channel.color))
                        button.channelCount.text = getString(R.string.channel_count_compact, items.count { it.channel == channel })
                        button.channelWeek.text = getString(R.string.channel_week_compact, items.count { it.channel == channel && it.status != PreviewStatus.PUBLISHED && it.scheduleSpecified && it.targetDate in monday..monday.plusDays(6) })
                        button.root.contentDescription = listOf(button.channelName.text, button.channelCount.text, button.channelWeek.text).joinToString(", ")
                        button.root.setOnClickListener {
                            model.clearFilters(); model.setChannel(channel)
                            findNavController().navigate(R.id.action_home_to_list)
                        }
                    }
                }
                content.submitList(selected)
                extra.submitList(remaining)
                extraTitle.render(if (remaining.isEmpty()) null else StateSpec(R.string.other_publishing, R.string.additional_publishing))
                empty.render(previewModeState(state.mode) { model.retry() } ?: if (selected.isEmpty())
                    StateSpec(R.string.empty_selected_day, R.string.empty_day_hint, R.string.new_content, onAction = if (items.isEmpty()) ({ findNavController().navigate(R.id.action_home_to_add) }) else null) else null)
            }
        }
    }
    private fun openDetail(id: Long) { findNavController().navigate(R.id.action_home_to_detail, bundleOf("contentId" to id)) }
    override fun onDestroyView() { binding.homeList.adapter = null; super.onDestroyView() }
}
