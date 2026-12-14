package com.jimin.creatorflow.ui.add

import android.app.DatePickerDialog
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
import com.jimin.creatorflow.ui.common.BindingFragment
import com.jimin.creatorflow.ui.preview.*
import java.time.LocalDate

class ContentAddFragment : BindingFragment<FragmentContentAddBinding>(FragmentContentAddBinding::inflate) {
    private val preview: PreviewViewModel by activityViewModels()
    private val editor: EditorViewModel by viewModels()
    private var rendering = false
    private var applying = false
    private var dateDialog: DatePickerDialog? = null
    private var discardDialog: AlertDialog? = null
    private val contentId: Long? get() = arguments?.getLong("contentId", -1)?.takeIf { it > 0 }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val existing = contentId?.let { id -> preview.items.value.find { it.id == id } }
        editor.initialize(existing)
        binding.heading.setText(if (contentId == null) R.string.add_heading else R.string.edit_heading)
        binding.channel.setSimpleItems(PreviewChannel.entries.map { getString(it.label) }.toTypedArray())
        binding.channel.setOnItemClickListener { _, _, position, _ ->
            editor.update { copy(channel = PreviewChannel.entries[position]) }
        }
        binding.contentType.setOnItemClickListener { _, _, position, _ ->
            val types = PreviewType.forChannel(editor.draft.value.channel)
            editor.update { copy(type = types[position]) }
        }
        binding.titleInput.doAfterTextChanged { if (!rendering) {
            editor.update { copy(title = it?.toString().orEmpty()) }
            binding.titleInputLayout.error = null
        } }
        binding.caption.doAfterTextChanged { if (!rendering) editor.update { copy(caption = it?.toString().orEmpty()) } }
        binding.hashtags.doAfterTextChanged { if (!rendering) editor.update { copy(hashtags = it?.toString().orEmpty()) } }
        binding.targetDate.setOnClickListener { pickDate() }
        binding.targetDateLayout.setEndIconOnClickListener { pickDate() }
        binding.save.setOnClickListener { applyPreview() }
        binding.cancel.setOnClickListener { requireActivity().onBackPressedDispatcher.onBackPressed() }
        if (contentId != null && existing == null) {
            binding.heading.setText(R.string.missing_title)
            binding.editorNote.setText(R.string.missing_body)
            listOf(binding.channel, binding.contentType, binding.titleInput, binding.targetDate, binding.caption, binding.hashtags, binding.save).forEach { it.isEnabled = false }
            binding.targetDateLayout.isEndIconVisible = false
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!editor.dirty) { findNavController().navigateUp(); return }
                if (discardDialog?.isShowing == true) return
                discardDialog = MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.discard_title).setMessage(R.string.discard_body)
                    .setNegativeButton(R.string.keep_editing, null)
                    .setPositiveButton(R.string.discard) { _, _ -> editor.markApplied(); findNavController().navigateUp() }
                    .show()
            }
        })
        collectStarted { editor.draft.collect { draft -> renderDraft(draft) } }
    }

    private fun renderDraft(draft: EditorDraft) {
        rendering = true
        with(binding) {
            channel.setText(getString(draft.channel.label), false)
            contentType.setSimpleItems(PreviewType.forChannel(draft.channel).map { getString(it.label) }.toTypedArray())
            contentType.setText(getString(draft.type.label), false)
            if (titleInput.text?.toString() != draft.title) titleInput.setText(draft.title)
            if (targetDate.text?.toString() != draft.date) targetDate.setText(draft.date)
            if (caption.text?.toString() != draft.caption) caption.setText(draft.caption)
            if (hashtags.text?.toString() != draft.hashtags) hashtags.setText(draft.hashtags)
        }
        rendering = false
    }
    private fun pickDate() {
        if (!binding.targetDate.isEnabled || dateDialog?.isShowing == true) return
        val date = runCatching { LocalDate.parse(editor.draft.value.date) }.getOrDefault(LocalDate.now())
        dateDialog = DatePickerDialog(requireContext(), { _, year, month, day ->
            editor.update { copy(date = LocalDate.of(year, month + 1, day).toString()) }
            binding.targetDateLayout.error = null
        }, date.year, date.monthValue - 1, date.dayOfMonth).also { it.show() }
    }
    private fun applyPreview() {
        if (applying) return
        val draft = editor.draft.value
        binding.titleInputLayout.error = if (PreviewRules.validTitle(draft.title)) null else getString(R.string.title_error)
        binding.targetDateLayout.error = if (PreviewRules.validDate(draft.date)) null else getString(R.string.date_error)
        if (!PreviewRules.validDraft(draft)) {
            if (!PreviewRules.validTitle(draft.title)) binding.titleInput.requestFocus()
            Snackbar.make(binding.root, R.string.form_error, Snackbar.LENGTH_LONG).show()
            return
        }
        applying = true
        binding.save.isEnabled = false
        if (preview.applyDraft(contentId, draft) != null) {
            editor.markApplied()
            preview.setMode(PreviewMode.READY)
            Snackbar.make(requireActivity().findViewById(R.id.main_root), R.string.preview_applied, Snackbar.LENGTH_LONG).show()
            findNavController().navigateUp()
        } else {
            applying = false
            binding.save.isEnabled = true
            Snackbar.make(binding.root, R.string.missing_body, Snackbar.LENGTH_LONG).show()
        }
    }
    override fun onDestroyView() {
        dateDialog?.dismiss(); dateDialog = null
        discardDialog?.dismiss(); discardDialog = null
        super.onDestroyView()
    }
}
