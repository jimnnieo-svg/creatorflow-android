package com.jimin.creatorflow.ui.add

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.FragmentContentAddBinding
import com.jimin.creatorflow.databinding.ItemMediaAttachmentBinding
import com.jimin.creatorflow.ui.common.*
import com.jimin.creatorflow.ui.preview.*
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.*

class ContentAddFragment : BindingFragment<FragmentContentAddBinding>(FragmentContentAddBinding::inflate) {
    private val model: WorkspaceViewModel by activityViewModels()
    private val editor: EditorViewModel by viewModels()
    private var rendering = false
    private var dateDialog: DatePickerDialog? = null
    private var timeDialog: TimePickerDialog? = null
    private var dialog: AlertDialog? = null
    private var renderedMedia: List<PreviewMedia>? = null
    private var pendingThumbnail = false
    private var replacingId: Long? = null
    private val contentId get() = arguments?.getLong("contentId", -1)?.takeIf { it > 0 }
    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { model.resume() }
    private val singlePicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { editor.import(model.graph, listOf(it), pendingThumbnail, replacingId) }
    }
    private val photosPicker = registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { editor.import(model.graph, it) }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        pendingThumbnail = savedInstanceState?.getBoolean("pickerThumbnail") ?: false
        replacingId = savedInstanceState?.getLong("pickerReplacing", -1)?.takeIf { it != -1L }
        binding.heading.setText(if (contentId == null) R.string.add_heading else R.string.edit_heading)
        binding.channelSelector.addOnButtonCheckedListener { _, checkedId, checked ->
            if (checked) {
                val channel = when (checkedId) {
                    R.id.channel_youtube -> PreviewChannel.YOUTUBE
                    R.id.channel_blog -> PreviewChannel.BLOG
                    else -> PreviewChannel.INSTAGRAM
                }
                editor.update { copy(channel = channel) }
            }
        }
        binding.contentType.setOnItemClickListener { _, _, position, _ -> editor.update { copy(type = PreviewType.forChannel(channel)[position]) } }
        binding.titleInput.doAfterTextChanged { if (!rendering) { editor.update { copy(title = it?.toString().orEmpty()) }; binding.titleInputLayout.error = null } }
        binding.caption.doAfterTextChanged { if (!rendering) editor.update { copy(caption = it?.toString().orEmpty()) } }
        binding.description.doAfterTextChanged { if (!rendering) editor.update { copy(description = it?.toString().orEmpty()) } }
        binding.hashtags.doAfterTextChanged { if (!rendering) editor.update { copy(hashtags = it?.toString().orEmpty()) } }
        binding.targetDate.setOnClickListener { pickDate() }; binding.targetDateLayout.setEndIconOnClickListener { pickDate() }
        binding.targetTime.setOnClickListener { pickTime() }; binding.targetTimeLayout.setEndIconOnClickListener { pickTime() }
        binding.clearSchedule.setOnClickListener { editor.update { copy(scheduleSpecified = false) } }
        binding.reminderSwitch.setOnCheckedChangeListener { _, value -> if (!rendering) editor.update { copy(reminders = reminders.copy(enabled = value)) } }
        binding.addVideo.setOnClickListener { pickMedia(MediaKind.VIDEO) }
        binding.addPhotos.setOnClickListener { pickMedia(MediaKind.PHOTO) }
        binding.addThumbnail.setOnClickListener { pickMedia(MediaKind.PHOTO, true) }
        binding.cancelImport.setOnClickListener { editor.cancelImport() }
        binding.save.setOnClickListener { saveContent() }
        binding.cancel.setOnClickListener { requireActivity().onBackPressedDispatcher.onBackPressed() }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (editor.busy.value) return
                if (!editor.dirty && !editor.importing.value) { findNavController().navigateUp(); return }
                if (dialog?.isShowing == true) return
                dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.discard_title).setMessage(R.string.discard_body)
                    .setNegativeButton(R.string.keep_editing, null).setPositiveButton(R.string.discard) { _, _ ->
                        editor.cancelImport(); findNavController().navigateUp()
                    }.show()
            }
        })
        viewLifecycleOwner.lifecycleScope.launch {
            model.write { contentId?.let { model.graph.repository.get(it) } }.onSuccess { existing ->
                if (contentId != null && existing == null) { binding.heading.setText(R.string.missing_title); binding.editorNote.setText(R.string.missing_body) }
                else editor.initialize(existing, model.reminderDefaults.value)
            }.onFailure { binding.editorNote.setText(R.string.error_body) }
        }
        collectStarted { editor.draft.collect(::renderDraft) }
        collectStarted { combine(editor.loaded, editor.busy, editor.importing) { loaded, busy, importing -> Triple(loaded,busy,importing) }
            .collect { (loaded,busy,importing) ->
                val editable = loaded && !busy && !importing
                listOf(binding.channelInstagram,binding.channelYoutube,binding.channelBlog,binding.contentType,binding.titleInput,binding.caption,binding.description,binding.hashtags,
                    binding.targetDate,binding.targetTime,binding.reminderSwitch,binding.addVideo,binding.addPhotos,binding.addThumbnail,
                    binding.save,binding.clearSchedule).forEach { it.isEnabled = editable }
                binding.importProgress.isVisible = importing; binding.importStatus.isVisible = importing; binding.cancelImport.isVisible = importing
                binding.save.setText(if (busy) R.string.saving else R.string.save_content)
            } }
        collectStarted { editor.copiedBytes.collect { binding.importStatus.text = getString(R.string.importing_bytes, android.text.format.Formatter.formatFileSize(requireContext(),it)) } }
        collectStarted { editor.message.collect { if (it != null) { Snackbar.make(binding.root,it,Snackbar.LENGTH_LONG).show();editor.message.value=null } } }
        collectStarted { editor.saved.collect { if (it != null) {
            editor.saved.value=null
            Snackbar.make(requireActivity().findViewById(R.id.main_root),R.string.saved,Snackbar.LENGTH_LONG).show()
            findNavController().navigateUp()
        } } }
    }
    private fun renderDraft(draft: EditorDraft) {
        rendering=true
        with(binding) {
            channelSelector.check(when(draft.channel) {
                PreviewChannel.INSTAGRAM -> R.id.channel_instagram
                PreviewChannel.YOUTUBE -> R.id.channel_youtube
                PreviewChannel.BLOG -> R.id.channel_blog
            })
            contentType.setSimpleItems(PreviewType.forChannel(draft.channel).map { getString(it.label) }.toTypedArray())
            contentType.setText(getString(draft.type.label),false)
            if (titleInput.text.toString()!=draft.title) titleInput.setText(draft.title)
            if (caption.text.toString()!=draft.caption) caption.setText(draft.caption)
            if (description.text.toString()!=draft.description) description.setText(draft.description)
            if (hashtags.text.toString()!=draft.hashtags) hashtags.setText(draft.hashtags)
            targetDate.setText(draft.date);targetTime.setText(draft.time)
            captionLayout.hint=getString(if(draft.channel==PreviewChannel.BLOG) R.string.blog_summary else R.string.caption_hint)
            descriptionLayout.hint=getString(if(draft.channel==PreviewChannel.BLOG) R.string.blog_body else R.string.video_description)
            reminderSwitch.isChecked=draft.reminders.enabled
            configureReminders(reminderOffsets,draft.reminders) { editor.update { copy(reminders=reminders.toggle(it)) } }
            reminderSummary.text=requireContext().reminderLabel(draft.reminders)
            scheduleSummary.text=if(draft.scheduleSpecified) getString(R.string.schedule_summary,draft.date,draft.time,draft.timeZoneId) else getString(R.string.schedule_unspecified)
            targetDateLayout.helperText=if(draft.scheduleSpecified && runCatching { LocalDate.parse(draft.date).atTime(LocalTime.parse(draft.time)).isBefore(LocalDateTime.now(ZoneId.of(draft.timeZoneId))) }.getOrDefault(false)) getString(R.string.schedule_past) else null
            val media=draft.media.firstOrNull { it.isThumbnail } ?: draft.media.firstOrNull()
            mediaImage.loadMedia(media);mediaStageLabel.text=requireContext().mediaLabel(media)
            mediaStage.layoutParams = mediaStage.layoutParams.apply { height = (resources.displayMetrics.density * if (media == null) 110 else 192).toInt() }
            mediaImage.setPadding(0, 0, 0, 0)
            if (media == null) {
                val inset = (resources.displayMetrics.density * 38).toInt()
                mediaImage.setPadding(inset, inset, inset, inset)
            }
        }
        if(renderedMedia!=draft.media) renderAttachments(draft.media)
        rendering=false
    }
    private fun renderAttachments(media: List<PreviewMedia>) {
        renderedMedia=media;binding.mediaItems.removeAllViews()
        media.forEachIndexed { index,item ->
            val row=ItemMediaAttachmentBinding.inflate(layoutInflater,binding.mediaItems,false)
            row.fileName.text=item.fileName;row.fileInfo.text=requireContext().mediaDetails(item)
            row.removeMedia.setOnClickListener { editor.update { copy(media=this.media.filterNot { it.id==item.id }) } }
            row.replaceMedia.setOnClickListener { pickMedia(item.kind,item.isThumbnail,item.id) }
            row.moveUp.isEnabled=index>0;row.moveDown.isEnabled=index<media.lastIndex
            row.moveUp.setOnClickListener { editor.update { copy(media=PublishingRules.moveMedia(this.media,index,-1)) } }
            row.moveDown.setOnClickListener { editor.update { copy(media=PublishingRules.moveMedia(this.media,index,1)) } }
            binding.mediaItems.addView(row.root)
        }
    }
    private fun pickMedia(kind: MediaKind, thumbnail: Boolean=false, replacing: Long?=null) {
        if(editor.busy.value||editor.importing.value||!editor.loaded.value)return
        pendingThumbnail=thumbnail;replacingId=replacing
        if(kind==MediaKind.PHOTO&&!thumbnail&&replacing==null) photosPicker.launch(arrayOf("image/*"))
        else singlePicker.launch(arrayOf(if(kind==MediaKind.VIDEO)"video/*" else "image/*"))
    }
    private fun pickDate() {
        if(!binding.targetDate.isEnabled)return
        val date=LocalDate.parse(editor.draft.value.date)
        dateDialog=DatePickerDialog(requireContext(),{_,y,m,d -> editor.update { copy(date=LocalDate.of(y,m+1,d).toString(),scheduleSpecified=true) } },date.year,date.monthValue-1,date.dayOfMonth).also { it.show() }
    }
    private fun pickTime() {
        if(!binding.targetTime.isEnabled)return
        val time=LocalTime.parse(editor.draft.value.time)
        timeDialog=TimePickerDialog(requireContext(),{_,h,m -> editor.update { copy(time=LocalTime.of(h,m).toString(),scheduleSpecified=true) } },time.hour,time.minute,true).also { it.show() }
    }
    private fun saveContent() {
        if(!editor.loaded.value||editor.busy.value||editor.importing.value)return
        val draft=editor.draft.value
        binding.titleInputLayout.error=if(PreviewRules.validTitle(draft.title))null else getString(R.string.title_error)
        binding.targetDateLayout.error=if(PreviewRules.validDate(draft.date))null else getString(R.string.date_error)
        binding.targetTimeLayout.error=if(PreviewRules.validTime(draft.time))null else getString(R.string.time_error)
        if(!PreviewRules.validDraft(draft)) {
            val firstInvalid = when {
                !PreviewRules.validTitle(draft.title) -> binding.titleInput
                !PreviewRules.validDate(draft.date) -> binding.targetDate
                else -> binding.targetTime
            }
            firstInvalid.requestFocus()
            firstInvalid.requestRectangleOnScreen(android.graphics.Rect(0,0,firstInvalid.width,firstInvalid.height), true)
            Snackbar.make(binding.root,R.string.form_error,Snackbar.LENGTH_LONG).show()
            return
        }
        val previous=contentId?.let { id->model.items.value.find { it.id==id } }
        fun save() {
            editor.save(model,contentId)
            if(draft.reminders.enabled&&Build.VERSION.SDK_INT>=33&&!model.graph.reminders.notificationsAllowed()) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        if(previous!=null&&previous.channel!=draft.channel) dialog=MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.channel_change_title)
            .setMessage(R.string.channel_change_body).setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.confirm){_,_->save()}.show()
        else save()
    }
    override fun onSaveInstanceState(outState:Bundle) {
        outState.putBoolean("pickerThumbnail",pendingThumbnail);replacingId?.let { outState.putLong("pickerReplacing",it) };super.onSaveInstanceState(outState)
    }
    override fun onDestroyView() { dateDialog?.dismiss();timeDialog?.dismiss();dialog?.dismiss();renderedMedia=null;super.onDestroyView() }
}
