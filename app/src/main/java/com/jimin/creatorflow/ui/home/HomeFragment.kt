package com.jimin.creatorflow.ui.home

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.FragmentHomeBinding
import com.jimin.creatorflow.databinding.ItemHomeHeaderBinding
import com.jimin.creatorflow.ui.adapter.*
import com.jimin.creatorflow.ui.common.*
import com.jimin.creatorflow.ui.preview.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class HomeFragment : BindingFragment<FragmentHomeBinding>(FragmentHomeBinding::inflate) {
    private val model: PreviewViewModel by activityViewModels()
    private val header = SingleBindingAdapter(ItemHomeHeaderBinding::inflate)
    private val content = ContentAdapter(::openDetail)
    private val empty = StateAdapter()
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.homeList.layoutManager = LinearLayoutManager(requireContext())
        binding.homeList.adapter = sections(header, content, empty)
        collectStarted {
            model.state.collect { state ->
                val items = state.shownItems
                val ready = state.mode == PreviewMode.READY || state.mode == PreviewMode.EMPTY
                val active = if (ready) items.filter { it.status == PreviewStatus.PRODUCING } else emptyList()
                val next = if (ready) items.filter { it.status != PreviewStatus.PUBLISHED && !it.targetDate.isBefore(LocalDate.now()) }.minByOrNull { it.targetDate } else null
                header.render { h ->
                    h.today.text = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy년 M월 d일 EEEE", Locale.KOREAN))
                    fun count(number: Int) = if (ready) getString(R.string.number_format, number) else getString(R.string.preview_unknown)
                    h.totalCount.text = count(items.size)
                    h.planningCount.text = count(items.count { it.status == PreviewStatus.PLANNING })
                    h.producingCount.text = count(items.count { it.status == PreviewStatus.PRODUCING })
                    h.publishedCount.text = count(items.count { it.status == PreviewStatus.PUBLISHED })
                    h.navigationAction.setOnClickListener { findNavController().navigate(R.id.action_home_to_add) }
                    h.openLibrary.setOnClickListener { findNavController().navigate(R.id.action_home_to_list) }
                    h.nextContent.isVisible = next != null
                    h.noSchedule.isVisible = ready && next == null
                    h.noSchedule.setText(R.string.no_schedule)
                    if (next != null) {
                        h.nextChannel.renderChannel(next)
                        h.nextTitle.text = next.title
                        h.nextDate.text = getString(R.string.date_deadline, requireContext().dateLabel(next.targetDate), requireContext().deadlineLabel(next.targetDate))
                        h.nextContent.setOnClickListener { openDetail(next.id) }
                    } else h.nextContent.setOnClickListener(null)
                }
                content.submitList(active)
                empty.render(previewModeState(state.mode) { model.setMode(PreviewMode.READY) } ?:
                    if (active.isEmpty()) StateSpec(
                        if (items.isEmpty()) R.string.empty_title else R.string.ready_in_progress_empty,
                        if (items.isEmpty()) R.string.empty_body else R.string.ready_in_progress_body,
                        if (items.isEmpty()) R.string.new_content else R.string.open_library,
                        onAction = { findNavController().navigate(if (items.isEmpty()) R.id.action_home_to_add else R.id.action_home_to_list) },
                    ) else null)
            }
        }
    }
    private fun openDetail(id: Long) { findNavController().navigate(R.id.action_home_to_detail, bundleOf("contentId" to id)) }
    override fun onDestroyView() { binding.homeList.adapter = null; super.onDestroyView() }
}
