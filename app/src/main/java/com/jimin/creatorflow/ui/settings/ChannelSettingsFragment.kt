package com.jimin.creatorflow.ui.settings

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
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
import kotlinx.coroutines.flow.combine

class ChannelSettingsFragment : BindingFragment<FragmentChannelSettingsBinding>(FragmentChannelSettingsBinding::inflate) {
    private val model: PreviewViewModel by activityViewModels()
    private val header = SingleBindingAdapter(ItemSettingsHeaderBinding::inflate)
    private val channels = ChannelAdapter { channel ->
        model.clearFilters(); model.setChannel(channel)
        findNavController().navigate(R.id.action_settings_to_list)
    }
    private val footer = SingleBindingAdapter(ItemSettingsFooterBinding::inflate)
    private var dialog: AlertDialog? = null
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.settingsList.layoutManager = LinearLayoutManager(requireContext())
        binding.settingsList.adapter = sections(header, channels, footer)
        header.render { h -> h.workspaceSummary.text = getString(R.string.workspace_summary_format, PreviewChannel.entries.size) }
        collectStarted {
            combine(model.items, model.reminderDefaults) { data, defaults -> data to defaults }.collect { (data, defaults) ->
                channels.submitList(PreviewChannel.entries.map { channel ->
                    val items = data.filter { it.channel == channel }
                    ChannelSummary(channel, items.size, items.count { it.status == PreviewStatus.PUBLISHED }, items.sumOf { it.views })
                })
                footer.render { f ->
                    f.managementPanel.clipToOutline = true
                    f.defaultReminderSwitch.setOnCheckedChangeListener(null)
                    f.defaultReminderSwitch.isChecked = defaults.enabled
                    f.defaultReminderSwitch.setOnCheckedChangeListener { _, checked -> model.updateDefaults(model.reminderDefaults.value.copy(enabled = checked)) }
                    configureReminders(f.defaultReminderOffsets, defaults) { offset -> model.updateDefaults(model.reminderDefaults.value.toggle(offset)) }
                    listOf(f.templates, f.hashtagsPresets, f.mediaStorage, f.backup, f.restore).forEach { it.setOnClickListener { showPlanned(requireContext()) } }
                    f.developerPreview.setOnClickListener { showPreviewTools(requireContext(), model) }
                    val version = requireContext().packageManager.getPackageInfo(requireContext().packageName, 0).versionName
                    f.appVersion.text = getString(R.string.app_version_format, version)
                    f.resetSamples.setOnClickListener {
                        if (dialog?.isShowing != true) dialog = MaterialAlertDialogBuilder(requireContext())
                            .setTitle(R.string.reset_title).setMessage(R.string.reset_body)
                            .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.confirm) { _, _ ->
                                model.reset()
                                Snackbar.make(binding.root, R.string.reset_done, Snackbar.LENGTH_LONG).show()
                            }.show()
                    }
                }
            }
        }
    }
    override fun onDestroyView() {
        binding.settingsList.adapter = null
        dialog?.dismiss(); dialog = null
        super.onDestroyView()
    }
}
