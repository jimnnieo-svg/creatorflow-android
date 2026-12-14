package com.jimin.creatorflow.ui.growth

import android.app.DatePickerDialog
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.DialogMetricBinding
import com.jimin.creatorflow.ui.preview.*
import kotlinx.coroutines.launch
import java.time.LocalDate

fun Fragment.editMetric(model: WorkspaceViewModel, record: MetricRecord? = null): AlertDialog {
    val input = DialogMetricBinding.inflate(layoutInflater)
    var channel = record?.channel ?: model.growthState.value.filter.channel ?: PreviewChannel.YOUTUBE
    var type = record?.metric ?: GrowthMetric.VIEWS
    var day = record?.date ?: LocalDate.now()
    input.metricChannel.setSimpleItems(PreviewChannel.entries.map { getString(it.label) }.toTypedArray())
    fun renderType() {
        if (type !in GrowthMetric.forChannel(channel)) type = GrowthMetric.VIEWS
        input.metricType.setSimpleItems(GrowthMetric.forChannel(channel).map { getString(it.label) }.toTypedArray())
        input.metricType.setText(getString(type.label), false)
    }
    input.metricChannel.setText(getString(channel.label), false)
    input.metricChannel.setOnItemClickListener { _, _, position, _ -> channel = PreviewChannel.entries[position]; renderType() }
    renderType()
    input.metricType.setOnItemClickListener { _, _, position, _ -> type = GrowthMetric.forChannel(channel)[position] }
    input.metricDate.setText(day.toString())
    input.metricDate.setOnClickListener {
        DatePickerDialog(requireContext(), { _, year, month, date -> day = LocalDate.of(year, month+1, date); input.metricDate.setText(day.toString()) }, day.year, day.monthValue-1, day.dayOfMonth).show()
    }
    if (record != null) {
        input.metricValue.setText(String.format(java.util.Locale.ROOT, "%d", record.value))
        input.metricChannel.isEnabled = false; input.metricType.isEnabled = false; input.metricDate.isEnabled = false
    }
    val dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.metric_editor).setView(input.root)
        .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.save_content, null).create()
    fun persist(overwrite: Boolean) {
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            model.write { model.graph.repository.saveMetric(channel, day.toString(), type, input.metricValue.text?.toString().orEmpty(), overwrite) }
                .onSuccess { saved ->
                    if (saved) { dialog.dismiss(); Snackbar.make(requireView(), R.string.saved, Snackbar.LENGTH_LONG).show() }
                    else MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.metric_overwrite).setMessage(R.string.metric_overwrite_body)
                        .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.confirm) { _, _ -> persist(true) }.show()
                }.onFailure { input.metricValueLayout.error = it.message }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = true
        }
    }
    dialog.setOnShowListener { dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { persist(record != null) } }
    dialog.show()
    return dialog
}
