package com.jimin.creatorflow.ocr

import android.graphics.Bitmap
import com.jimin.creatorflow.ui.preview.MetricSource

/** Collection has no write authority. UI confirmation and canonical-key/revision checks are a separate boundary. */
interface PerformanceCollector<Input, Output> {
    val source: MetricSource
    suspend fun collect(input: Input): Output
}
data class ScreenshotInput(val bitmap: Bitmap, val sha256: String)
class ScreenshotCollector(private val engine: OcrEngine): PerformanceCollector<ScreenshotInput,List<OcrCandidate>> {
    override val source=MetricSource.OCR
    override suspend fun collect(input: ScreenshotInput)=StatisticsParser.parse(engine.recognize(input.bitmap),input.sha256)
}
