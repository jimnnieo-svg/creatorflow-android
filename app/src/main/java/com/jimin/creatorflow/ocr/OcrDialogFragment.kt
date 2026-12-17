package com.jimin.creatorflow.ocr

import android.app.Dialog
import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.*
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.jimin.creatorflow.R
import com.jimin.creatorflow.data.MetricRevision
import com.jimin.creatorflow.databinding.DialogOcrBinding
import com.jimin.creatorflow.databinding.ItemOcrResultBinding
import com.jimin.creatorflow.ui.preview.WorkspaceViewModel
import com.jimin.creatorflow.ui.growth.editMetric
import kotlinx.coroutines.*

fun FragmentActivity.showOcr() {
    if(supportFragmentManager.findFragmentByTag(OcrDialogFragment.TAG)==null) OcrDialogFragment().show(supportFragmentManager,OcrDialogFragment.TAG)
}
class OcrDialogFragment: DialogFragment() {
    private val model: OcrSessionViewModel by activityViewModels()
    private val workspace: WorkspaceViewModel by activityViewModels()
    private var binding: DialogOcrBinding?=null
    private var previewPath: String?=null
    private var previewJob: Job?=null
    private var collectionJob: Job?=null
    private var lastCards: List<OcrCandidate>?=null
    private var confirm: androidx.appcompat.app.AlertDialog?=null
    private val picker=registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { model.add(it) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        collectionJob=lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { model.state.collect(::render) } }
    }
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val input=DialogOcrBinding.inflate(layoutInflater);binding=input
        input.pickImages.setOnClickListener { picker.launch("image/*") }
        input.closeOcr.setOnClickListener { close() }
        input.cancelProcessing.setOnClickListener { model.cancel() }
        input.previousImage.setOnClickListener { model.index(-1) };input.nextImage.setOnClickListener { model.index(1) }
        input.rotateImage.setOnClickListener { model.transform(rotation=true) }
        input.cropImage.setOnClickListener { model.transform(crop=input.cropPreview.normalizedCrop()) }
        input.centerCrop.setOnClickListener { input.cropPreview.centerCrop() }
        input.resetImage.setOnClickListener { model.transform(reset=true) }
        input.retryOcr.setOnClickListener { model.analyzeActive() }
        input.saveOcr.setOnClickListener { model.save() }
        input.manualFallback.setOnClickListener { model.clear();dismiss();editMetric(workspace) }
        ViewCompat.setOnApplyWindowInsetsListener(input.root) { view,insets ->
            val bars=insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val ime=insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(bars.left,bars.top,bars.right,maxOf(bars.bottom,ime.bottom));WindowInsetsCompat.CONSUMED
        }
        return Dialog(requireContext(),R.style.Theme_CreatorFlow).apply { setContentView(input.root) }
    }
    override fun onStart() {
        super.onStart();dialog?.window?.let { window ->
            androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window,false)
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT)
            ViewCompat.requestApplyInsets(binding!!.root)
        }
    }
    private fun render(state: OcrUiState) {
        val input=binding?:return
        isCancelable=state.stage!=OcrStage.SAVING
        input.ocrStatus.text=when(state.stage) {
            OcrStage.EMPTY->getString(R.string.ocr_empty);OcrStage.IMPORTING->getString(R.string.ocr_importing)
            OcrStage.RECOGNIZING->getString(R.string.ocr_running,state.progress+1,state.total)
            OcrStage.FAILED->getString(R.string.ocr_failed);OcrStage.PARTIAL->getString(R.string.ocr_partial,state.unresolved)
            OcrStage.SAVING->getString(R.string.ocr_saving)
            OcrStage.SAVED->getString(R.string.ocr_saved,(state.saveResult as? OcrSaveResult.Saved)?.count?:0)
            OcrStage.REVIEW->getString(R.string.ocr_review,state.candidates.size,state.unresolved)
        }
        input.ocrMessage.text=state.message.orEmpty();input.ocrMessage.isVisible=state.message!=null
        input.ocrProgress.isVisible=state.busy;input.cancelProcessing.isVisible=state.busy&&state.stage!=OcrStage.SAVING
        input.pickImages.isEnabled=!state.busy;input.closeOcr.isEnabled=!state.busy;input.manualFallback.isEnabled=!state.busy
        input.imageControls.isVisible=state.images.isNotEmpty()
        input.imageNumber.text=getString(R.string.ocr_image_index,state.activeIndex+1,state.images.size)
        listOf(input.previousImage,input.nextImage,input.rotateImage,input.cropImage,input.resetImage,input.retryOcr,input.centerCrop,input.cropPreview).forEach { it.isEnabled=!state.busy }
        input.previousImage.isEnabled=!state.busy&&state.activeIndex>0
        input.nextImage.isEnabled=!state.busy&&state.activeIndex<state.images.lastIndex
        input.saveOcr.isEnabled=!state.busy&&state.candidates.any { it.selected }&&state.unresolved==0
        val image=state.images.getOrNull(state.activeIndex)
        if(previewPath!=image?.working) {
            previewPath=image?.working;previewJob?.cancel();input.cropPreview.submit(null)
            if(image!=null) previewJob=lifecycleScope.launch {
                var bitmap: android.graphics.Bitmap?=null
                try { withContext(Dispatchers.IO) { bitmap=model.graph.ocrImages.decode(image.working) }
                    if(binding!=null&&previewPath==image.working) { binding!!.cropPreview.submit(bitmap);bitmap=null }
                } catch(cancel: CancellationException) { throw cancel }
                catch(_: Exception) { binding?.ocrMessage?.setText(R.string.ocr_preview_error);binding?.ocrMessage?.isVisible=true }
                finally { bitmap?.recycle() }
            }
        }
        if(lastCards!=state.candidates) {
            lastCards=state.candidates;input.resultCards.removeAllViews()
            state.candidates.forEach { c ->
                val card=ItemOcrResultBinding.inflate(layoutInflater,input.resultCards,false)
                card.includeMetric.text=getString(R.string.ocr_count_format,c.channel?.let { getString(it.label) }?:getString(R.string.ocr_missing),getString(c.metric.label))
                card.includeMetric.isChecked=c.selected;card.includeMetric.setOnCheckedChangeListener { _,value->model.select(c.id,value) }
                card.metricNumber.text=getString(R.string.ocr_number_format,requireContext().metricNumber(c.number?.value,c.number?.unit?:MetricUnit.COUNT),
                    if(c.number?.unit==MetricUnit.DURATION_MS)getString(R.string.ocr_unit_time)else getString(if(c.metric in setOf(com.jimin.creatorflow.ui.preview.GrowthMetric.SUBSCRIBERS,com.jimin.creatorflow.ui.preview.GrowthMetric.FOLLOWERS,com.jimin.creatorflow.ui.preview.GrowthMetric.NEIGHBORS,com.jimin.creatorflow.ui.preview.GrowthMetric.VISITORS))R.string.ocr_unit_people else R.string.ocr_unit_count),if(c.number?.estimated==true)getString(R.string.ocr_estimated)else "")
                card.rawNumber.text=getString(R.string.ocr_raw,c.number?.raw?:getString(R.string.ocr_missing))
                card.metricScope.text=getString(R.string.ocr_count_format,getString(c.kind.label()),getString(R.string.ocr_period,c.recordedDate?:getString(R.string.ocr_missing),c.periodStart?:"—",c.periodEnd?:"—"))
                val problem=runCatching { c.copy(selected=true).validated() }.exceptionOrNull()?.message
                val notes=buildList { addAll(listOfNotNull(problem,c.channelName));addAll(c.issues);addAll(c.annotations) }.distinct().joinToString("\n")
                card.metricIssues.text=notes
                card.editCandidate.setText(if(problem==null)R.string.ocr_edit else R.string.ocr_check)
                card.editCandidate.setOnClickListener { if(!model.state.value.busy) CandidateEditorDialog().apply { arguments=androidx.core.os.bundleOf("candidate" to c.id) }.show(childFragmentManager,"candidate-edit") }
                input.resultCards.addView(card.root)
            }
        }
        for(index in 0 until input.resultCards.childCount) {
            val card=ItemOcrResultBinding.bind(input.resultCards.getChildAt(index))
            card.includeMetric.isEnabled=!state.busy;card.editCandidate.isEnabled=!state.busy
        }
        if(state.stage==OcrStage.SAVED)state.savedSelection?.let { saved ->
            workspace.setGrowthChannel(saved.channel);workspace.setGrowthMetric(saved.metric)
            workspace.setGrowthSeries(saved.kind,Measurement.days(saved.periodStart,saved.periodEnd))
        }
        when(val result=state.saveResult) {
            is OcrSaveResult.DuplicateImages -> {
                model.consumeResult();confirm=MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.ocr_duplicate_title).setMessage(R.string.ocr_duplicate_body)
                    .setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.ocr_reprocess) { _,_->model.save(reprocess=true) }.show()
            }
            is OcrSaveResult.Conflicts -> {
                model.consumeResult()
                val details=result.rows.map { (key,old)->val candidate=state.candidates.first { it.key==key }
                    getString(R.string.ocr_conflict_line,getString(old.metricType.label),old.measurementKey,old.metricValue,old.source.name,candidate.number!!.value,getString(old.measurementKind.label())) }.joinToString("\n\n")
                confirm=MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.ocr_conflict_title).setMessage(details)
                    .setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.confirm) { _,_->model.save(result.rows.mapValues { (_,row)->MetricRevision(row.id,row.updatedAt,row.metricValue) },reprocess=true) }.show()
            }
            else->Unit
        }
    }
    private fun close() {
        if(model.state.value.busy)return
        if(model.state.value.images.isEmpty()) { model.clear();dismiss();return }
        confirm=MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.ocr_discard).setMessage(R.string.ocr_discard_body)
            .setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.confirm) { _,_->model.clear();dismiss() }.show()
    }
    override fun onCancel(dialog: android.content.DialogInterface) { model.clear();super.onCancel(dialog) }
    override fun onDestroyView() { previewJob?.cancel();binding?.cropPreview?.submit(null);confirm?.dismiss();binding=null;lastCards=null;previewPath=null;super.onDestroyView() }
    companion object { const val TAG="ocr-workspace" }
}
