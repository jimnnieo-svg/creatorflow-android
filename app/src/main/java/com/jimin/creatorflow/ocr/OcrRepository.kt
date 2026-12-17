package com.jimin.creatorflow.ocr

import androidx.room.withTransaction
import com.jimin.creatorflow.data.*
import com.jimin.creatorflow.ui.preview.MetricSource
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface OcrSaveResult {
    data class Saved(val count: Int): OcrSaveResult
    data class DuplicateImages(val hashes: Set<String>): OcrSaveResult
    data class Conflicts(val rows: Map<String,MetricEntity>): OcrSaveResult
}
class OcrRepository(private val db: AppDatabase) {
    private val writes=Mutex()
    suspend fun save(candidates: List<OcrCandidate>, expected: Map<String,MetricRevision> = emptyMap(), reprocess: Boolean = false): OcrSaveResult = writes.withLock {
        val selected=candidates.filter { it.selected };require(selected.isNotEmpty()) { "저장할 항목을 선택해 주세요." }
        selected.forEach { it.validated();require(Regex("[a-f0-9]{64}").matches(it.imageHash)) { "이미지 출처가 올바르지 않습니다." } }
        require(selected.groupBy { it.imageHash }.values.none { rows -> rows.map { it.channel }.distinct().size>1 }) { "한 캡처의 대상 채널은 같아야 합니다." }
        val groups=selected.groupBy { it.key }
        require(groups.values.none { rows -> rows.map { it.number!!.value }.distinct().size>1 }) { "같은 지표·기간의 서로 다른 수치가 있습니다. 한 항목만 선택해 주세요." }
        db.withTransaction {
            val dao=db.workspace();val imports=selected.map { it.imageHash }.distinct().associateWith { dao.ocrImport(it) }
            val duplicates=imports.filterValues { it!=null }.keys
            if(duplicates.isNotEmpty()&&!reprocess) return@withTransaction OcrSaveResult.DuplicateImages(duplicates)
            val channels=dao.channels()
            val current=groups.mapValues { (_,rows) -> val c=rows.first();dao.metricByKey(channels.first { it.type==c.channel }.id,c.metric,Measurement.key(c.kind,c.recordedDate!!,c.periodStart,c.periodEnd)) }
            val conflicts=linkedMapOf<String,MetricEntity>()
            current.forEach { (key,old) ->
                val consent=expected[key]
                require(old!=null||consent==null) { "확인한 기존 기록이 삭제되었습니다. 다시 검토해 주세요." }
                if(old!=null) {
                    val same=OcrConflictPolicy.sameObservation(old,groups.getValue(key).first())&&reprocess
                    if(!same && consent!=MetricRevision(old.id,old.updatedAt,old.metricValue)) conflicts[key]=old
                }
            }
            if(conflicts.isNotEmpty()) return@withTransaction OcrSaveResult.Conflicts(conflicts)
            val importIds=imports.mapValues { (hash,old) ->
                val c=selected.first { it.imageHash==hash };val channel=channels.first { it.type==c.channel }
                require(old==null||old.channelId==channel.id) { "이미 처리한 캡처의 대상 채널과 다릅니다." }
                old?.id?:dao.insertOcrImport(OcrImportEntity(screenshotSha256=hash,channelId=channel.id,confirmedAt=System.currentTimeMillis(),engineVersion="MLKit bundled ko/latin 16.0.1"))
            }
            groups.forEach { (key,rows) ->
                val c=rows.first();val old=current[key];val now=maxOf(System.currentTimeMillis(),(old?.updatedAt?:0)+1)
                val entity=MetricEntity(id=old?.id?:0,channelId=channels.first { it.type==c.channel }.id,recordedDate=c.recordedDate!!,
                    metricType=c.metric,metricValue=c.number!!.value,source=MetricSource.OCR,createdAt=old?.createdAt?:now,updatedAt=now,
                    measurementKind=c.kind,unit=c.number.unit,periodStart=c.periodStart,periodEnd=c.periodEnd,
                    measurementKey=Measurement.key(c.kind,c.recordedDate,c.periodStart,c.periodEnd),isEstimated=c.number.estimated,rawNumberText=c.number.raw,
                    collectionRef=c.imageHash)
                val metricId=if(old==null) dao.insertMetric(entity) else { if(!OcrConflictPolicy.sameObservation(old,c))check(dao.updateMetric(entity)==1);old.id }
                rows.forEach { item -> dao.insertOcrEvidence(OcrEvidenceEntity(importId=importIds.getValue(item.imageHash),metricId=metricId,
                    rawLabel=item.rawLabel,rawNumberText=item.number!!.raw,bounds=item.box.toString()+";image=${item.imageWidth}x${item.imageHeight};"+item.imageTransform,editedFields=item.correctedFields.sorted().joinToString(","),annotations=item.annotations.joinToString("\n"))) }
            }
            OcrSaveResult.Saved(groups.size)
        }
    }
}
