package com.jimin.creatorflow.ui.detail

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import androidx.core.view.isVisible
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import kotlinx.coroutines.launch
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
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
    private val model: WorkspaceViewModel by activityViewModels()
    private val header = SingleBindingAdapter(ItemDetailHeaderBinding::inflate)
    private val footer = SingleBindingAdapter(ItemDetailFooterBinding::inflate)
    private val missing = StateAdapter()
    private val tasks = ChecklistAdapter { taskId, checked -> model.toggleTask(contentId, taskId, checked) }
    private var dialog: AlertDialog? = null
    private var dateDialog: DatePickerDialog? = null
    private var timeDialog: TimePickerDialog? = null
    private var mediaIndex = 0
    private var player: ExoPlayer? = null
    private var playerPath: String? = null
    private var playbackPosition = 0L
    private val contentId get() = arguments?.getLong("contentId", -1) ?: -1L
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        mediaIndex = savedInstanceState?.getInt("preview_media_index") ?: 0
        playbackPosition = savedInstanceState?.getLong("playbackPosition") ?: 0
        binding.detailList.layoutManager = LinearLayoutManager(requireContext())
        val detailSections = sections(header, tasks, footer)
        val missingSections = sections(missing)
        collectStarted {
            model.state.collect { state ->
                val item = state.items.find { it.id == contentId }
                if (item == null) {
                    if (binding.detailList.adapter !== missingSections) binding.detailList.adapter = missingSections
                    missing.render(previewModeState(state.mode, model::retry) ?: StateSpec(R.string.missing_title, R.string.missing_body, R.string.back, onAction = { findNavController().navigateUp() }))
                } else {
                    if (binding.detailList.adapter !== detailSections) binding.detailList.adapter = detailSections
                    renderHeader(item)
                    tasks.submitList(item.tasks)
                    footer.render { f ->
                        f.publishedAt.text = item.publishedAt?.let { getString(R.string.published_at_format, it.toString()) }
                            ?: getString(R.string.published_not_yet)
                        if (!f.publishedUrl.hasFocus()) f.publishedUrl.setText(item.publishedUrl)
                        f.openPublishedUrl.setOnClickListener { requireContext().openPublishedUrl(item.publishedUrl) }
                        f.openPublishedUrl.isEnabled = item.publishedUrl.isNotBlank()
                        f.applyUrl.setOnClickListener {
                            viewLifecycleOwner.lifecycleScope.launch {
                            if (model.setPublishedUrl(item.id, f.publishedUrl.text?.toString().orEmpty()).isSuccess) {
                                f.publishedUrlLayout.error = null
                                f.publishedUrl.clearFocus()
                                Snackbar.make(binding.root, R.string.saved, Snackbar.LENGTH_LONG).show()
                            } else f.publishedUrlLayout.error = getString(R.string.published_url_error)
                            }
                        }
                        f.performanceSection.isVisible = item.status == PreviewStatus.PUBLISHED
                        if (!f.viewsInput.hasFocus()) f.viewsInput.setText(String.format(Locale.ROOT, "%d", item.views))
                        f.applyViews.setOnClickListener {
                            viewLifecycleOwner.lifecycleScope.launch {
                            if (model.setViews(item.id, f.viewsInput.text?.toString().orEmpty()).isSuccess) {
                                f.viewsInputLayout.error = null; f.viewsInput.clearFocus()
                                Snackbar.make(binding.root, R.string.saved, Snackbar.LENGTH_LONG).show()
                            } else f.viewsInputLayout.error = getString(R.string.views_error)
                            }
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
                h.status.setText(getString(item.status.label), false)
                if (selected == PreviewStatus.PUBLISHED) {
                    h.status.setText(getString(item.status.label), false)
                    confirmPublished(item)
                } else if (item.status == PreviewStatus.PUBLISHED) {
                    dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.reopen_title).setMessage(R.string.reopen_body)
                        .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.confirm) { _, _ -> model.setContentStatus(item.id, selected) }.show()
                } else model.setContentStatus(item.id, selected)
            }
            val media = item.media.filterNot { it.isThumbnail }
            mediaIndex = mediaIndex.coerceIn(0, (media.size - 1).coerceAtLeast(0))
            val current = media.getOrNull(mediaIndex)
            h.mediaStage.isVisible = current != null
            h.mediaPrevious.isVisible = media.size > 1
            h.mediaNext.isVisible = media.size > 1
            h.mediaPlay.isVisible = current?.kind == MediaKind.VIDEO
            h.mediaFullscreen.isVisible = current != null
            h.mediaImage.loadMedia(current)
            h.mediaProgress.isVisible = false
            h.playerView.isVisible = player != null && current?.kind == MediaKind.VIDEO && current.access == MediaAccess.AVAILABLE
            if (playerPath != current?.localPath) { val hadPath = playerPath != null; releasePlayer(); if (hadPath) playbackPosition = 0; playerPath = current?.localPath }
            h.playerView.player = player
            h.mediaStageLabel.isVisible = player == null || current?.kind != MediaKind.VIDEO
            h.mediaStageLabel.text = if (current == null) getString(R.string.media_none) else
                getString(R.string.media_page_format, requireContext().mediaLabel(current), mediaIndex + 1, media.size)
            h.fileInfo.text = item.media.joinToString("\n") { requireContext().mediaLabel(it) + " · " + requireContext().mediaDetails(it) }
                .ifBlank { getString(R.string.media_empty_editor) }
            h.mediaPrevious.isEnabled = mediaIndex > 0
            h.mediaNext.isEnabled = mediaIndex < media.lastIndex
            h.mediaPrevious.setOnClickListener { mediaIndex--; renderHeader(item) }
            h.mediaNext.setOnClickListener { mediaIndex++; renderHeader(item) }
            h.mediaPlay.isEnabled = current?.kind == MediaKind.VIDEO && current.access == MediaAccess.AVAILABLE
            h.mediaPlay.setOnClickListener {
                val file = current?.let(model.graph.media::file)
                if (file != null) {
                    if (player == null) player = ExoPlayer.Builder(requireContext()).build().also { p ->
                        p.setMediaItem(MediaItem.fromUri(android.net.Uri.fromFile(file))); p.prepare(); p.seekTo(playbackPosition)
                        p.addListener(object : Player.Listener { override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                            Snackbar.make(binding.root, R.string.playback_error, Snackbar.LENGTH_LONG).show()
                        } })
                    }
                    h.playerView.isVisible = true
                    h.mediaStageLabel.isVisible = false
                    h.playerView.player = player
                    player?.let { it.playWhenReady = !it.isPlaying }
                }
            }
            h.mediaFullscreen.isEnabled = current?.access == MediaAccess.AVAILABLE
            h.mediaFullscreen.setOnClickListener {
                player?.pause()
                MediaDialog().apply { arguments = bundleOf("path" to current?.localPath, "video" to (current?.kind == MediaKind.VIDEO)) }
                    .show(childFragmentManager, "media")
            }
            h.caption.text = item.caption.ifBlank { getString(R.string.no_caption) }
            h.description.text = item.description.ifBlank { getString(R.string.no_description) }
            h.hashtags.text = item.hashtags.ifBlank { getString(R.string.no_hashtags) }
            h.copyTitle.setOnClickListener { copyText(requireContext(), item.title) }
            h.copyCaption.setOnClickListener { copyText(requireContext(), item.caption) }
            h.copyDescription.setOnClickListener { copyText(requireContext(), item.description) }
            h.copyHashtags.setOnClickListener { copyText(requireContext(), item.hashtags) }
            h.copyAll.setOnClickListener { copyText(requireContext(), listOf(item.caption, item.description, item.hashtags).filter { it.isNotBlank() }.joinToString("\n\n")) }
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
            h.publishAction.setOnClickListener { sharePublishing(item) }
            h.markPublished.setOnClickListener { confirmPublished(item) }
            h.progressDetail.text = if (item.tasks.isEmpty()) getString(R.string.empty_checklist) else requireContext().progressLabel(item)
            h.progress.setProgressCompat(item.progress, false)
            h.addTask.setOnClickListener { addTask() }
        }
    }
    private fun releasePlayer() { playbackPosition = player?.currentPosition ?: playbackPosition; player?.release(); player = null }
    override fun onStop() { releasePlayer(); super.onStop() }
    private fun openEditor() { findNavController().navigate(R.id.action_detail_to_edit, bundleOf("contentId" to contentId)) }
    private fun confirmPublished(item: PreviewContent) {
        if (dialog?.isShowing == true) return
        val input = DialogPublishedBinding.inflate(layoutInflater)
        val original = item.publishedAt ?: LocalDateTime.now(java.time.ZoneId.of(item.timeZoneId)).withSecond(0).withNano(0)
        input.publishedDate.setText(original.toLocalDate().toString())
        input.publishedTime.setText(original.toLocalTime().toString())
        input.publishedUrl.setText(item.publishedUrl)
        input.publishedViews.setText(String.format(java.util.Locale.ROOT, "%d", item.views))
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
                        current.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false
                        viewLifecycleOwner.lifecycleScope.launch {
                            model.markPublished(item.id, at, input.publishedUrl.text?.toString().orEmpty(), input.publishedViews.text?.toString().orEmpty())
                                .onSuccess { current.dismiss() }.onFailure { input.publishedUrlLayout.error = it.message }
                            current.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = true
                        }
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
                        current.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false
                        viewLifecycleOwner.lifecycleScope.launch {
                            model.addTask(contentId, input.taskName.text?.toString().orEmpty()).onSuccess { current.dismiss() }
                                .onFailure { input.taskNameLayout.error = it.message }
                            current.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = true
                        }
                    }
                }
                current.show()
            }
    }
    private fun confirmDelete() {
        if (dialog?.isShowing == true) return
        dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.delete_title).setMessage(R.string.delete_body)
            .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.delete_content) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    model.remove(contentId).onSuccess { findNavController().navigateUp() }
                        .onFailure { Snackbar.make(binding.root, R.string.save_failed, Snackbar.LENGTH_LONG).show() }
                }
            }.show()
    }
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("preview_media_index", mediaIndex)
        outState.putLong("playbackPosition", player?.currentPosition ?: playbackPosition)
        super.onSaveInstanceState(outState)
    }
    override fun onDestroyView() {
        releasePlayer()
        binding.detailList.adapter = null
        dialog?.dismiss(); dialog = null
        dateDialog?.dismiss(); dateDialog = null
        timeDialog?.dismiss(); timeDialog = null
        super.onDestroyView()
    }
}
