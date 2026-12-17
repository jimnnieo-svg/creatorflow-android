package com.jimin.creatorflow.ocr

import android.app.Dialog
import android.os.Bundle
import androidx.core.view.isVisible
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.DialogOcrCandidateBinding
import com.jimin.creatorflow.ui.preview.*

class CandidateEditorDialog: DialogFragment() {
    private val model: OcrSessionViewModel by activityViewModels()
    private var binding: DialogOcrCandidateBinding?=null
    private var channel: PreviewChannel?=null
    private var metric=GrowthMetric.VIEWS
    private var kind=MeasurementKind.UNKNOWN
    private var expanded=false
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val c=model.state.value.candidates.find { it.id==requireArguments().getString("candidate") }
            ?:return MaterialAlertDialogBuilder(requireContext()).setMessage(R.string.ocr_missing).setPositiveButton(R.string.ocr_close,null).create()
        val input=DialogOcrCandidateBinding.inflate(layoutInflater);binding=input
        channel=savedInstanceState?.getString("channel")?.let(PreviewChannel::valueOf)?:c.channel
        metric=savedInstanceState?.getString("metric")?.let(GrowthMetric::valueOf)?:c.metric
        kind=savedInstanceState?.getString("kind")?.let(MeasurementKind::valueOf)?:c.kind
        expanded=savedInstanceState?.getBoolean("expanded")?:runCatching { c.validated() }.isSuccess
        input.candidateChannel.setSimpleItems(PreviewChannel.entries.map { getString(it.label) }.toTypedArray())
        input.candidateChannel.setText(channel?.let { getString(it.label) }.orEmpty(),false)
        fun types() { input.candidateMetric.setSimpleItems((channel?.let { GrowthMetric.availableForChannel(it) }?:GrowthMetric.entries).map { getString(it.label) }.toTypedArray());input.candidateMetric.setText(getString(metric.label),false) }
        types()
        input.candidateChannel.setOnItemClickListener { _,_,position,_->channel=PreviewChannel.entries[position];types() }
        input.candidateMetric.setOnItemClickListener { _,_,position,_-> metric=(channel?.let { GrowthMetric.availableForChannel(it) }?:GrowthMetric.entries)[position] }
        input.candidateKind.setSimpleItems(MeasurementKind.entries.filterNot { it==MeasurementKind.UNKNOWN }.map { getString(it.label()) }.toTypedArray())
        input.candidateKind.setText(if(kind==MeasurementKind.UNKNOWN)""else getString(kind.label()),false)
        fun fields() {
            input.candidateChannelLayout.isVisible=expanded||c.channel==null||!c.channelConfirmed
            input.candidateMetricLayout.isVisible=expanded
            input.candidateNumberLayout.isVisible=expanded||c.number==null
            input.candidateKindLayout.isVisible=expanded||c.kind==MeasurementKind.UNKNOWN
            input.candidateDateLayout.isVisible=expanded||c.recordedDate==null&&kind !in setOf(MeasurementKind.PERIOD_TOTAL,MeasurementKind.PERIOD_DELTA)
            val period=kind in setOf(MeasurementKind.PERIOD_TOTAL,MeasurementKind.PERIOD_DELTA)
            input.candidateStartLayout.isVisible=period&&(expanded||c.periodStart==null&&c.periodDays==null)
            input.candidateEndLayout.isVisible=period&&(expanded||c.periodEnd==null)
            input.confirmChannel.isVisible=expanded||!c.channelConfirmed
        }
        input.candidateKind.setOnItemClickListener { _,_,position,_->kind=MeasurementKind.entries.filterNot { it==MeasurementKind.UNKNOWN }[position];fields() }
        input.candidateNumber.setText(savedInstanceState?.getString("number")?:c.number?.let { if(it.unit==MetricUnit.DURATION_MS)it.value.toString()+"ms" else it.value.toString() }.orEmpty())
        input.candidateDate.setText(savedInstanceState?.getString("date")?:c.recordedDate.orEmpty())
        input.candidateStart.setText(savedInstanceState?.getString("start")?:c.periodStart.orEmpty())
        input.candidateEnd.setText(savedInstanceState?.getString("end")?:c.periodEnd.orEmpty())
        input.confirmChannel.isChecked=savedInstanceState?.getBoolean("confirmed")?:c.channelConfirmed
        input.editAllFields.setOnClickListener { expanded=true;fields() };fields()
        val dialog=MaterialAlertDialogBuilder(requireContext(),R.style.ThemeOverlay_CreatorFlow_MetricDialog).setTitle(c.metric.label)
            .setView(input.root).setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.ocr_apply,null).create()
        dialog.setOnShowListener { dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            try {
                val text=input.candidateNumber.text?.toString().orEmpty()
                val parsed=requireNotNull(NumberParser.parse(text,metric==GrowthMetric.WATCH_TIME)) { getString(R.string.ocr_number_hint) }
                val period=kind in setOf(MeasurementKind.PERIOD_TOTAL,MeasurementKind.PERIOD_DELTA)
                var date=input.candidateDate.text?.toString()?.trim()?.ifBlank { null }
                var start=if(period)input.candidateStart.text?.toString()?.trim()?.ifBlank { null }else null
                val end=if(period)input.candidateEnd.text?.toString()?.trim()?.ifBlank { null }else null
                if(period&&end!=null) {
                    if(start==null&&c.periodDays!=null)start=java.time.LocalDate.parse(end).minusDays(c.periodDays-1L).toString()
                    if(date==null)date=end
                }
                val edits=linkedSetOf<String>()
                if(c.channel!=channel)edits+="channel";if(c.metric!=metric)edits+="metric";if(c.kind!=kind)edits+="kind"
                if(c.recordedDate!=date)edits+="recordedDate";if(c.periodStart!=start)edits+="periodStart";if(c.periodEnd!=end)edits+="periodEnd"
                if(c.number?.value!=parsed.value||c.number?.unit!=parsed.unit)edits+="number"
                if(!c.channelConfirmed&&input.confirmChannel.isChecked)edits+="channel_confirmation"
                val next=c.copy(channel=channel,metric=metric,kind=kind,number=if("number" in edits)parsed.copy(raw=c.number?.raw?:text) else c.number,
                    recordedDate=date,periodStart=start,periodEnd=end,periodDays=Measurement.days(start,end),issues=emptyList(),
                    correctedFields=c.correctedFields+edits,channelConfirmed=input.confirmChannel.isChecked)
                next.copy(selected=true).validated();model.update(next);dismiss()
            } catch(e: Exception) { input.candidateError.text=e.message?:getString(R.string.form_error) }
        } }
        return dialog
    }
    override fun onSaveInstanceState(outState: Bundle) {
        channel?.let { outState.putString("channel",it.name) };outState.putString("metric",metric.name);outState.putString("kind",kind.name);outState.putBoolean("expanded",expanded)
        binding?.let { outState.putString("number",it.candidateNumber.text.toString());outState.putString("date",it.candidateDate.text.toString());outState.putString("start",it.candidateStart.text.toString());outState.putString("end",it.candidateEnd.text.toString());outState.putBoolean("confirmed",it.confirmChannel.isChecked) }
        super.onSaveInstanceState(outState)
    }
    override fun onDestroyView() { binding=null;super.onDestroyView() }
}
