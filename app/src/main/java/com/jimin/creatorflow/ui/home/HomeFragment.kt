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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.flow.combine

class HomeFragment : BindingFragment<FragmentHomeBinding>(FragmentHomeBinding::inflate) {
    private val model: WorkspaceViewModel by activityViewModels()
    private val header = SingleBindingAdapter(ItemHomeHeaderBinding::inflate)
    private val content = HomeTimelineAdapter(::openDetail)
    private val empty = StateAdapter(compact = true)
    private val extraTitle = StateAdapter(compact = true)
    private val extra = HomeTimelineAdapter(::openDetail)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.homeList.layoutManager = LinearLayoutManager(requireContext())
        binding.homeList.adapter = sections(header, content, empty, extraTitle, extra)
        collectStarted {
            combine(model.state, model.homeDate, model.homeWeekStart) { state, date, weekStart -> Triple(state, date, weekStart) }.collect { (state, date, monday) ->
                val items = state.shownItems
                val ready = state.mode == PreviewMode.READY || state.mode == PreviewMode.EMPTY
                val selected = if (ready) items.filter {
                    PublishingRules.calendarDate(it) == date
                }.sortedBy { PublishingRules.displayedDateTime(it)?.atZone(java.time.ZoneId.of(it.timeZoneId))?.toInstant() } else emptyList()
                val remaining = if (ready) items.filter { it.scheduleSpecified && it.status != PreviewStatus.PUBLISHED && it !in selected }
                    .sortedBy { it.scheduledDateTime.atZone(java.time.ZoneId.of(it.timeZoneId)).toInstant() }.take(3) else emptyList()
                header.render { h ->
                    h.today.text = LocalDate.now().format(DateTimeFormatter.ofPattern("M월 d일 EEEE", Locale.KOREAN))
                    val upcoming = if (ready) items.filter { it.status != PreviewStatus.PUBLISHED && it.scheduleSpecified && it.targetDate >= LocalDate.now() }
                        .sortedBy { it.scheduledDateTime } else emptyList()
                    val producing = if (ready) items.filter { it.status == PreviewStatus.PRODUCING } else emptyList()
                    h.heroLabel.setText(R.string.home_upcoming_label)
                    h.heroViews.text = if (ready) getString(R.string.home_upcoming_count, upcoming.size) else getString(R.string.preview_unknown)
                    h.heroChange.text = upcoming.firstOrNull()?.let {
                        val time = it.targetTime.format(DateTimeFormatter.ofPattern("HH:mm"))
                        if (it.targetDate == LocalDate.now()) getString(R.string.home_next_publish_today, time)
                        else getString(R.string.home_next_publish, it.targetDate.format(DateTimeFormatter.ofPattern("M/d")), time)
                    }
                        ?: getString(if (ready) R.string.home_no_upcoming else R.string.loading_body)
                    h.heroCard.text = if (ready) "${getString(R.string.home_upcoming_label)} ${upcoming.size} · ${h.heroChange.text}" else getString(R.string.loading_body)
                    h.heroCard.contentDescription = getString(R.string.home_summary_upcoming_a11y, upcoming.size)
                    h.heroCard.setOnClickListener {
                        model.clearFilters(); model.setUpcomingOnly(true)
                        findNavController().navigate(R.id.action_home_to_list)
                    }
                    h.producingCount.text = if (ready) getString(R.string.home_producing_count, producing.size) else getString(R.string.preview_unknown)
                    h.producingDeadline.text = if (ready) getString(R.string.home_today_deadline, producing.count { it.targetDate == LocalDate.now() }) else getString(R.string.loading_body)
                    h.producingSummary.text = if (ready) "${getString(R.string.home_producing_label)} ${producing.size} · ${h.producingDeadline.text}" else getString(R.string.loading_body)
                    h.producingSummary.contentDescription = getString(R.string.home_summary_producing_a11y, producing.size)
                    h.producingSummary.setOnClickListener {
                        model.clearFilters(); model.setStatus(PreviewStatus.PRODUCING)
                        findNavController().navigate(R.id.action_home_to_list)
                    }
                    h.weekHeading.text = monday.format(DateTimeFormatter.ofPattern("yyyy년 M월", Locale.KOREAN))
                    h.weekPrevious.setOnClickListener { model.shiftHomeWeek(-1) }
                    h.weekNext.setOnClickListener { model.shiftHomeWeek(1) }
                    if (h.weekDays.isEmpty()) repeat(7) {
                        h.weekDays.addView(ItemWeekDayBinding.inflate(layoutInflater, h.weekDays, false).root,
                            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
                    }
                    repeat(7) { index ->
                        val day = monday.plusDays(index.toLong())
                        val cell = ItemWeekDayBinding.bind(h.weekDays.getChildAt(index))
                        val scheduled = items.count { it.status != PreviewStatus.PUBLISHED && it.scheduleSpecified && it.targetDate == day }
                        val published = items.count { it.status == PreviewStatus.PUBLISHED && it.publishedAt?.toLocalDate() == day }
                        cell.dayWeekday.text = day.format(DateTimeFormatter.ofPattern("E", Locale.KOREAN))
                        cell.dayNumber.text = getString(R.string.calendar_day_number, day.dayOfMonth)
                        val selected = day == date
                        val today = day == LocalDate.now()
                        cell.dayNumber.setBackgroundResource(when {
                            today -> R.drawable.bg_calendar_today
                            selected -> R.drawable.bg_calendar_selected
                            else -> android.R.color.transparent
                        })
                        cell.dayDot.visibility = if (scheduled + published > 0) View.VISIBLE else View.INVISIBLE
                        cell.dayButton.isSelected = selected
                        cell.dayButton.contentDescription = getString(R.string.calendar_day_accessibility, requireContext().dateLabel(day), scheduled, published)
                        cell.dayButton.setOnClickListener { model.homeDate.value = day }
                    }
                    h.timelineHeading.setText(if (date == LocalDate.now()) R.string.timeline_heading else R.string.selected_timeline)
                    h.selectedDay.text = getString(R.string.selected_day_format, requireContext().dateLabel(date), selected.size)
                    h.openLibrary.setOnClickListener { findNavController().navigate(R.id.action_home_to_list) }
                }
                content.submitList(selected)
                extra.submitList(remaining)
                extraTitle.render(if (remaining.isEmpty()) null else StateSpec(R.string.other_publishing, R.string.additional_publishing))
                empty.render(previewModeState(state.mode) { model.retry() } ?: if (selected.isEmpty())
                    StateSpec(R.string.empty_selected_day, R.string.empty_day_hint, R.string.new_content, onAction = { findNavController().navigate(R.id.action_home_to_add) }) else null)
            }
        }
    }
    private fun openDetail(id: Long) { findNavController().navigate(R.id.action_home_to_detail, bundleOf("contentId" to id)) }
    override fun onDestroyView() { binding.homeList.adapter = null; super.onDestroyView() }
}
