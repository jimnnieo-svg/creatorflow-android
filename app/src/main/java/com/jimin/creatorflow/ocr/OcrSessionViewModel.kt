package com.jimin.creatorflow.ocr

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jimin.creatorflow.CreatorFlowApp
import com.jimin.creatorflow.data.MetricRevision
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class OcrStage { EMPTY, IMPORTING, RECOGNIZING, REVIEW, PARTIAL, FAILED, SAVING, SAVED }
data class OcrUiState(val images: List<OcrImageStore.Image> = emptyList(), val candidates: List<OcrCandidate> = emptyList(),
    val stage: OcrStage = OcrStage.EMPTY, val message: String? = null, val progress: Int = 0, val total: Int = 0,
    val activeIndex: Int = 0, val saveResult: OcrSaveResult? = null, val savedSelection: OcrCandidate? = null) {
    val busy get() = stage in setOf(OcrStage.IMPORTING,OcrStage.RECOGNIZING,OcrStage.SAVING)
    val unresolved get() = candidates.count { it.selected && runCatching { it.validated() }.isFailure }
}
class OcrSessionViewModel(app: Application): AndroidViewModel(app) {
    val graph=(app as CreatorFlowApp).graph
    private val _state=MutableStateFlow(OcrUiState());val state=_state.asStateFlow()
    private var job: Job?=null
    private var epoch=0
    fun add(uris: List<Uri>) {
        if(_state.value.busy) { _state.value=_state.value.copy(message="현재 처리가 끝난 뒤 이미지를 추가해 주세요.");return }
        if(uris.isEmpty())return
        if(uris.size+_state.value.images.size>8) { _state.value=_state.value.copy(message="캡처는 최대8장까지 선택할 수 있습니다.");return }
        val token=++epoch
        job=viewModelScope.launch {
            _state.value=_state.value.copy(stage=OcrStage.IMPORTING,message=null)
            val added=mutableListOf<OcrImageStore.Image>();val errors=mutableListOf<String>()
            try {
                uris.forEach { uri ->
                    try {
                        val image=graph.ocrImages.import(uri)
                        if((_state.value.images+added).any { it.hash==image.hash }) { withContext(Dispatchers.IO) { graph.ocrImages.remove(image) };errors+="이미 선택한 캡처는 제외했습니다." }
                        else { added+=image;_state.value=_state.value.copy(images=_state.value.images+image,activeIndex=_state.value.images.size) }
                    } catch(cancel: CancellationException) { throw cancel } catch(_: Exception) { errors+="일부 이미지를 가져오지 못했습니다. 형식·권한·저장 공간을 확인해 주세요." }
                }
                recognize(added,token,errors)
            } catch(cancel: CancellationException) { throw cancel } catch(_: Exception) { _state.value=_state.value.copy(stage=OcrStage.FAILED,message="저장된 채널을 읽지 못했습니다. 다시 시도해 주세요.") }
            finally { if(token==epoch&&_state.value.busy) _state.value=_state.value.copy(stage=OcrStage.REVIEW) }
        }
    }
    fun analyzeActive() {
        if(_state.value.busy)return
        val image=_state.value.images.getOrNull(_state.value.activeIndex)?:return
        val token=++epoch;job=viewModelScope.launch { try { recognize(listOf(image),token,emptyList()) } catch(cancel: CancellationException) { throw cancel } catch(_: Exception) { _state.value=_state.value.copy(stage=OcrStage.FAILED,message="저장된 채널을 읽지 못했습니다. 다시 시도해 주세요.") } }
    }
    private suspend fun recognize(images: List<OcrImageStore.Image>, token: Int, priorErrors: List<String>) {
        val errors=priorErrors.toMutableList();graph.awaitReady()
        val channels=graph.repository.channels.first()
        images.forEachIndexed { index,image ->
            currentCoroutineContext().ensureActive()
            _state.value=_state.value.copy(stage=OcrStage.RECOGNIZING,progress=index,total=images.size,message=null)
            try {
                val found=withContext(Dispatchers.IO) {
                    val bitmap=graph.ocrImages.decode(image.working)
                    try { ScreenshotCollector(MlKitOcrEngine()).collect(ScreenshotInput(bitmap,image.hash)) } finally { bitmap.recycle() }
                }.map { c ->
                    val account=channels.find { it.type==c.channel }?.accountName
                    c.copy(imageTransform=image.transformTrace,channelConfirmed=c.channel!=null&&(account.isNullOrBlank()||c.channelName?.removePrefix("@")?.equals(account.removePrefix("@"),true)==true))
                }
                if(found.isEmpty()) errors+="선택${index+1}: 통계 항목을 찾지 못했습니다. 영역을 조정하거나 수동 기록을 이용해 주세요."
                if(token==epoch) _state.value=_state.value.copy(candidates=_state.value.candidates.filterNot { it.imageHash==image.hash }+found)
            } catch(cancel: CancellationException) { throw cancel } catch(_: Exception) { errors+="선택${index+1}: 인식에 실패했습니다. 이미지와 오프라인 모델 상태를 확인하고 다시 시도해 주세요." }
        }
        if(token==epoch) _state.value=_state.value.copy(stage=when { _state.value.candidates.isEmpty()->OcrStage.FAILED;errors.isNotEmpty()->OcrStage.PARTIAL;else->OcrStage.REVIEW },message=errors.distinct().joinToString("\n").ifBlank { null },progress=images.size,total=images.size)
    }
    fun index(delta: Int) { if(!_state.value.busy)_state.value=_state.value.copy(activeIndex=(_state.value.activeIndex+delta).coerceIn(0,(_state.value.images.size-1).coerceAtLeast(0))) }
    fun select(id: String, checked: Boolean) { if(!_state.value.busy)_state.value=_state.value.copy(candidates=_state.value.candidates.map { if(it.id==id)it.copy(selected=checked)else it }) }
    fun update(candidate: OcrCandidate) {
        if(_state.value.busy)return
        _state.value=_state.value.copy(candidates=_state.value.candidates.map { row ->
            if(row.id==candidate.id)candidate else if(row.imageHash==candidate.imageHash) {
                // One explicit image-level channel/date confirmation fills only unresolved shared fields.
                val target=if("channel" in candidate.correctedFields)candidate.channel else row.channel?:candidate.channel
                val period=row.kind in setOf(MeasurementKind.PERIOD_TOTAL,MeasurementKind.PERIOD_DELTA,MeasurementKind.UNKNOWN)&&
                    row.periodDays==candidate.periodDays&&row.periodDays!=null
                val start=if(period)row.periodStart?:candidate.periodStart else row.periodStart
                val end=if(period)row.periodEnd?:candidate.periodEnd else row.periodEnd
                val edits=buildSet {
                    if(row.recordedDate==null&&candidate.recordedDate!=null)add("recordedDate")
                    if(target!=row.channel)add("channel")
                    if(start!=row.periodStart)add("periodStart");if(end!=row.periodEnd)add("periodEnd")
                    if(!row.channelConfirmed&&target==candidate.channel&&candidate.channelConfirmed)add("channel_confirmation")
                }
                row.copy(recordedDate=row.recordedDate?:candidate.recordedDate,channel=target,periodStart=start,periodEnd=end,
                    channelConfirmed=(row.channelConfirmed&&target==row.channel)||(target==candidate.channel&&candidate.channelConfirmed),
                    correctedFields=row.correctedFields+edits)
            } else row
        },message=null)
    }
    fun transform(rotation: Boolean = false, crop: FloatArray? = null, reset: Boolean = false) {
        if(_state.value.busy)return
        val image=_state.value.images.getOrNull(_state.value.activeIndex)?:return
        val token=++epoch
        job=viewModelScope.launch {
            _state.value=_state.value.copy(stage=OcrStage.IMPORTING,message=null)
            try {
                val changed=graph.ocrImages.transform(image,rotation,crop,reset)
                _state.value=_state.value.copy(images=_state.value.images.map { if(it.id==image.id)changed else it },
                    candidates=_state.value.candidates.filterNot { it.imageHash==image.hash },message="이미지를 조정했습니다. 다시 분석해 주세요.")
                withContext(Dispatchers.IO) { graph.ocrImages.removeWorking(image.working) }
            } catch(cancel: CancellationException) { throw cancel } catch(_: Exception) { _state.value=_state.value.copy(message="이미지를 조정하지 못했습니다. 영역과 저장 공간을 확인해 주세요.") }
            finally { if(token==epoch)_state.value=_state.value.copy(stage=OcrStage.REVIEW) }
        }
    }
    fun save(expected: Map<String,MetricRevision> = emptyMap(), reprocess: Boolean = false) {
        if(_state.value.busy)return
        _state.value=_state.value.copy(stage=OcrStage.SAVING,message=null,saveResult=null,savedSelection=null)
        job=viewModelScope.launch {
            try {
                graph.awaitReady()
                val result=withContext(Dispatchers.IO) { graph.ocrRepository.save(_state.value.candidates,expected,reprocess) }
                _state.value=_state.value.copy(stage=if(result is OcrSaveResult.Saved)OcrStage.SAVED else OcrStage.REVIEW,saveResult=result,savedSelection=if(result is OcrSaveResult.Saved)_state.value.candidates.firstOrNull { it.selected }else null)
                if(result is OcrSaveResult.Saved) { val images=_state.value.images;withContext(Dispatchers.IO) { images.forEach(graph.ocrImages::remove) };_state.value=_state.value.copy(images=emptyList(),candidates=emptyList()) }
            } catch(cancel: CancellationException) { throw cancel } catch(e: Exception) { _state.value=_state.value.copy(stage=OcrStage.REVIEW,message=e.message?:"저장하지 못했습니다. 다시 시도해 주세요.") }
        }
    }
    override fun onCleared() { val images=_state.value.images;graph.scope.launch { images.forEach(graph.ocrImages::remove) };super.onCleared() }
    fun consumeResult() { _state.value=_state.value.copy(saveResult=null) }
    fun cancel() { epoch++;job?.cancel();_state.value=_state.value.copy(stage=if(_state.value.images.isEmpty())OcrStage.EMPTY else OcrStage.REVIEW,message="처리를 취소했습니다. 저장된 기록은 변경하지 않았습니다.") }
    fun clear() { cancel();val images=_state.value.images;_state.value=OcrUiState();graph.scope.launch { images.forEach(graph.ocrImages::remove) } }
}
