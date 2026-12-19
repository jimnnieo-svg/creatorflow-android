package com.jimin.creatorflow.ui.growth

import android.app.Dialog
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.jimin.creatorflow.R
import com.jimin.creatorflow.data.MetricRevision
import com.jimin.creatorflow.data.MetricWriteResult
import com.jimin.creatorflow.ocr.*
import com.jimin.creatorflow.databinding.DialogMetricBinding
import com.jimin.creatorflow.ui.preview.*
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

fun Fragment.editMetric(model: WorkspaceViewModel, record: MetricRecord? = null) {
    if (parentFragmentManager.findFragmentByTag(MetricEditorDialog.TAG) != null) return
    MetricEditorDialog().apply {
        arguments = bundleOf("channel" to (record?.channel ?: model.growthState.value.filter.channel ?: PreviewChannel.YOUTUBE).name,
            "type" to (record?.metric ?: GrowthMetric.VIEWS).name, "day" to (record?.date ?: LocalDate.now()).toString(),
            "value" to (record?.rawNumberText?.ifBlank { record.value.toString() }).orEmpty(), "id" to (record?.id ?: 0), "revision" to (record?.updatedAt ?: 0),
            "storedValue" to (record?.value ?: 0L), "kind" to (record?.kind ?: Measurement.defaultKind(record?.metric?:GrowthMetric.VIEWS)).name,
            "unit" to (record?.unit ?: MetricUnit.COUNT).name, "periodStart" to record?.periodStart, "periodEnd" to record?.periodEnd,
            "estimated" to (record?.estimated ?: false), "rawNumberText" to record?.rawNumberText.orEmpty(),"source" to record?.source?.name)
    }.show(parentFragmentManager, MetricEditorDialog.TAG)
}

/** FragmentManager restores the dialog and draft after rotation; all text remains local. */
class MetricEditorDialog : DialogFragment() {
    private val model: WorkspaceViewModel by activityViewModels()
    private var binding: DialogMetricBinding? = null
    private lateinit var channel: PreviewChannel
    private lateinit var type: GrowthMetric
    private lateinit var day: LocalDate
    private var editingRecord: MetricRecord? = null
    private var value = ""
    private var pending: MetricRevision? = null
    private var confirmation: androidx.appcompat.app.AlertDialog? = null
    private var writing = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val state = savedInstanceState ?: requireArguments()
        channel = PreviewChannel.valueOf(requireNotNull(state.getString("channel")))
        type = GrowthMetric.valueOf(requireNotNull(state.getString("type")))
        day = LocalDate.parse(state.getString("day"))
        value = state.getString("value").orEmpty()
        val id = requireArguments().getLong("id")
        if (id > 0) {
            val args=requireArguments()
            pending = MetricRevision(id,args.getLong("revision"),args.getLong("storedValue"))
            editingRecord=MetricRecord(channel,day,type,args.getLong("storedValue"),MetricSource.valueOf(args.getString("source")?:"MANUAL"),false,id,
                args.getLong("revision"),MeasurementKind.valueOf(args.getString("kind")?:Measurement.defaultKind(type).name),
                MetricUnit.valueOf(args.getString("unit")?:MetricUnit.COUNT.name),args.getString("periodStart"),args.getString("periodEnd"),
                args.getBoolean("estimated"),args.getString("rawNumberText").orEmpty())
        }
    }
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val input = DialogMetricBinding.inflate(layoutInflater)
        binding = input
        input.metricChannel.setSimpleItems(PreviewChannel.entries.map { getString(it.label) }.toTypedArray())
        fun renderType() {
            val metrics=GrowthDashboardCalculator.availableMetrics(channel)
            if (type !in metrics) type = GrowthMetric.VIEWS
            input.metricType.setSimpleItems(metrics.map { getString(it.label) }.toTypedArray())
            input.metricType.setText(getString(type.label), false)
        }
        input.metricChannel.setText(getString(channel.label), false)
        input.metricChannel.setOnItemClickListener { _, _, position, _ -> channel = PreviewChannel.entries[position]; renderType() }
        renderType()
        input.metricType.setOnItemClickListener { _, _, position, _ -> type = GrowthDashboardCalculator.availableMetrics(channel)[position] }
        input.metricDate.setText(day.toString())
        fun attachPicker(picker: MaterialDatePicker<Long>) {
            picker.clearOnPositiveButtonClickListeners()
            picker.addOnPositiveButtonClickListener { selected ->
                day = Instant.ofEpochMilli(selected).atZone(ZoneOffset.UTC).toLocalDate()
                binding?.metricDate?.setText(day.toString())
            }
        }
        (childFragmentManager.findFragmentByTag("metric-date") as? MaterialDatePicker<*>)?.let {
            @Suppress("UNCHECKED_CAST") attachPicker(it as MaterialDatePicker<Long>)
        }
        input.metricDate.setOnClickListener {
            if (childFragmentManager.findFragmentByTag("metric-date") == null) {
                val picker = MaterialDatePicker.Builder.datePicker().setTitleText(R.string.metric_date)
                    .setSelection(day.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()).build()
                attachPicker(picker); picker.show(childFragmentManager, "metric-date")
            }
        }
        val editing = requireArguments().getLong("id") > 0
        input.metricChannel.isEnabled = !editing; input.metricType.isEnabled = !editing; input.metricDate.isEnabled = !editing
        if(editing) {
            input.metricValueLayout.hint=getString(if(type==GrowthMetric.WATCH_TIME)R.string.metric_value_duration else R.string.metric_value_correct)
            input.metricValue.inputType=android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            input.metricValue.maxLines=1
        }
        input.metricValue.setText(value)
        input.metricCancel.setOnClickListener { if (!writing) dismiss() }
        input.metricSave.setOnClickListener { persist(pending) }
        input.metricValue.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_DONE) { persist(pending); true } else false
        }
        return MaterialAlertDialogBuilder(requireContext(), R.style.ThemeOverlay_CreatorFlow_MetricDialog).setView(input.root).create()
    }
    private fun persist(expected: MetricRevision?) {
        val input = binding ?: return
        if (writing) return
        val text = input.metricValue.text?.toString().orEmpty()
        val requestedChannel = channel; val requestedDate = day.toString(); val requestedType = type
        input.metricValueLayout.error = null
        writing = true; isCancelable = false; input.metricSave.isEnabled = false; input.metricCancel.isEnabled = false
        lifecycleScope.launch {
            try {
                val original=editingRecord
                model.write {
                    if(original!=null) model.graph.repository.reviseMetric(original,text)
                    else model.graph.repository.saveMetric(requestedChannel, requestedDate, requestedType, text, expected)
                }
                    .onSuccess { result -> when (result) {
                        MetricWriteResult.Saved -> dismiss()
                        is MetricWriteResult.Conflict -> {
                            if(original!=null) confirmation=MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.metric_overwrite)
                                .setMessage(R.string.metric_stale_edit).setPositiveButton(R.string.confirm,null).show()
                            else confirmation = MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.metric_overwrite)
                                .setMessage(getString(R.string.metric_conflict_detail, result.current.value, text))
                                .setNegativeButton(R.string.cancel, null)
                                .setPositiveButton(R.string.confirm) { _, _ -> persist(result.current) }.show()
                        }
                    } }.onFailure { binding?.metricValueLayout?.error = it.message }
            } finally {
                writing = false; isCancelable = true
                binding?.metricSave?.isEnabled = true; binding?.metricCancel?.isEnabled = true
            }
        }
    }
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("channel", channel.name); outState.putString("type", type.name)
        outState.putString("day", day.toString()); outState.putString("value", binding?.metricValue?.text?.toString() ?: value)
        super.onSaveInstanceState(outState)
    }
    override fun onDestroyView() { confirmation?.dismiss(); confirmation = null; binding = null; super.onDestroyView() }
    companion object { const val TAG = "metric-editor" }
}
