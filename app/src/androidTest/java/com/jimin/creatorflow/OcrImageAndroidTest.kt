package com.jimin.creatorflow

import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jimin.creatorflow.ocr.OcrImageStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class OcrImageAndroidTest {
    @Test fun localRotationCropAndCleanupPreserveOriginalAndDigest()=runBlocking {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val original=File(File(context.filesDir,"media").apply { mkdirs() },UUID.randomUUID().toString()+".png")
        val temp=File(context.cacheDir,"ocr-images-test-"+UUID.randomUUID()).apply { mkdirs() }
        try {
            val bitmap=Bitmap.createBitmap(96,64,Bitmap.Config.ARGB_8888);original.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) };bitmap.recycle()
            val bytes=original.readBytes();val store=OcrImageStore(object:ContextWrapper(context) { override fun getFilesDir()=temp })
            val imported=store.import(FileProvider.getUriForFile(context,context.packageName+".media",original))
            val rotated=store.transform(imported,rotation=true);val cropped=store.transform(rotated,crop=floatArrayOf(.25f,.25f,.75f,.75f))
            val actual=store.decode(cropped.working);try { assertEquals(32,actual.width);assertEquals(48,actual.height) }finally { actual.recycle() }
            assertEquals(imported.hash,cropped.hash);assertArrayEquals(bytes,original.readBytes())
            store.remove(cropped);assertArrayEquals(bytes,original.readBytes());assertFalse(store.file(cropped.original).exists())
        } finally { original.delete();temp.deleteRecursively() }
    }
}
