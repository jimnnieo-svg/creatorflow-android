package com.jimin.creatorflow

import com.jimin.creatorflow.data.*
import com.jimin.creatorflow.ocr.*
import com.jimin.creatorflow.ui.preview.*
import org.junit.Assert.*
import org.junit.Test

class OcrConflictPolicyTest {
    private val hash="a".repeat(64)
    private fun candidate()=OcrCandidate("id",hash,PreviewChannel.YOUTUBE,GrowthMetric.VIEWS,ParsedNumber(100,MetricUnit.COUNT,false,"100"),"views",OcrBox(0,0,1,1),MeasurementKind.CUMULATIVE_SNAPSHOT,"2020-01-01",channelConfirmed=true)
    private fun row()=MetricEntity(1,1,"2020-01-01",GrowthMetric.VIEWS,100,MetricSource.OCR,1,2,rawNumberText="100",collectionRef=hash)
    @Test fun identicalOcrObservationIsIdempotent() { assertTrue(OcrConflictPolicy.sameObservation(row(),candidate())) }
    @Test fun manualSourceRequiresConsentEvenForSameValue() { assertFalse(OcrConflictPolicy.sameObservation(row().copy(source=MetricSource.MANUAL),candidate())) }
    @Test fun futureApiSourceCannotSilentlyBeReplacedOrDoubleCounted() { assertFalse(OcrConflictPolicy.sameObservation(row().copy(source=MetricSource.API),candidate())) }
    @Test fun exactAndEstimatedValuesAreDifferentObservations() { assertFalse(OcrConflictPolicy.sameObservation(row().copy(isEstimated=true),candidate())) }
    @Test fun newCaptureWithSameValueStillChecksExistingRevision() { assertFalse(OcrConflictPolicy.sameObservation(row(),candidate().copy(imageHash="b".repeat(64)))) }
    @Test fun observedDateCannotChangeSilentlyForSamePeriod() { assertFalse(OcrConflictPolicy.sameObservation(row().copy(recordedDate="2020-01-02"),candidate())) }
    @Test fun correctedRawNumberRemainsTraceable() { assertFalse(OcrConflictPolicy.sameObservation(row().copy(rawNumberText="0.1K"),candidate())) }
}
