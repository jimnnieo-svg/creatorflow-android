package com.jimin.creatorflow.ocr

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

interface OcrEngine { suspend fun recognize(bitmap: Bitmap): OcrDocument }
/** Bundled engines. No HTTP client, Play model download, server, fake text or logging of recognition output. */
class MlKitOcrEngine: OcrEngine {
    override suspend fun recognize(bitmap: Bitmap): OcrDocument = inference.withLock { recognizeLocked(bitmap) }
    private suspend fun recognizeLocked(bitmap: Bitmap): OcrDocument {
        val korean=TextRecognition.getClient(KoreanTextRecognizerOptions.Builder().build())
        val latin=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            val input=InputImage.fromBitmap(bitmap,0)
            // Task completion is awaited even on cancellation, so bitmap/recognizer cannot be freed mid-inference.
            suspend fun run(client: com.google.mlkit.vision.text.TextRecognizer): Text = suspendCoroutine { continuation ->
                client.process(input).addOnSuccessListener { continuation.resume(it) }.addOnFailureListener { continuation.resumeWithException(it) }
            }
            val ko=run(korean);val en=run(latin)
            val chosen=if(Regex("[가-힣]").containsMatchIn(ko.text)) ko else en
            return OcrDocument(chosen.textBlocks.flatMap { block -> block.lines.mapNotNull { line -> line.boundingBox?.let {
                OcrLine(line.text,OcrBox(it.left,it.top,it.right,it.bottom))
            } } },bitmap.width,bitmap.height)
        } finally { korean.close();latin.close() }
    }
    companion object { private val inference=Mutex() }
}
