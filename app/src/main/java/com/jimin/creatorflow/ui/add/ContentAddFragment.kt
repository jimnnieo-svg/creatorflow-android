package com.jimin.creatorflow.ui.add

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.FragmentContentAddBinding
import com.jimin.creatorflow.databinding.ItemMediaAttachmentBinding
import com.jimin.creatorflow.ui.common.*
import com.jimin.creatorflow.ui.preview.*
import java.time.LocalDate
import java.time.LocalTime
import java.time.LocalDateTime

class ContentAddFragment : BindingFragment<FragmentContentAddBinding>(FragmentContentAddBinding::inflate) {
    private val preview: PreviewViewModel by activityViewModels()
    private val editor: EditorViewModel by viewModels()
    private var rendering = false
    private var applying = false
    private var dateDialog: DatePickerDialog? = null
    private var timeDialog: TimePickerDialog? = null
    private var dialog: AlertDialog? = null
    private var renderedMedia: List<PreviewMedia>? = null
    private val contentId: Long? get() = arguments?.getLong("contentId", -1)?.takeIf { it > 0 }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val existing = contentId?.let { id -> preview.items.value.find { it.id == id } }
        editor.initialize(existing, preview.reminderDefaults.value)
        binding.heading.setText(if (contentId == null) R.string.add_heading else R.string.edit_heading)
        binding.channel.setSimpleItems(PreviewChannel.entries.map { getString(it.label) }.toTypedArray())
        binding.channel.setOnItemClickListener { _, _, position, _ -> editor.update { copy(channel = PreviewChannel.entries[position]) } }
        binding.contentType.setOnItemClickListener { _, _, position, _ ->
            editor.update { copy(type = PreviewType.forChannel(channel)[position]) }
        }
        binding.titleInput.doAfterTextChanged { if (!rendering) {
            editor.update { copy(title = it?.toString().orEmpty()) }; binding.titleInputLayout.error = null
        } }
        binding.caption.doAfterTextChanged { if (!rendering) editor.update { copy(caption = it?.toString().orEmpty()) } }
        binding.description.doAfterTextChanged { if (!rendering) editor.update { copy(description = it?.toString().orEmpty()) } }
        binding.hashtags.doAfterTextChanged { if (!rendering) editor.update { copy(hashtags = it?.toString().orEmpty()) } }
        binding.targetDate.setOnClickListener { pickDate() }
        binding.targetDateLayout.setEndIconOnClickListener { pickDate() }
        binding.targetTime.setOnClickListener { pickTime() }
        binding.targetTimeLayout.setEndIconOnClickListener { pickTime() }
        binding.reminderSwitch.setOnCheckedChangeListener { _, checked -> if (!rendering) editor.update { copy(reminders = reminders.copy(enabled = checked)) } }
        binding.addVideo.setOnClickListener { addExamples(MediaKind.VIDEO) }
        binding.addPhotos.setOnClickListener { addExamples(MediaKind.PHOTO) }
        binding.addThumbnail.setOnClickListener { addExamples(MediaKind.PHOTO, thumbnail = true) }
        binding.save.setOnClickListener { applyPreview() }
        binding.cancel.setOnClickListener { requireActivity().onBackPressedDispatcher.onBackPressed() }
        if (contentId != null && existing == null) {
            binding.heading.setText(R.string.missing_title)
            binding.editorNote.setText(R.string.missing_body)
            listOf(binding.channel, binding.contentType, binding.titleInput, binding.targetDate, binding.targetTime,
                binding.caption, binding.description, binding.hashtags, binding.save,
                binding.addVideo, binding.addPhotos, binding.addThumbnail, binding.reminderSwitch).forEach { it.isEnabled = false }
            binding.targetDateLayout.isEndIconVisible = false
            binding.targetTimeLayout.isEndIconVisible = false
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!editor.dirty) { findNavController().navigateUp(); return }
                if (dialog?.isShowing == true) return
                dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.discard_title).setMessage(R.string.discard_body)
                    .setNegativeButton(R.string.keep_editing, null)
                    .setPositiveButton(R.string.discard) { _, _ -> editor.markApplied(); findNavController().navigateUp() }.show()
            }
        })
        collectStarted { editor.draft.collect(::renderDraft) }
    }
    private fun renderDraft(draft: EditorDraft) {
        rendering = true
        with(binding) {
            channel.setText(getString(draft.channel.label), false)
            contentType.setSimpleItems(PreviewType.forChannel(draft.channel).map { getString(it.label) }.toTypedArray())
            contentType.setText(getString(draft.type.label), false)
            if (titleInput.text?.toString() != draft.title) titleInput.setText(draft.title)
            if (targetDate.text?.toString() != draft.date) targetDate.setText(draft.date)
            if (targetTime.text?.toString() != draft.time) targetTime.setText(draft.time)
            if (caption.text?.toString() != draft.caption) caption.setText(draft.caption)
            if (description.text?.toString() != draft.description) description.setText(draft.description)
            if (hashtags.text?.toString() != draft.hashtags) hashtags.setText(draft.hashtags)
            captionLayout.hint = getString(if (draft.channel == PreviewChannel.BLOG) R.string.blog_summary else R.string.caption_hint)
            descriptionLayout.hint = getString(if (draft.channel == PreviewChannel.BLOG) R.string.blog_body else R.string.video_description)
            reminderSwitch.isChecked = draft.reminders.enabled
            configureReminders(reminderOffsets, draft.reminders) { offset -> editor.update { copy(reminders = reminders.toggle(offset)) } }
            reminderSummary.text = requireContext().reminderLabel(draft.reminders)
            scheduleSummary.text = getString(R.string.schedule_summary, draft.date, draft.time, java.time.ZoneId.systemDefault().id)
            val scheduled = runCatching { LocalDate.parse(draft.date).atTime(LocalTime.parse(draft.time)) }.getOrNull()
            targetDateLayout.helperText = if (scheduled != null && scheduled.isBefore(LocalDateTime.now())) getString(R.string.schedule_past) else null
            val primary = draft.media.firstOrNull { !it.isThumbnail }
            mediaImage.setImageResource(primary?.kind?.icon ?: R.drawable.ic_photo)
            mediaStageLabel.text = requireContext().mediaLabel(primary)
        }
        if (renderedMedia != draft.media) renderAttachments(draft.media)
        rendering = false
    }
    private fun renderAttachments(media: List<PreviewMedia>) {
        renderedMedia = media
        binding.mediaItems.removeAllViews()
        media.forEachIndexed { index, item ->
            val row = ItemMediaAttachmentBinding.inflate(layoutInflater, binding.mediaItems, false)
            row.fileName.text = item.fileName
            row.fileInfo.text = getString(R.string.media_attachment_details, requireContext().mediaLabel(item),
                android.text.format.Formatter.formatFileSize(requireContext(), item.fileSize),
                item.durationMs?.let { getString(R.string.media_duration_format, it / 60000, it / 1000 % 60) } ?: getString(item.kind.label))
            row.removeMedia.setOnClickListener { editor.update { copy(media = this.media.filterNot { it.id == item.id }) } }
            row.replaceMedia.setOnClickListener { replace(item) }
            row.moveUp.isEnabled = index > 0
            row.moveDown.isEnabled = index < media.lastIndex
            row.moveUp.setOnClickListener { editor.update { copy(media = PublishingRules.moveMedia(this.media, index, -1)) } }
            row.moveDown.setOnClickListener { editor.update { copy(media = PublishingRules.moveMedia(this.media, index, 1)) } }
            binding.mediaItems.addView(row.root)
        }
    }
    private fun addExamples(kind: MediaKind, thumbnail: Boolean = false) {
        val current = editor.draft.value.media
        val next = (current.maxOfOrNull { it.id } ?: 0) + 1
        val additions = if (thumbnail) listOf(MediaExamples.photo(next, true)) else
            if (kind == MediaKind.VIDEO) listOf(MediaExamples.video(next)) else (0..2).map { MediaExamples.photo(next + it) }
        val retained = if (thumbnail) current.filterNot { it.isThumbnail } else current
        if (retained.size + additions.size > 12) { Snackbar.make(binding.root, R.string.media_limit, Snackbar.LENGTH_LONG).show(); return }
        editor.update { copy(media = retained + additions) }
    }
    private fun replace(item: PreviewMedia) {
        val labels = intArrayOf(R.string.attach_video, R.string.attach_photos, R.string.media_unavailable_option)
        dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.media_replace_title)
            .setItems(labels.map(::getString).toTypedArray()) { _, which ->
                val replacement = when (which) {
                    0 -> MediaExamples.video(item.id)
                    1 -> MediaExamples.photo(item.id, item.isThumbnail)
                    else -> item.copy(access = MediaAccess.UNAVAILABLE)
                }
                editor.update { copy(media = media.map { if (it.id == item.id) replacement else it }) }
            }.show()
    }
    private fun pickDate() {
        if (!binding.targetDate.isEnabled || dateDialog?.isShowing == true) return
        val date = runCatching { LocalDate.parse(editor.draft.value.date) }.getOrDefault(LocalDate.now())
        dateDialog = DatePickerDialog(requireContext(), { _, year, month, day ->
            editor.update { copy(date = LocalDate.of(year, month + 1, day).toString(), scheduleSpecified = true) }
            binding.targetDateLayout.error = null
        }, date.year, date.monthValue - 1, date.dayOfMonth).also { it.show() }
    }
    private fun pickTime() {
        if (!binding.targetTime.isEnabled || timeDialog?.isShowing == true) return
        val time = runCatching { LocalTime.parse(editor.draft.value.time) }.getOrDefault(LocalTime.of(18, 0))
        timeDialog = TimePickerDialog(requireContext(), { _, hour, minute ->
            editor.update { copy(time = LocalTime.of(hour, minute).toString(), scheduleSpecified = true) }
            binding.targetTimeLayout.error = null
        }, time.hour, time.minute, true).also { it.show() }
    }
    private fun applyPreview() {
        if (applying) return
        val draft = editor.draft.value
        binding.titleInputLayout.error = if (PreviewRules.validTitle(draft.title)) null else getString(R.string.title_error)
        binding.targetDateLayout.error = if (PreviewRules.validDate(draft.date)) null else getString(R.string.date_error)
        binding.targetTimeLayout.error = if (PreviewRules.validTime(draft.time)) null else getString(R.string.time_error)
        if (!PreviewRules.validDraft(draft)) {
            if (!PreviewRules.validTitle(draft.title)) binding.titleInput.requestFocus()
            Snackbar.make(binding.root, R.string.form_error, Snackbar.LENGTH_LONG).show()
            return
        }
        applying = true; binding.save.isEnabled = false
        if (preview.applyDraft(contentId, draft) != null) {
            editor.markApplied(); preview.setMode(PreviewMode.READY)
            Snackbar.make(requireActivity().findViewById(R.id.main_root), R.string.preview_applied, Snackbar.LENGTH_LONG).show()
            findNavController().navigateUp()
        } else {
            applying = false; binding.save.isEnabled = true
            Snackbar.make(binding.root, R.string.missing_body, Snackbar.LENGTH_LONG).show()
        }
    }
    override fun onDestroyView() {
        dateDialog?.dismiss(); dateDialog = null
        timeDialog?.dismiss(); timeDialog = null
        dialog?.dismiss(); dialog = null
        renderedMedia = null
        super.onDestroyView()
    }
}
