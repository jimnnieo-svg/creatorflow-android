package com.jimin.creatorflow.ui.settings

import android.os.Bundle
import android.view.View
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.appcompat.app.AlertDialog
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
import kotlinx.coroutines.flow.combine

class ChannelSettingsFragment : BindingFragment<FragmentChannelSettingsBinding>(FragmentChannelSettingsBinding::inflate) {
    private val model: WorkspaceViewModel by activityViewModels()
    private val header = SingleBindingAdapter(ItemSettingsHeaderBinding::inflate)
    private val channels = ChannelAdapter { channel -> channelActions(channel) }
    private val footer = SingleBindingAdapter(ItemSettingsFooterBinding::inflate)
    private var dialog: AlertDialog? = null
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.settingsList.layoutManager = LinearLayoutManager(requireContext())
        binding.settingsList.adapter = sections(header, channels, footer)
        header.render { h -> h.workspaceSummary.text = getString(R.string.workspace_summary_format, PreviewChannel.entries.size) }
        collectStarted {
            combine(model.state, model.channels, model.reminderDefaults) { state, rows, defaults -> Triple(state, rows, defaults) }.collect { (state, rows, defaults) ->
                val data = state.items
                channels.submitList(PreviewChannel.entries.map { channel ->
                    val items = data.filter { it.channel == channel }
                    val row = rows.find { it.type == channel }
                    val latest = state.metrics.filter { it.channel == channel && it.metric == GrowthMetric.VIEWS && it.kind == com.jimin.creatorflow.ocr.MeasurementKind.CUMULATIVE_SNAPSHOT }.maxByOrNull { it.date }
                    ChannelSummary(channel, items.size, items.count { it.status == PreviewStatus.PUBLISHED }, latest?.value ?: 0, row?.name.orEmpty(), row?.accountName.orEmpty())
                })
                footer.render { f ->
                    f.managementPanel.clipToOutline = true
                    f.defaultReminderSwitch.setOnCheckedChangeListener(null)
                    f.defaultReminderSwitch.isChecked = defaults.enabled
                    f.defaultReminderSwitch.setOnCheckedChangeListener { _, checked -> model.updateDefaults(model.reminderDefaults.value.copy(enabled = checked)) }
                    configureReminders(f.defaultReminderOffsets, defaults) { offset -> model.updateDefaults(model.reminderDefaults.value.toggle(offset)) }
                    listOf(f.templates, f.hashtagsPresets, f.mediaStorage, f.backup, f.restore).forEach { it.setOnClickListener { showPlanned(requireContext()) } }
                    f.permissionPreviewNote.text = model.graph.reminders.status()
                    f.notificationSettings.setOnClickListener {
                        startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, requireContext().packageName))
                    }
                    f.exactAlarmSettings.isVisible = Build.VERSION.SDK_INT >= 31
                    f.exactAlarmSettings.setOnClickListener {
                        if (Build.VERSION.SDK_INT >= 31) startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, "package:${requireContext().packageName}".toUri()))
                    }
                    f.createSamples.setOnClickListener { model.createSamples() }
                    val version = requireContext().packageManager.getPackageInfo(requireContext().packageName, 0).versionName
                    f.appVersion.text = getString(R.string.app_version_format, version)
                    f.resetSamples.setOnClickListener {
                        if (dialog?.isShowing != true) dialog = MaterialAlertDialogBuilder(requireContext())
                            .setTitle(R.string.reset_title).setMessage(R.string.reset_body)
                            .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.confirm) { _, _ ->
                                viewLifecycleOwner.lifecycleScope.launch {
                                    model.reset().onSuccess { Snackbar.make(binding.root, R.string.reset_done, Snackbar.LENGTH_LONG).show() }
                                        .onFailure { Snackbar.make(binding.root, R.string.save_failed, Snackbar.LENGTH_LONG).show() }
                                }
                            }.show()
                    }
                }
            }
        }
    }
    private fun channelActions(channel: PreviewChannel) {
        dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(channel.label)
            .setItems(arrayOf(getString(R.string.channel_edit), getString(R.string.list_heading))) { _, action ->
                if (action == 1) {
                    model.clearFilters(); model.setChannel(channel); findNavController().navigate(R.id.action_settings_to_list)
                } else editChannel(channel)
            }.show()
    }
    private fun editChannel(channel: PreviewChannel) {
        val row = model.channels.value.find { it.type == channel } ?: return
        val input = DialogChannelBinding.inflate(layoutInflater)
        input.channelName.setText(row.name); input.accountName.setText(row.accountName); input.profileUrl.setText(row.profileUrl)
        dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.channel_edit).setView(input.root)
            .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.save_content, null).create().also { current ->
                current.setOnShowListener { current.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                    current.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false
                    viewLifecycleOwner.lifecycleScope.launch {
                        model.write { model.graph.repository.updateChannel(channel, input.channelName.text.toString(), input.accountName.text.toString(), input.profileUrl.text.toString()) }
                            .onSuccess { current.dismiss() }.onFailure { input.channelNameLayout.error = it.message }
                        current.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = true
                    }
                } }; current.show()
            }
    }
    override fun onDestroyView() {
        binding.settingsList.adapter = null
        dialog?.dismiss(); dialog = null
        super.onDestroyView()
    }
}
