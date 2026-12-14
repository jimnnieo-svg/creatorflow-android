package com.jimin.creatorflow

import com.jimin.creatorflow.media.SafeFiles
import org.junit.*
import org.junit.Assert.*
import org.junit.rules.TemporaryFolder
import java.io.*
import java.util.concurrent.CancellationException

class SafeFilesTest {
    @get:Rule val folder = TemporaryFolder()
    private val root get() = File(folder.root, "media")
    @Test fun copiesInChunksAndCountsActualBytes() {
        val store=SafeFiles(root); val data=ByteArray(300000) { (it % 127).toByte() }; var progress=0L
        val copied=store.copy("mp4", { data.inputStream() }, progress={ progress=it })
        assertArrayEquals(data,store.resolve(copied.relative).readBytes()); assertEquals(data.size.toLong(),copied.size)
        assertEquals(copied.size,progress); assertEquals(64,copied.digest.length)
    }
    @Test fun differentNamesDoNotOverwriteExistingMedia() {
        val store=SafeFiles(root); val first=store.copy("jpg", { byteArrayOf(1).inputStream() })
        val second=store.copy("jpg", { byteArrayOf(2).inputStream() })
        assertNotEquals(first.relative,second.relative); assertArrayEquals(byteArrayOf(1),store.resolve(first.relative).readBytes())
    }
    @Test fun sameBytesHaveSameFingerprintButSeparateOwnedPaths() {
        val store=SafeFiles(root)
        val a=store.copy("jpg", { byteArrayOf(4,5).inputStream() }); val b=store.copy("jpg", { byteArrayOf(4,5).inputStream() })
        assertEquals(a.digest,b.digest); assertNotEquals(a.relative,b.relative)
    }
    @Test fun failureDeletesPartialAndKeepsOldGoodFile() {
        val store=SafeFiles(root); val old=store.copy("mp4", { byteArrayOf(1).inputStream() })
        try { store.copy("mp4", { object: InputStream() { override fun read():Int = throw IOException("test failure") } }); fail() } catch (_:IOException) { }
        assertEquals(listOf(old.relative), root.list()!!.toList())
    }
    @Test fun cancellationDeletesPartial() {
        val store=SafeFiles(root); var calls=0
        try { store.copy("mp4", { ByteArray(200000).inputStream() }, { if (++calls>1) throw CancellationException() }); fail() } catch (_:CancellationException) { }
        assertTrue(root.list()!!.isEmpty())
    }
    @Test fun emptyFileIsNotCommitted() {
        val store=SafeFiles(root)
        try { store.copy("jpg", { byteArrayOf().inputStream() }); fail() } catch (_:IllegalArgumentException) { }
        assertTrue(root.list()!!.isEmpty())
    }
    @Test fun traversalAbsoluteAndProviderNamesAreRejected() {
        val store=SafeFiles(root)
        listOf("../outside.mp4","/private.mp4","name.mp4/../x","file:///x","../../test").forEach {
            try { store.resolve(it); fail(it) } catch (_:IllegalArgumentException) { }
        }
    }
    @Test fun deletingOwnedCopyDoesNotDeleteOriginal() {
        val original=File(folder.root,"original.mp4").apply { writeBytes(byteArrayOf(1,2,3)) }
        val store=SafeFiles(root); val copy=store.copy("mp4", { original.inputStream() })
        store.remove(copy.relative); assertTrue(original.exists()); assertFalse(store.resolve(copy.relative).exists())
    }
    @Test fun staleOrphanCleanupPreservesReferencesAndRecentDrafts() {
        val store=SafeFiles(root)
        val linked=store.copy("jpg", { byteArrayOf(1).inputStream() }); val orphan=store.copy("jpg", { byteArrayOf(2).inputStream() })
        val recent=store.copy("jpg", { byteArrayOf(3).inputStream() });val now=System.currentTimeMillis()
        store.resolve(linked.relative).setLastModified(now-100000);store.resolve(orphan.relative).setLastModified(now-100000)
        store.cleanup(setOf(linked.relative),now,50000)
        assertTrue(store.resolve(linked.relative).exists());assertFalse(store.resolve(orphan.relative).exists());assertTrue(store.resolve(recent.relative).exists())
    }
    @Test fun unsupportedExtensionCannotEscapeWhitelist() {
        val store=SafeFiles(root)
        try { store.copy("../mp4", { byteArrayOf(1).inputStream() }); fail() } catch (_:IllegalArgumentException) { }
    }
    @Test fun lowSpaceDoesNotCommitOrLeavePartialFile() {
        val store=SafeFiles(root) { 1024 }
        try { store.copy("jpg", { byteArrayOf(1,2).inputStream() }); fail() } catch (_:IOException) { }
        assertTrue(root.list()!!.isEmpty())
    }
}
