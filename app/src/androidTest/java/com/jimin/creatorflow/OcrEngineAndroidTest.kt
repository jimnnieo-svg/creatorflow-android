package com.jimin.creatorflow

import android.graphics.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jimin.creatorflow.ocr.MlKitOcrEngine
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Synthetic bitmap engine smoke test, not a real SNS screenshot accuracy benchmark. NOT RUN until connected. */
@RunWith(AndroidJUnit4::class)
class OcrEngineAndroidTest {
    @Test fun bundledEngineProcessesSyntheticEnglishText()=runBlocking {
        val bitmap=Bitmap.createBitmap(1000,600,Bitmap.Config.ARGB_8888)
        try {
            val canvas=Canvas(bitmap);canvas.drawColor(Color.WHITE);val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply { color=Color.BLACK;textSize=56f }
            listOf("YouTube Studio","Lifetime views 1,234","2020-01-30").forEachIndexed { index,line->canvas.drawText(line,40f,100f+index*120,paint) }
            val document=MlKitOcrEngine().recognize(bitmap)
            assertTrue(document.lines.any { it.text.contains("YouTube",true) });assertTrue(document.lines.joinToString { it.text }.replace(",","").contains("1234"))
        } finally { bitmap.recycle() }
    }
    @Test fun bundledEngineProcessesSyntheticKoreanText()=runBlocking {
        val bitmap=Bitmap.createBitmap(1000,600,Bitmap.Config.ARGB_8888)
        try { val canvas=Canvas(bitmap);canvas.drawColor(Color.WHITE);val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply { color=Color.BLACK;textSize=64f }
            canvas.drawText("네이버 블로그 통계",40f,120f,paint);canvas.drawText("조회수 1234",40f,260f,paint)
            val text=MlKitOcrEngine().recognize(bitmap).lines.joinToString { it.text };assertTrue(text.contains("조회"));assertTrue(text.contains("1234"))
        } finally { bitmap.recycle() }
    }
}
