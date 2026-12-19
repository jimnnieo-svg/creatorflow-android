package com.jimin.creatorflow.data

import androidx.room.withTransaction
import com.jimin.creatorflow.media.MediaStore
import com.jimin.creatorflow.ocr.Measurement
import com.jimin.creatorflow.ocr.NumberParser
import com.jimin.creatorflow.ui.preview.*
import java.time.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class WorkspaceRepository(val database: AppDatabase, private val mediaStore: MediaStore) {
    private val dao = database.workspace()
    private val writes = Mutex()
    var afterWrite: suspend () -> Unit = {}
    val channels = dao.observeChannels()
    val metrics = combine(dao.observeMetrics(), channels) { rows, channels ->
        rows.mapNotNull { row -> channels.find { it.id == row.channelId }?.let {
            MetricRecord(it.type, LocalDate.parse(row.recordedDate), row.metricType, row.metricValue, row.source, false, row.id, row.updatedAt, row.measurementKind, row.unit, row.periodStart, row.periodEnd, row.isEstimated, row.rawNumberText)
        } }
    }
    val contents = dao.observeContents().map { rows -> withContext(Dispatchers.IO) { rows.map(::map) } }
    suspend fun initialize() = writes.withLock {
        database.withTransaction {
            dao.insertChannels(listOf(
                ChannelEntity(name = "Instagram", type = PreviewChannel.INSTAGRAM, colorHex = "#E1306C"),
                ChannelEntity(name = "YouTube", type = PreviewChannel.YOUTUBE, colorHex = "#DC2626"),
                ChannelEntity(name = "Naver Blog", type = PreviewChannel.BLOG, colorHex = "#16A34A"),
            ))
        }
        withContext(Dispatchers.IO) { mediaStore.files.cleanup(dao.mediaPaths().toSet(), System.currentTimeMillis()) }
    }
    private fun map(bundle: ContentBundle): PreviewContent {
        val row = bundle.content
        val zone = ZoneId.of(row.timeZoneId ?: ZoneId.systemDefault().id)
        val scheduled = row.scheduledAt?.let { Instant.ofEpochMilli(it).atZone(zone) }
        return PreviewContent(row.id, bundle.channel.type, row.contentType, row.title, LocalDate.parse(row.targetDate),
            row.status, row.caption, row.hashtags, row.views,
            bundle.tasks.sortedBy { it.sortOrder }.map { PreviewTask(it.id, it.taskName, it.isCompleted) }, row.isSample,
            row.description, scheduled?.toLocalTime() ?: LocalTime.of(18, 0), zone.id,
            bundle.media.sortedBy { it.sortOrder }.map {
                val exists = runCatching { mediaStore.files.resolve(it.localPath).let { file -> file.isFile && file.canRead() && file.length() > 0 } }.getOrDefault(false)
                PreviewMedia(it.id, it.mediaType, it.fileName, it.fileSize, it.durationMs, it.isThumbnail,
                    if (exists) MediaAccess.AVAILABLE else MediaAccess.UNAVAILABLE, it.width ?: 0, it.height ?: 0,
                    it.localPath, it.mimeType, it.sha256)
            }, ReminderSettings(bundle.reminders.any { it.isEnabled }, bundle.reminders.map { it.offsetMinutes }.toSet()),
            row.publishedAt?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDateTime() }, row.publishedUrl.orEmpty(),
            row.scheduledAt != null, row.updatedAt)
    }
    suspend fun get(id: Long): PreviewContent? = withContext(Dispatchers.IO) { dao.bundle(id)?.let(::map) }
    suspend fun save(id: Long?, draft: EditorDraft): Long = writes.withLock {
        require(PreviewRules.validDraft(draft)) { "입력한 제목·날짜·시간·채널과 유형을 확인해 주세요." }
        require(draft.media.size <= 12 && draft.media.count { it.isThumbnail } <= 1) { "첨부는 최대12개, 썸네일은1개입니다." }
        require(draft.media.map { it.localPath }.distinct().size == draft.media.size) { "같은 미디어가 중복되었습니다." }
        require(draft.media.none { it.isThumbnail && it.kind != MediaKind.PHOTO })
        val previous = id?.let { requireNotNull(dao.bundle(it)) { "콘텐츠가 삭제되었습니다." } }
        if (previous != null) require(draft.revision == previous.content.updatedAt) { "다른 작업에서 변경된 콘텐츠입니다. 다시 열어 주세요." }
        val at = if (draft.scheduleSpecified) CoreRules.instant(draft.date, draft.time, draft.timeZoneId) else null
        val now = maxOf(System.currentTimeMillis(), (previous?.content?.updatedAt ?: 0) + 1)
        val oldPaths = previous?.media.orEmpty().map { it.localPath }.toSet()
        // Existing missing attachments remain editable/removable. New files must have completed import.
        withContext(Dispatchers.IO) {
            draft.media.forEach {
                require(it.access != MediaAccess.EXAMPLE && it.localPath != null) { "실제 파일을 첨부해 주세요." }
                require(it.localPath in oldPaths || mediaStore.file(it) != null) { "첨부 파일이 없습니다. 다시 선택해 주세요." }
            }
        }
        val status = previous?.content?.status ?: PreviewStatus.PLANNING
        val checked = draft.copy(media = draft.media.map { m ->
            if (mediaStore.file(m) == null) m.copy(access = MediaAccess.UNAVAILABLE) else m
        })
        val nextStatus = if (status == PreviewStatus.READY_TO_PUBLISH && !CoreRules.ready(checked)) PreviewStatus.PRODUCING else status
        val result = database.withTransaction {
            val channel = dao.channels().first { it.type == draft.channel }
            val row = ContentEntity(id ?: 0, channel.id, draft.type, draft.title.trim(), draft.caption, draft.description,
                draft.hashtags, draft.date, at, if (at != null) draft.timeZoneId else null,
                previous?.content?.publishedAt, previous?.content?.publishedUrl, nextStatus,
                previous?.content?.views ?: 0, previous?.content?.createdAt ?: now, now, false)
            val result = if (id == null) dao.insertContent(row) else { check(dao.updateContent(row) == 1); id }
            if (id == null) dao.insertTasks(defaultTasks(draft.channel).mapIndexed { index, title ->
                ChecklistEntity(contentId = result, taskName = title, sortOrder = index)
            }) // Channel changes never silently remove custom or completed tasks.
            // Replacing the ordered set inside a transaction avoids intermediate UNIQUE collisions.
            dao.deleteMedia(result)
            dao.insertMedia(draft.media.mapIndexed { index, media ->
                MediaEntity(media.id.takeIf { it > 0 } ?: 0, result, media.kind, requireNotNull(media.localPath),
                    media.mimeType, media.fileName, media.fileSize, media.durationMs, index, media.isThumbnail,
                    previous?.media?.find { it.id == media.id }?.createdAt ?: now, media.width.takeIf { it > 0 }, media.height.takeIf { it > 0 }, media.digest)
            })
            val times = CoreRules.reminderTimes(at, draft.reminders)
            val reminders = draft.reminders.offsets.map { offset ->
                val scheduled = times[offset] ?: Long.MAX_VALUE // Dormant selection, content has no absolute schedule.
                val enabled = draft.reminders.enabled && nextStatus != PreviewStatus.PUBLISHED
                val old = previous?.reminders?.find { it.offsetMinutes == offset }
                ReminderEntity(old?.id ?: 0, result, offset, scheduled, enabled,
                    old?.takeIf { it.scheduledAt == scheduled }?.deliveredAt)
            }
            dao.deleteReminders(result); dao.insertReminders(reminders)
            result
        }
        withContext(Dispatchers.IO) { (oldPaths - draft.media.mapNotNull { it.localPath }.toSet()).forEach(mediaStore.files::remove) }
        // OS/file failures never undo a committed content save. Startup reconciliation retries derived work.
        runCatching { afterWrite() }
        result
    }
    private suspend fun change(id: Long, transform: (ContentBundle, Long) -> ContentEntity) = writes.withLock {
        database.withTransaction {
            val current = requireNotNull(dao.bundle(id)) { "콘텐츠가 삭제되었습니다." }
            val now = maxOf(System.currentTimeMillis(), current.content.updatedAt + 1)
            check(dao.updateContent(transform(current, now).copy(isSample = false)) == 1)
        }
        runCatching { afterWrite() }
    }
    suspend fun status(id: Long, status: PreviewStatus) {
        require(status != PreviewStatus.PUBLISHED) { "발행 완료 확인이 필요합니다." }
        change(id) { current, now ->
            val item = map(current)
            require(status != PreviewStatus.READY_TO_PUBLISH || item.status != PreviewStatus.PUBLISHED) { "기획 또는 제작 중으로 되돌린 뒤 새 발행 일정을 지정해 주세요." }
            require(CoreRules.validStatusTransition(item.status, status, item.readiness.ready)) { "제목·실제 영상 또는 본문·발행 일정을 준비해 주세요." }
            // Reopening clears the old schedule; choosing a new time is an explicit editor action.
            current.content.copy(status = status, updatedAt = now,
                publishedAt = if (item.status == PreviewStatus.PUBLISHED) null else current.content.publishedAt,
                publishedUrl = if (item.status == PreviewStatus.PUBLISHED) null else current.content.publishedUrl,
                scheduledAt = if (item.status == PreviewStatus.PUBLISHED) null else current.content.scheduledAt,
                timeZoneId = if (item.status == PreviewStatus.PUBLISHED) null else current.content.timeZoneId)
        }
    }
    suspend fun publish(id: Long, at: LocalDateTime, url: String, views: String) {
        require(PreviewRules.validUrl(url)) { "HTTP 또는 HTTPS 게시물 URL을 입력해 주세요." }
        val value = requireNotNull(PreviewRules.views(views)) { "조회수 범위를 확인해 주세요." }
        val zone = requireNotNull(dao.content(id)).timeZoneId ?: ZoneId.systemDefault().id
        val epoch = CoreRules.instant(at.toLocalDate().toString(), at.toLocalTime().toString(), zone)
        require(epoch <= System.currentTimeMillis()) { "발행 완료 시각은 미래일 수 없습니다." }
        change(id) { current, now -> current.content.copy(status = PreviewStatus.PUBLISHED,
            publishedAt = epoch, publishedUrl = url.trim().ifBlank { null }, views = value, updatedAt = now) }
    }
    suspend fun url(id: Long, value: String) {
        require(PreviewRules.validUrl(value)) { "올바른 HTTP/HTTPS URL을 입력해 주세요." }
        change(id) { current, now -> current.content.copy(publishedUrl = value.trim().ifBlank { null }, updatedAt = now) }
    }
    suspend fun views(id: Long, text: String) {
        val value = requireNotNull(PreviewRules.views(text)) { "조회수 범위를 확인해 주세요." }
        change(id) { current, now ->
            require(current.content.status == PreviewStatus.PUBLISHED)
            current.content.copy(views = value, updatedAt = now)
        }
    }
    suspend fun toggleTask(id: Long, taskId: Long, checked: Boolean) = writes.withLock {
        database.withTransaction {
            val item = requireNotNull(dao.bundle(id))
            val task = requireNotNull(item.tasks.find { it.id == taskId })
            check(dao.updateTask(task.copy(isCompleted = checked)) == 1)
            dao.updateContent(item.content.copy(isSample = false, updatedAt = maxOf(System.currentTimeMillis(), item.content.updatedAt + 1)))
        }
    }
    suspend fun addTask(id: Long, name: String) = writes.withLock {
        require(name.trim().isNotEmpty() && name.length <= PreviewRules.TASK_LIMIT) { "작업명을1~80자로 입력해 주세요." }
        database.withTransaction {
            val item = requireNotNull(dao.bundle(id))
            dao.insertTask(ChecklistEntity(contentId = id, taskName = name.trim(), sortOrder = (item.tasks.maxOfOrNull { it.sortOrder } ?: -1) + 1))
            dao.updateContent(item.content.copy(isSample = false, updatedAt = maxOf(System.currentTimeMillis(), item.content.updatedAt + 1)))
        }
    }
    suspend fun remove(id: Long) = writes.withLock {
        val old = dao.bundle(id) ?: return@withLock
        database.withTransaction { check(dao.deleteContent(id) == 1) }
        withContext(Dispatchers.IO) { old.media.forEach { mediaStore.files.remove(it.localPath) } }
        runCatching { afterWrite() }
    }
    suspend fun resetSamples() {
        dao.sampleIds().forEach { id -> // Recheck under the same writer lock before deleting an edited sample.
            writes.withLock {
                val old = dao.bundle(id)
                if (old?.content?.isSample == true) {
                    database.withTransaction { dao.deleteContent(id) }
                    withContext(Dispatchers.IO) { old.media.forEach { mediaStore.files.remove(it.localPath) } }
                }
            }
        }
        runCatching { afterWrite() }
    }
    suspend fun createSamples() = writes.withLock {
        database.withTransaction {
            if (dao.sampleIds().isEmpty()) {
                val now = System.currentTimeMillis()
                dao.channels().forEach { channel ->
                    val id = dao.insertContent(ContentEntity(channelId = channel.id,
                        contentType = PreviewType.forChannel(channel.type).first(), title = "[샘플] 다음 콘텐츠 아이디어",
                        caption = "직접 수정하면 사용자 콘텐츠로 보존됩니다.", targetDate = LocalDate.now().plusDays(1).toString(),
                        createdAt = now, updatedAt = now, isSample = true))
                    dao.insertTasks(defaultTasks(channel.type).mapIndexed { index, name -> ChecklistEntity(contentId = id, taskName = name, sortOrder = index) })
                }
            }
        }
    }
    suspend fun saveMetric(channel: PreviewChannel, date: String, type: GrowthMetric, text: String, expected: MetricRevision? = null): MetricWriteResult = writes.withLock {
        val value = CoreRules.metric(channel, type, date, text)
        database.withTransaction {
            val ch = dao.channels().first { it.type == channel }
            val old = dao.metric(ch.id, date, type)
            val current = old?.let { MetricRevision(it.id, it.updatedAt, it.metricValue) }
            if (!MetricWritePolicy.mayReplace(current, expected)) return@withTransaction MetricWriteResult.Conflict(requireNotNull(current))
            val now = maxOf(System.currentTimeMillis(), (old?.updatedAt ?: 0) + 1)
            val row = MetricEntity(old?.id ?: 0, ch.id, date, type, value, MetricSource.MANUAL, old?.createdAt ?: now, now)
            if (old == null) dao.insertMetric(row) else dao.updateMetric(row)
            MetricWriteResult.Saved
        }
    }
    suspend fun reviseMetric(record: MetricRecord, text: String): MetricWriteResult = writes.withLock {
        val number=requireNotNull(NumberParser.parse(text,record.metric==GrowthMetric.WATCH_TIME)) { "수치 형식과 단위를 확인해 주세요." }
        Measurement.validate(record.channel,record.metric,number.value,record.kind,number.unit,record.date.toString(),record.periodStart,record.periodEnd)
        database.withTransaction {
            val current=dao.metricById(record.id) ?: throw IllegalStateException("이미 삭제된 기록입니다.")
            val expected=MetricRevision(record.id,record.updatedAt,record.value)
            val actual=MetricRevision(current.id,current.updatedAt,current.metricValue)
            if(!MetricWritePolicy.mayReplace(actual,expected)) return@withTransaction MetricWriteResult.Conflict(actual)
            require(current.metricType==record.metric && current.recordedDate==record.date.toString() &&
                current.measurementKind==record.kind && current.periodStart==record.periodStart && current.periodEnd==record.periodEnd) {
                "기록 기준이 변경되었습니다. 목록을 새로 고쳐 주세요."
            }
            val now=maxOf(System.currentTimeMillis(),current.updatedAt+1)
            check(dao.updateMetric(current.copy(metricValue=number.value,updatedAt=now,unit=number.unit,
                isEstimated=number.estimated,rawNumberText=number.raw))==1)
            MetricWriteResult.Saved
        }
    }
    suspend fun deleteMetric(record: MetricRecord) = writes.withLock {
        database.withTransaction {
            val channel = dao.channels().first { it.type == record.channel }
            val current = requireNotNull(dao.metricById(record.id)) { "이미 삭제된 기록입니다." }
            require(record.id == current.id && record.updatedAt == current.updatedAt && current.channelId == channel.id && current.metricType == record.metric && current.recordedDate == record.date.toString()) { "다른 작업에서 변경된 기록입니다. 목록을 다시 확인해 주세요." }
            dao.deleteMetric(current.id)
        }
        Unit
    }
    suspend fun updateChannel(type: PreviewChannel, name: String, account: String, url: String) = writes.withLock {
        require(name.trim().isNotEmpty() && name.length <= 80 && account.length <= 120 && PreviewRules.validUrl(url)) { "채널 이름·계정·URL을 확인해 주세요." }
        val row = dao.channels().first { it.type == type }
        check(dao.updateChannel(row.copy(name = name.trim(), accountName = account.trim().ifBlank { null }, profileUrl = url.trim().ifBlank { null })) == 1)
    }
    companion object {
        fun defaultTasks(channel: PreviewChannel) = when (channel) {
            PreviewChannel.INSTAGRAM -> listOf("아이디어 정리", "영상 촬영", "릴스 편집", "캡션 작성")
            PreviewChannel.YOUTUBE -> listOf("기획·대본", "영상 촬영", "영상 편집", "제목·설명 작성")
            PreviewChannel.BLOG -> listOf("주제·자료 조사", "사진 준비", "본문 작성", "최종 검토")
        }
    }
}
