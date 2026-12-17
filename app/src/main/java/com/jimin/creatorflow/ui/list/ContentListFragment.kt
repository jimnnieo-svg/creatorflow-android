package com.jimin.creatorflow.ui.list

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.core.os.bundleOf
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.SimpleItemAnimator
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.FragmentContentListBinding
import com.jimin.creatorflow.databinding.ItemLibraryHeaderBinding
import com.jimin.creatorflow.ui.adapter.*
import com.jimin.creatorflow.ui.common.*
import com.jimin.creatorflow.ui.preview.*

class ContentListFragment : BindingFragment<FragmentContentListBinding>(FragmentContentListBinding::inflate) {
    private val model: WorkspaceViewModel by activityViewModels()
    private val header = SingleBindingAdapter(ItemLibraryHeaderBinding::inflate)
    private val content = ContentAdapter { id -> findNavController().navigate(R.id.action_list_to_detail, bundleOf("contentId" to id)) }
    private val empty = StateAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.contentList.layoutManager = LinearLayoutManager(requireContext())
        // StateFlow refreshes the single header while filtering; change animations keep a second
        // copy attached briefly, which makes repeated header inputs ambiguous to accessibility/UI.
        (binding.contentList.itemAnimator as? SimpleItemAnimator)?.supportsChangeAnimations = false
        binding.contentList.adapter = sections(header, content, empty)
        collectStarted {
            model.state.collect { state ->
                header.render { h ->
                    h.contentCount.text = getString(R.string.list_count, state.shownItems.size, state.filteredItems.size)
                    if (h.search.tag == null) {
                        h.search.tag = true
                        h.search.doAfterTextChanged { model.setQuery(it?.toString().orEmpty()) }
                        h.search.setOnEditorActionListener { field, action, _ ->
                            if (action == EditorInfo.IME_ACTION_SEARCH) {
                                WindowCompat.getInsetsController(requireActivity().window, field).hide(WindowInsetsCompat.Type.ime())
                                field.clearFocus()
                                true
                            } else false
                        }
                        setupChips(h.channelFilters, listOf(null) + PreviewChannel.entries, R.string.filter_all, { when (it) { PreviewChannel.INSTAGRAM -> R.string.filter_instagram; PreviewChannel.BLOG -> R.string.filter_blog; else -> it.label } }, model::setChannel)
                        setupChips(h.statusFilters, listOf(null) + PreviewStatus.entries, R.string.all_statuses, { it.label }, model::setStatus)
                    }
                    if (h.search.text?.toString() != state.filter.query) h.search.setText(state.filter.query)
                    select(h.channelFilters, state.filter.channel)
                    select(h.statusFilters, state.filter.status)
                }
                val unavailable = state.mode == PreviewMode.LOADING || state.mode == PreviewMode.ERROR
                content.submitList(if (unavailable) emptyList() else state.filteredItems)
                empty.render(previewModeState(state.mode) { model.retry() } ?: when {
                    state.shownItems.isEmpty() -> StateSpec(R.string.empty_title, R.string.empty_body, R.string.new_content, onAction = ::openAdd)
                    state.filteredItems.isEmpty() -> StateSpec(R.string.no_results_title, R.string.no_results_body, R.string.clear_filters, onAction = model::clearFilters)
                    else -> null
                })
            }
        }
    }
    private fun openAdd() { findNavController().navigate(R.id.action_list_to_add) }
    private fun <T> setupChips(group: ChipGroup, values: List<T?>, allLabel: Int, label: (T) -> Int, changed: (T?) -> Unit) {
        values.forEach { value ->
            group.addView(Chip(group.context).apply {
                id = View.generateViewId()
                tag = value
                setText(value?.let(label) ?: allLabel)
                isCheckable = true
                styleChip(this)
                setEnsureMinTouchTargetSize(true)
                minHeight = resources.getDimensionPixelSize(R.dimen.touch_min)
                setOnClickListener { changed(value) }
            })
        }
    }
    private fun select(group: ChipGroup, value: Any?) {
        (0 until group.childCount).map { group.getChildAt(it) as Chip }.first { it.tag == value }.let {
            if (!it.isChecked) group.check(it.id)
        }
    }
    override fun onDestroyView() { binding.contentList.adapter = null; super.onDestroyView() }
}
