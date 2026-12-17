package com.jimin.creatorflow

import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jimin.creatorflow.media.MediaStore
import com.jimin.creatorflow.ui.preview.MediaAccess
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class MediaAndroidTest {
    @Test fun actualProviderPhotoImportReadsDimensionsAndPreservesOriginal() = runBlocking {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val name=UUID.randomUUID().toString()+".png"
        val source=File(File(context.filesDir,"media").apply { mkdirs() },name)
        val testRoot=File(context.cacheDir,"media-test-"+UUID.randomUUID()).apply { mkdirs() }
        try {
            val bitmap=Bitmap.createBitmap(24,16,Bitmap.Config.ARGB_8888)
            source.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) };bitmap.recycle()
            val bytes=source.readBytes()
            val isolated=object:ContextWrapper(context) { override fun getFilesDir()=testRoot }
            val store=MediaStore(isolated)
            val uri=FileProvider.getUriForFile(context,context.packageName+".media",source)
            val imported=store.import(uri,false) { }
            assertEquals(MediaAccess.AVAILABLE,imported.access);assertEquals(24,imported.width);assertEquals(16,imported.height)
            assertEquals(bytes.size.toLong(),imported.fileSize);assertArrayEquals(bytes,store.file(imported)!!.readBytes())
            store.files.remove(imported.localPath!!);assertArrayEquals(bytes,source.readBytes())
        } finally { source.delete();testRoot.deleteRecursively() }
    }
    @Test fun fileProviderCannotExposeDatabaseOrPreferences() {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val file=File(context.filesDir,"not-shared-"+UUID.randomUUID()+".txt").apply { writeText("synthetic test") }
        try { assertTrue(runCatching { FileProvider.getUriForFile(context,context.packageName+".media",file) }.isFailure) }
        finally { file.delete() }
    }
}
