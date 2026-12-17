package com.jimin.creatorflow.ocr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.*
import java.io.File
import java.security.MessageDigest
import java.util.UUID

/** Separate from publishable media and FileProvider paths. Originals are read-only and never altered. */
class OcrImageStore(private val context: Context) {
    private val root=File(context.filesDir,"ocr_work").apply { mkdirs() }
    data class Image(val id: String, val hash: String, val original: String, val working: String, val baseTrace: String = "", val transformTrace: String = baseTrace)
    fun file(path: String): File {
        require(Regex("[a-f0-9-]+\\.(?:original|png)").matches(path))
        return File(root,path).canonicalFile.also { require(it.parentFile==root.canonicalFile) }
    }
    suspend fun import(uri: Uri): Image {
        var original: File?=null;var working: File?=null
        try { return withContext(Dispatchers.IO) {
            require(uri.scheme=="content") { "앱에서 전달한 이미지 파일만 선택할 수 있습니다." }
            val mime=context.contentResolver.getType(uri)
            require(mime?.startsWith("image/")==true) { "이미지 형식을 확인해 주세요." }
            val id=UUID.randomUUID().toString();val source=file("$id.original");original=source
            val storage=context.getSystemService(android.os.storage.StorageManager::class.java)
            require(storage.getAllocatableBytes(storage.getUuidForPath(root))>8*1024*1024L) { "통계 이미지를 처리할 저장 공간이 부족합니다." }
            val hash=MessageDigest.getInstance("SHA-256");var bytes=0L
            requireNotNull(context.contentResolver.openInputStream(uri)).use { input -> source.outputStream().use { out ->
                val buffer=ByteArray(64*1024)
                while(true) { currentCoroutineContext().ensureActive();val n=input.read(buffer);if(n<0)break
                    bytes+=n;require(bytes<=25*1024*1024L) { "캡처 한 장은25MB 이하로 선택해 주세요." }
                    require(android.os.StatFs(root.path).availableBytes>n+8*1024*1024L) { "통계 이미지를 처리할 저장 공간이 부족합니다." }
                    out.write(buffer,0,n);hash.update(buffer,0,n)
                };out.fd.sync()
            } }
            require(bytes>0) { "비어 있는 이미지입니다." }
            val bitmap=decodeOriginal(source)
            val target=file(UUID.randomUUID().toString()+".png");working=target
            val bounds=BitmapFactory.Options().apply { inJustDecodeBounds=true };BitmapFactory.decodeFile(source.path,bounds)
            val orientation=runCatching { ExifInterface(source).getAttributeInt(ExifInterface.TAG_ORIENTATION,1) }.getOrDefault(1)
            val trace="original=${bounds.outWidth}x${bounds.outHeight};EXIF=$orientation;normalized=${bitmap.width}x${bitmap.height}"
            try { write(bitmap,target) } finally { bitmap.recycle() }
            Image(id,hash.digest().joinToString("") { "%02x".format(it) },source.name,target.name,trace)
        } } catch(error: Throwable) {
            withContext(NonCancellable+Dispatchers.IO) { original?.delete();working?.delete() };throw error
        }
    }
    fun decode(path: String): Bitmap = decodeBounded(file(path))
    private fun decodeBounded(file: File): Bitmap {
        val bounds=BitmapFactory.Options().apply { inJustDecodeBounds=true };BitmapFactory.decodeFile(file.path,bounds)
        require(bounds.outWidth>0&&bounds.outHeight>0&&bounds.outWidth<=100000&&bounds.outHeight<=100000) { "읽을 수 없는 이미지입니다." }
        var sample=1;while(maxOf(bounds.outWidth,bounds.outHeight)/sample>2048)sample*=2
        return requireNotNull(BitmapFactory.decodeFile(file.path,BitmapFactory.Options().apply { inSampleSize=sample;inPreferredConfig=Bitmap.Config.ARGB_8888 }))
    }
    private fun decodeOriginal(file: File): Bitmap {
        val bitmap=decodeBounded(file);val matrix=Matrix()
        when(runCatching { ExifInterface(file).getAttributeInt(ExifInterface.TAG_ORIENTATION,1) }.getOrDefault(1)) {
            2 -> matrix.setScale(-1f,1f);3 -> matrix.setRotate(180f);4 -> matrix.setScale(1f,-1f)
            5 -> { matrix.setRotate(90f);matrix.postScale(-1f,1f) };6 -> matrix.setRotate(90f)
            7 -> { matrix.setRotate(270f);matrix.postScale(-1f,1f) };8 -> matrix.setRotate(270f)
        }
        if(matrix.isIdentity)return bitmap
        return Bitmap.createBitmap(bitmap,0,0,bitmap.width,bitmap.height,matrix,true).also { if(it!==bitmap)bitmap.recycle() }
    }
    private fun write(bitmap: Bitmap, target: File) { target.outputStream().use { out -> check(bitmap.compress(Bitmap.CompressFormat.PNG,100,out));out.fd.sync() } }
    suspend fun transform(image: Image, rotation: Boolean = false, crop: FloatArray? = null, reset: Boolean = false): Image {
        var output: File?=null
        try { return withContext(Dispatchers.IO) {
            val source=if(reset)decodeOriginal(file(image.original))else decode(image.working)
            var result=source
            try {
                if(rotation) result=Bitmap.createBitmap(source,0,0,source.width,source.height,Matrix().apply { postRotate(90f) },true)
                if(crop!=null) {
                    require(crop.size==4&&crop.all { it in 0f..1f }&&crop[2]>crop[0]&&crop[3]>crop[1])
                    val x=(source.width*crop[0]).toInt();val y=(source.height*crop[1]).toInt()
                    val w=((crop[2]-crop[0])*source.width).toInt().coerceIn(1,source.width-x)
                    val h=((crop[3]-crop[1])*source.height).toInt().coerceIn(1,source.height-y)
                    require(w>=32&&h>=32) { "너무 작은 영역입니다. 더 넓게 선택해 주세요." }
                    result=Bitmap.createBitmap(source,x,y,w,h)
                }
                output=file(UUID.randomUUID().toString()+".png");write(result,output!!)
                image.copy(working=output!!.name,transformTrace=if(reset)image.baseTrace else image.transformTrace+if(rotation)";rotate90"else ";crop="+crop?.joinToString(","))
            } finally { if(result!==source)result.recycle();source.recycle() }
        } } catch(error: Throwable) { withContext(NonCancellable+Dispatchers.IO) { output?.delete() };throw error }
    }
    fun remove(image: Image) { runCatching { file(image.original).delete();file(image.working).delete() } }
    fun removeWorking(path: String) { runCatching { file(path).delete() } }
    fun cleanup() { root.listFiles()?.filter { System.currentTimeMillis()-it.lastModified()>24*60*60*1000L }?.forEach { if(it.isFile) it.delete() } }
}
