package com.jimin.creatorflow.ui.detail

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.*
import com.jimin.creatorflow.ui.adapter.*
import com.jimin.creatorflow.ui.common.*
import com.jimin.creatorflow.ui.preview.*

class ContentDetailFragment : BindingFragment<FragmentContentDetailBinding>(FragmentContentDetailBinding::inflate) {
    private val model: PreviewViewModel by activityViewModels()
    private val header = SingleBindingAdapter(ItemDetailHeaderBinding::inflate)
    private val footer = SingleBindingAdapter(ItemDetailFooterBinding::inflate)
    private val missing = StateAdapter()
    private val tasks = ChecklistAdapter { taskId, checked -> model.toggleTask(contentId, taskId, checked) }
    private var dialog: AlertDialog? = null
    private val contentId get() = arguments?.getLong("contentId", -1) ?: -1L

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.detailList.layoutManager = LinearLayoutManager(requireContext())
        val detailSections = sections(header, tasks, footer)
        val missingSections = sections(missing)
        collectStarted {
            model.items.collect { contents ->
                val item = contents.find { it.id == contentId }
                if (item == null) {
                    if (binding.detailList.adapter !== missingSections) binding.detailList.adapter = missingSections
                    missing.render(StateSpec(R.string.missing_title, R.string.missing_body, R.string.back, onAction = { findNavController().navigateUp() }))
                } else {
                    if (binding.detailList.adapter !== detailSections) binding.detailList.adapter = detailSections
                    header.render { h ->
                        h.channelBadge.renderChannel(item)
                        h.contentType.setText(item.type.label)
                        h.heading.text = item.title
                        h.targetDate.text = getString(R.string.date_deadline, requireContext().dateLabel(item.targetDate),
                            if (item.status == PreviewStatus.PUBLISHED) getString(R.string.status_published) else requireContext().deadlineLabel(item.targetDate))
                        h.status.setSimpleItems(PreviewStatus.entries.map { getString(it.label) }.toTypedArray())
                        h.status.setText(getString(item.status.label), false)
                        h.status.setOnItemClickListener { _, _, position, _ -> model.setContentStatus(item.id, PreviewStatus.entries[position]) }
                        h.progressValue.text = getString(R.string.percent_format, item.progress)
                        h.progressDetail.text = if (item.tasks.isEmpty()) getString(R.string.empty_checklist) else requireContext().progressLabel(item)
                        h.progress.setProgressCompat(item.progress, false)
                        h.addTask.setOnClickListener { addTask() }
                    }
                    tasks.submitList(item.tasks)
                    footer.render { f ->
                        f.caption.text = item.caption.ifBlank { getString(R.string.no_caption) }
                        f.hashtags.text = item.hashtags.ifBlank { getString(R.string.no_hashtags) }
                        f.performanceSection.isVisible = item.status == PreviewStatus.PUBLISHED
                        if (!f.viewsInput.hasFocus()) f.viewsInput.setText(String.format(java.util.Locale.ROOT, "%d", item.views))
                        f.applyViews.setOnClickListener {
                            if (model.setViews(item.id, f.viewsInput.text?.toString().orEmpty())) {
                                f.viewsInputLayout.error = null
                                f.viewsInput.clearFocus()
                                Snackbar.make(binding.root, R.string.preview_applied, Snackbar.LENGTH_LONG).show()
                            } else f.viewsInputLayout.error = getString(R.string.views_error)
                        }
                        f.edit.setOnClickListener {
                            findNavController().navigate(R.id.action_detail_to_edit, bundleOf("contentId" to item.id))
                        }
                        f.delete.setOnClickListener { confirmDelete() }
                    }
                }
            }
        }
    }
    private fun addTask() {
        if (dialog?.isShowing == true) return
        val input = DialogTaskBinding.inflate(layoutInflater)
        dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.add_task).setView(input.root)
            .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.confirm, null).create().also { current ->
                current.setOnShowListener {
                    current.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        if (model.addTask(contentId, input.taskName.text?.toString().orEmpty())) current.dismiss()
                        else input.taskNameLayout.error = getString(R.string.task_error)
                    }
                }
                current.show()
            }
    }
    private fun confirmDelete() {
        if (dialog?.isShowing == true) return
        dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.delete_title).setMessage(R.string.delete_body)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete_content) { _, _ ->
                model.remove(contentId)
                findNavController().navigateUp()
            }.show()
    }
    override fun onDestroyView() {
        binding.detailList.adapter = null
        dialog?.dismiss(); dialog = null
        super.onDestroyView()
    }
}
