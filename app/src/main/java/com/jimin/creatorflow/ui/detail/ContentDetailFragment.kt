package com.jimin.creatorflow.ui.detail

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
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
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Locale

class ContentDetailFragment : BindingFragment<FragmentContentDetailBinding>(FragmentContentDetailBinding::inflate) {
    private val model: PreviewViewModel by activityViewModels()
    private val header = SingleBindingAdapter(ItemDetailHeaderBinding::inflate)
    private val footer = SingleBindingAdapter(ItemDetailFooterBinding::inflate)
    private val missing = StateAdapter()
    private val tasks = ChecklistAdapter { taskId, checked -> model.toggleTask(contentId, taskId, checked) }
    private var dialog: AlertDialog? = null
    private var dateDialog: DatePickerDialog? = null
    private var timeDialog: TimePickerDialog? = null
    private var mediaIndex = 0
    private val contentId get() = arguments?.getLong("contentId", -1) ?: -1L
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        mediaIndex = savedInstanceState?.getInt("preview_media_index") ?: 0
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
                    renderHeader(item)
                    tasks.submitList(item.tasks)
                    footer.render { f ->
                        f.publishedAt.text = item.publishedAt?.let { getString(R.string.published_at_format, it.toString()) }
                            ?: getString(R.string.published_not_yet)
                        if (!f.publishedUrl.hasFocus()) f.publishedUrl.setText(item.publishedUrl)
                        f.applyUrl.setOnClickListener {
                            if (model.setPublishedUrl(item.id, f.publishedUrl.text?.toString().orEmpty())) {
                                f.publishedUrlLayout.error = null
                                f.publishedUrl.clearFocus()
                                Snackbar.make(binding.root, R.string.preview_applied, Snackbar.LENGTH_LONG).show()
                            } else f.publishedUrlLayout.error = getString(R.string.published_url_error)
                        }
                        f.performanceSection.isVisible = item.status == PreviewStatus.PUBLISHED
                        if (!f.viewsInput.hasFocus()) f.viewsInput.setText(String.format(Locale.ROOT, "%d", item.views))
                        f.applyViews.setOnClickListener {
                            if (model.setViews(item.id, f.viewsInput.text?.toString().orEmpty())) {
                                f.viewsInputLayout.error = null; f.viewsInput.clearFocus()
                                Snackbar.make(binding.root, R.string.preview_applied, Snackbar.LENGTH_LONG).show()
                            } else f.viewsInputLayout.error = getString(R.string.views_error)
                        }
                        f.edit.setOnClickListener { openEditor() }
                        f.openGrowth.setOnClickListener {
                            model.setGrowthChannel(item.channel); model.setGrowthMetric(GrowthMetric.VIEWS)
                            findNavController().navigate(R.id.action_detail_to_growth)
                        }
                        f.delete.setOnClickListener { confirmDelete() }
                    }
                }
            }
        }
    }
    private fun renderHeader(item: PreviewContent) {
        header.render { h ->
            h.channelBadge.renderChannel(item); h.statusBadge.renderStatus(item)
            h.contentType.setText(item.type.label)
            h.heading.text = item.title
            h.readiness.text = requireContext().readinessLabel(item)
            h.status.setSimpleItems(PreviewStatus.entries.map { getString(it.label) }.toTypedArray())
            h.status.setText(getString(item.status.label), false)
            h.status.setOnItemClickListener { _, _, position, _ ->
                val selected = PreviewStatus.entries[position]
                if (selected == PreviewStatus.PUBLISHED) {
                    h.status.setText(getString(item.status.label), false)
                    confirmPublished(item)
                } else model.setContentStatus(item.id, selected)
            }
            val media = item.media.filterNot { it.isThumbnail }
            mediaIndex = mediaIndex.coerceIn(0, (media.size - 1).coerceAtLeast(0))
            val current = media.getOrNull(mediaIndex)
            h.mediaImage.setImageResource(current?.kind?.icon ?: R.drawable.ic_photo)
            h.mediaStageLabel.text = if (current == null) getString(R.string.media_none) else
                getString(R.string.media_page_format, requireContext().mediaLabel(current), mediaIndex + 1, media.size)
            h.fileInfo.text = item.media.joinToString("\n") { requireContext().mediaLabel(it) + " · " + requireContext().mediaDetails(it) }
                .ifBlank { getString(R.string.media_empty_editor) }
            h.mediaPrevious.isEnabled = mediaIndex > 0
            h.mediaNext.isEnabled = mediaIndex < media.lastIndex
            h.mediaPrevious.setOnClickListener { mediaIndex--; renderHeader(item) }
            h.mediaNext.setOnClickListener { mediaIndex++; renderHeader(item) }
            h.mediaPlay.setOnClickListener { mediaNotice() }
            h.mediaFullscreen.setOnClickListener { mediaNotice() }
            h.caption.text = item.caption.ifBlank { getString(R.string.no_caption) }
            h.description.text = item.description.ifBlank { getString(R.string.no_description) }
            h.hashtags.text = item.hashtags.ifBlank { getString(R.string.no_hashtags) }
            h.copyTitle.setOnClickListener { showCopyPreview(requireContext(), item.title) }
            h.copyCaption.setOnClickListener { showCopyPreview(requireContext(), item.caption) }
            h.copyHashtags.setOnClickListener { showCopyPreview(requireContext(), item.hashtags) }
            h.copyAll.setOnClickListener { showCopyPreview(requireContext(), listOf(item.caption, item.description, item.hashtags).filter { it.isNotBlank() }.joinToString("\n\n")) }
            h.targetDate.text = requireContext().scheduleLabel(item)
            h.countdown.text = if (item.status == PreviewStatus.PUBLISHED)
                item.publishedAt?.let { getString(R.string.published_at_format, it.toString()) } ?: getString(R.string.published_not_yet)
                else getString(R.string.date_deadline, requireContext().deadlineLabel(item.targetDate), requireContext().countdownLabel(item))
            h.reminders.text = requireContext().reminderLabel(item.reminders)
            h.reminders.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_bell, 0, 0, 0)
            h.editSchedule.setOnClickListener { openEditor() }
            h.publishAction.setText(when (item.channel) {
                PreviewChannel.INSTAGRAM -> R.string.publish_instagram
                PreviewChannel.YOUTUBE -> R.string.publish_youtube
                PreviewChannel.BLOG -> R.string.publish_blog
            })
            h.publishAction.icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_share)
            h.publishAction.setOnClickListener {
                dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.publish_preview_title)
                    .setMessage(R.string.publish_preview_body).setPositiveButton(R.string.confirm, null).show()
            }
            h.markPublished.setOnClickListener { confirmPublished(item) }
            h.progressDetail.text = if (item.tasks.isEmpty()) getString(R.string.empty_checklist) else requireContext().progressLabel(item)
            h.progress.setProgressCompat(item.progress, false)
            h.addTask.setOnClickListener { addTask() }
        }
    }
    private fun mediaNotice() {
        dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.media_future_title)
            .setMessage(R.string.media_future_body).setPositiveButton(R.string.confirm, null).show()
    }
    private fun openEditor() { findNavController().navigate(R.id.action_detail_to_edit, bundleOf("contentId" to contentId)) }
    private fun confirmPublished(item: PreviewContent) {
        if (dialog?.isShowing == true) return
        val input = DialogPublishedBinding.inflate(layoutInflater)
        val original = item.publishedAt ?: LocalDateTime.now().withSecond(0).withNano(0)
        input.publishedDate.setText(original.toLocalDate().toString())
        input.publishedTime.setText(original.toLocalTime().toString())
        input.publishedUrl.setText(item.publishedUrl)
        input.publishedDate.setOnClickListener {
            val date = LocalDate.parse(input.publishedDate.text.toString())
            dateDialog = DatePickerDialog(requireContext(), { _, year, month, day ->
                input.publishedDate.setText(LocalDate.of(year, month + 1, day).toString())
            }, date.year, date.monthValue - 1, date.dayOfMonth).also { it.show() }
        }
        input.publishedTime.setOnClickListener {
            val time = LocalTime.parse(input.publishedTime.text.toString())
            timeDialog = TimePickerDialog(requireContext(), { _, hour, minute ->
                input.publishedTime.setText(LocalTime.of(hour, minute).toString())
            }, time.hour, time.minute, true).also { it.show() }
        }
        dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.confirm_published).setView(input.root)
            .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.confirm, null).create().also { current ->
                current.setOnShowListener {
                    current.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val at = LocalDate.parse(input.publishedDate.text.toString()).atTime(LocalTime.parse(input.publishedTime.text.toString()))
                        if (model.markPublished(item.id, at, input.publishedUrl.text?.toString().orEmpty())) current.dismiss()
                        else input.publishedUrlLayout.error = getString(R.string.published_url_error)
                    }
                }
                current.show()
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
            .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.delete_content) { _, _ ->
                model.remove(contentId); findNavController().navigateUp()
            }.show()
    }
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("preview_media_index", mediaIndex)
        super.onSaveInstanceState(outState)
    }
    override fun onDestroyView() {
        binding.detailList.adapter = null
        dialog?.dismiss(); dialog = null
        dateDialog?.dismiss(); dateDialog = null
        timeDialog?.dismiss(); timeDialog = null
        super.onDestroyView()
    }
}
