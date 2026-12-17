package com.jimin.creatorflow.ocr

import com.jimin.creatorflow.data.MetricEntity
import com.jimin.creatorflow.ui.preview.MetricSource

object OcrConflictPolicy {
    /** Only an identical OCR observation can be an idempotent reprocess; other sources/metadata need consent. */
    fun sameObservation(old: MetricEntity,c: OcrCandidate): Boolean {
        val number=c.number?:return false
        return old.source==MetricSource.OCR && old.metricValue==number.value&&old.unit==number.unit&&old.measurementKind==c.kind&&
            old.recordedDate==c.recordedDate&&old.periodStart==c.periodStart&&old.periodEnd==c.periodEnd&&
            old.isEstimated==number.estimated&&old.rawNumberText==number.raw&&old.collectionRef==c.imageHash
    }
}
