package com.jimin.creatorflow.ui.list

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.core.os.bundleOf
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.core.content.edit
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SimpleItemAnimator
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.datepicker.MaterialDatePicker
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.FragmentContentListBinding
import com.jimin.creatorflow.databinding.DialogLibraryFiltersBinding
import com.jimin.creatorflow.databinding.ItemLibraryHeaderBinding
import com.jimin.creatorflow.ui.adapter.*
import com.jimin.creatorflow.ui.common.*
import com.jimin.creatorflow.ui.preview.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class ContentListFragment : BindingFragment<FragmentContentListBinding>(FragmentContentListBinding::inflate) {
    private val model: WorkspaceViewModel by activityViewModels()
    private val header = SingleBindingAdapter(ItemLibraryHeaderBinding::inflate)
    private val content = ContentAdapter { id -> findNavController().navigate(R.id.action_list_to_detail, bundleOf("contentId" to id)) }
    private val empty = StateAdapter()
    private val prefs by lazy { requireContext().getSharedPreferences("library_preferences", android.content.Context.MODE_PRIVATE) }
    private var gallery = false
    private var publicationMode = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        gallery = prefs.getBoolean("gallery_view", false)
        binding.contentList.layoutManager = makeLayoutManager()
        content.galleryMode = gallery
        // StateFlow refreshes the single header while filtering; change animations keep a second
        // copy attached briefly, which makes repeated header inputs ambiguous to accessibility/UI.
        (binding.contentList.itemAnimator as? SimpleItemAnimator)?.supportsChangeAnimations = false
        binding.contentList.adapter = sections(header, content, empty)
        collectStarted {
            model.state.collect { state ->
                header.render { h ->
                    h.contentCount.text = getString(R.string.list_count, state.shownItems.size, state.filteredItems.size)
                    h.viewMode.check(if (gallery) R.id.view_gallery else R.id.view_list)
                    h.viewMode.addOnButtonCheckedListener { _, checkedId, checked ->
                        if (!checked) return@addOnButtonCheckedListener
                        gallery = checkedId == R.id.view_gallery
                        prefs.edit { putBoolean("gallery_view", gallery) }
                        content.galleryMode = gallery && !publicationMode
                        if (!publicationMode) binding.contentList.layoutManager = makeLayoutManager()
                    }
                    val selectedFilters = listOfNotNull(state.filter.channel, state.filter.status, state.filter.contentType).size +
                        (if (state.filter.publicationRange == PublicationRange.ALL) 0 else 1) +
                        (if (state.filter.sortOrder == LibrarySort.DEFAULT) 0 else 1) + (if (state.filter.upcomingOnly) 1 else 0)
                    h.activeFilterCount.text = if (selectedFilters == 0) "" else getString(R.string.library_filter_count, selectedFilters)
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
                        setupChips(h.librarySections, LibrarySection.entries, R.string.library_section_all, { sectionLabel(it) }) { section -> section?.let(model::setLibrarySection) }
                        h.openFilters.setOnClickListener { showFilterSheet(model.state.value.filter) }
                    }
                    if (h.search.text?.toString() != state.filter.query) h.search.setText(state.filter.query)
                    select(h.librarySections, state.filter.librarySection)
                }
                val unavailable = state.mode == PreviewMode.LOADING || state.mode == PreviewMode.ERROR
                val nextPublicationMode = state.filter.librarySection == LibrarySection.PUBLISHED
                if (publicationMode != nextPublicationMode) {
                    publicationMode = nextPublicationMode
                    binding.contentList.layoutManager = if (publicationMode) LinearLayoutManager(requireContext()) else makeLayoutManager()
                }
                content.galleryMode = gallery && !publicationMode
                content.publicationHistory = publicationMode
                content.submitList(if (unavailable) emptyList() else state.filteredItems)
                empty.render(previewModeState(state.mode) { model.retry() } ?: when {
                    publicationMode && state.filteredItems.isEmpty() -> StateSpec(R.string.publication_history_empty_title, R.string.publication_history_empty_body, R.string.new_content, onAction = ::openAdd)
                    state.shownItems.isEmpty() -> StateSpec(R.string.empty_title, R.string.empty_body, R.string.new_content, onAction = ::openAdd)
                    state.filteredItems.isEmpty() -> StateSpec(R.string.no_results_title, R.string.no_results_body, R.string.clear_filters, onAction = model::clearFilters)
                    else -> null
                })
            }
        }
    }
    private fun openAdd() { findNavController().navigate(R.id.action_list_to_add) }
    private fun makeLayoutManager(): RecyclerView.LayoutManager = if (!gallery || publicationMode) LinearLayoutManager(requireContext()) else
        GridLayoutManager(requireContext(), 2).apply {
            spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int = if (position == 0 || position >= content.itemCount + 1) 2 else 1
            }
        }
    private fun showFilterSheet(initial: PreviewFilter) {
        val sheet = BottomSheetDialog(requireContext())
        val b = DialogLibraryFiltersBinding.inflate(layoutInflater)
        b.root.setBackgroundResource(R.color.cf_background)
        sheet.setContentView(b.root)
        var draft = initial
        fun updateSelections() {
            select(b.channelOptions, draft.channel)
            select(b.statusOptions, draft.status)
            select(b.typeOptions, draft.contentType)
            select(b.publicationOptions, draft.publicationRange)
            select(b.sortOptions, draft.sortOrder)
        }
        addOptions(b.channelOptions, listOf(null) + PreviewChannel.entries, R.string.filter_all,
            { value -> when (value) { PreviewChannel.INSTAGRAM -> R.string.filter_instagram; PreviewChannel.BLOG -> R.string.filter_blog; else -> value.label } }) { draft = draft.copy(channel = it) }
        addOptions(b.statusOptions, listOf(null) + PreviewStatus.entries, R.string.all_statuses, { it.label }) { draft = draft.copy(status = it) }
        addOptions(b.typeOptions, listOf(null) + PreviewType.entries, R.string.filter_all, { it.label }) { draft = draft.copy(contentType = it) }
        addOptions(b.publicationOptions, PublicationRange.entries, R.string.publication_all, ::publicationRangeLabel) { range ->
            range?.let { selected ->
                if (selected == PublicationRange.CUSTOM) showPublicationPicker(draft) { start, end ->
                    draft = draft.copy(publicationRange = PublicationRange.CUSTOM, publicationStart = start, publicationEnd = end)
                    updateSelections()
                } else draft = draft.copy(publicationRange = selected)
            }
        }
        addOptions(b.sortOptions, LibrarySort.entries, R.string.library_sort_default, ::librarySortLabel) { draft = draft.copy(sortOrder = it ?: LibrarySort.DEFAULT) }
        updateSelections()
        b.customPublicationRange.setOnClickListener { showPublicationPicker(draft) { start, end ->
            draft = draft.copy(publicationRange = PublicationRange.CUSTOM, publicationStart = start, publicationEnd = end)
            updateSelections()
        } }
        b.resetFilters.setOnClickListener {
            draft = PreviewFilter(query = initial.query, librarySection = initial.librarySection)
            updateSelections()
        }
        b.cancelFilters.setOnClickListener { sheet.dismiss() }
        b.applyFilters.setOnClickListener { model.setLibraryFilter(draft); sheet.dismiss() }
        sheet.show()
    }
    private fun showPublicationPicker(current: PreviewFilter, onSelected: (LocalDate, LocalDate) -> Unit) {
        val today = LocalDate.now()
        val startDate = current.publicationStart ?: today.minusDays(29)
        val endDate = current.publicationEnd ?: today
        val start = startDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val end = endDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText(R.string.publication_range_title)
            .setSelection(androidx.core.util.Pair(start, end))
            .build().apply {
                addOnPositiveButtonClickListener { range ->
                    val from = Instant.ofEpochMilli(range.first).atZone(ZoneOffset.UTC).toLocalDate()
                    val through = Instant.ofEpochMilli(range.second).atZone(ZoneOffset.UTC).toLocalDate()
                    onSelected(from, through)
                }
            }.show(childFragmentManager, "library-publication-range")
    }
    private fun publicationRangeLabel(value: PublicationRange) = when (value) {
        PublicationRange.ALL -> R.string.publication_all
        PublicationRange.PUBLISHED -> R.string.publication_published
        PublicationRange.DAYS_7 -> R.string.publication_7_days
        PublicationRange.DAYS_30 -> R.string.publication_30_days
        PublicationRange.DAYS_90 -> R.string.publication_90_days
        PublicationRange.CUSTOM -> R.string.publication_custom
    }
    private fun librarySortLabel(value: LibrarySort) = when (value) {
        LibrarySort.DEFAULT -> R.string.library_sort_default
        LibrarySort.PUBLISHED_NEWEST -> R.string.library_sort_published
        LibrarySort.TARGET_DATE_OLDEST -> R.string.library_sort_target
    }
    private fun sectionLabel(value: LibrarySection) = when (value) {
        LibrarySection.ALL -> R.string.library_section_all
        LibrarySection.WORKING -> R.string.library_section_working
        LibrarySection.PUBLISHED -> R.string.library_section_published
    }
    private fun <T> addOptions(group: ChipGroup, values: List<T?>, allLabel: Int, label: (T) -> Int, changed: (T?) -> Unit) {
        group.removeAllViews()
        values.forEach { value ->
            group.addView(Chip(group.context).apply {
                id = View.generateViewId(); tag = value; setText(value?.let(label) ?: allLabel)
                isCheckable = true; styleChip(this); setEnsureMinTouchTargetSize(true)
                minHeight = resources.getDimensionPixelSize(R.dimen.touch_min)
                setOnClickListener { changed(value) }
            })
        }
    }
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
