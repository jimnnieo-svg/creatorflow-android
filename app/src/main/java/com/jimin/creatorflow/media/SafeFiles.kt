package com.jimin.creatorflow.media

import java.io.File
import java.io.InputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.UUID

data class CopiedFile(val relative: String, val size: Long, val digest: String)
/** Platform independent streaming/atomic-rename boundary. Never accepts a provider-supplied path. */
class SafeFiles(private val root: File, private val available: () -> Long = { java.nio.file.Files.getFileStore(root.toPath()).usableSpace }) {
    init { check(root.mkdirs() || root.isDirectory) }
    fun resolve(relative: String): File {
        require(Regex("[a-f0-9-]+\\.[a-z0-9]+").matches(relative)) { "잘못된 내부 파일 경로입니다." }
        return File(root, relative).canonicalFile.also { require(it.parentFile == root.canonicalFile) }
    }
    fun copy(extension: String, open: () -> InputStream, active: () -> Unit = {}, progress: (Long) -> Unit = {}): CopiedFile {
        require(extension in setOf("mp4", "webm", "mkv", "jpg", "png", "webp", "gif", "heic"))
        val name = UUID.randomUUID().toString()+"."+extension
        val final = resolve(name); val partial = File(root, "$name.partial")
        val hash = MessageDigest.getInstance("SHA-256")
        var bytes = 0L
        try {
            open().use { input -> partial.outputStream().use { out ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    active()
                    val n = input.read(buffer)
                    if (n < 0) break
                    if (available() < n + 8 * 1024 * 1024L) throw IOException("저장 공간이 부족합니다.")
                    out.write(buffer, 0, n); hash.update(buffer, 0, n); bytes += n
                    progress(bytes)
                }
                out.fd.sync()
            } }
            active()
            require(bytes > 0) { "비어 있는 파일입니다." }
            check(partial.renameTo(final)) { "파일 저장을 완료하지 못했습니다." }
            return CopiedFile(name, bytes, hash.digest().joinToString("") { "%02x".format(it) })
        } finally { partial.delete() }
    }
    fun remove(relative: String) { runCatching { resolve(relative).delete() } }
    fun cleanup(referenced: Set<String>, now: Long, graceMs: Long = 86400000) {
        root.listFiles()?.filter { it.name !in referenced && now - it.lastModified() > graceMs }
            ?.forEach { if (it.isFile && it.canonicalFile.parentFile == root.canonicalFile) it.delete() }
    }
}
