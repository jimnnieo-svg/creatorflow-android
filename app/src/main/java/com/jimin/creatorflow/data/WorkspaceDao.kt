package com.jimin.creatorflow.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import com.jimin.creatorflow.ui.preview.*

@Dao
interface WorkspaceDao {
    @Query("SELECT * FROM channels ORDER BY id") fun observeChannels(): Flow<List<ChannelEntity>>
    @Query("SELECT * FROM channels ORDER BY id") suspend fun channels(): List<ChannelEntity>
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertChannels(rows: List<ChannelEntity>)
    @Update suspend fun updateChannel(row: ChannelEntity): Int
    @Transaction @Query("SELECT * FROM contents ORDER BY createdAt DESC, id DESC")
    fun observeContents(): Flow<List<ContentBundle>>
    @Transaction @Query("""SELECT * FROM contents WHERE (:channelId IS NULL OR channelId = :channelId)
        AND (:status IS NULL OR status = :status) AND (:query = '' OR
        instr(lower(title), lower(:query)) > 0 OR instr(lower(caption), lower(:query)) > 0 OR
        instr(lower(description), lower(:query)) > 0 OR instr(lower(hashtags), lower(:query)) > 0)
        ORDER BY createdAt DESC, id DESC""")
    fun search(query: String, channelId: Long?, status: PreviewStatus?): Flow<List<ContentBundle>>
    @Transaction @Query("SELECT * FROM contents WHERE id = :id") suspend fun bundle(id: Long): ContentBundle?
    @Query("SELECT * FROM contents WHERE id = :id") suspend fun content(id: Long): ContentEntity?
    @Insert suspend fun insertContent(row: ContentEntity): Long
    @Update suspend fun updateContent(row: ContentEntity): Int
    @Query("DELETE FROM contents WHERE id = :id") suspend fun deleteContent(id: Long): Int
    @Query("SELECT id FROM contents WHERE isSample = 1") suspend fun sampleIds(): List<Long>
    @Insert suspend fun insertTasks(rows: List<ChecklistEntity>)
    @Insert suspend fun insertTask(row: ChecklistEntity): Long
    @Update suspend fun updateTask(row: ChecklistEntity): Int
    @Query("DELETE FROM content_media WHERE contentId = :id") suspend fun deleteMedia(id: Long)
    @Insert suspend fun insertMedia(rows: List<MediaEntity>)
    @Query("SELECT localPath FROM content_media") suspend fun mediaPaths(): List<String>
    @Query("DELETE FROM content_reminders WHERE contentId = :id") suspend fun deleteReminders(id: Long)
    @Insert suspend fun insertReminders(rows: List<ReminderEntity>)
    @Query("SELECT * FROM content_reminders") suspend fun reminders(): List<ReminderEntity>
    @Query("SELECT * FROM content_reminders WHERE id = :id") suspend fun reminder(id: Long): ReminderEntity?
    @Query("UPDATE content_reminders SET deliveredAt = :now WHERE id = :id AND scheduledAt = :expected AND deliveredAt IS NULL AND isEnabled = 1")
    suspend fun claimReminder(id: Long, expected: Long, now: Long): Int
    @Query("UPDATE content_reminders SET deliveredAt = NULL WHERE id = :id AND scheduledAt = :expected AND deliveredAt = :claimedAt")
    suspend fun releaseReminderClaim(id: Long, expected: Long, claimedAt: Long): Int
    @Query("SELECT * FROM channel_metrics ORDER BY recordedDate DESC, id DESC") fun observeMetrics(): Flow<List<MetricEntity>>
    @Query("SELECT * FROM channel_metrics WHERE channelId = :channel AND recordedDate = :date AND metricType = :type AND unit = 'COUNT' AND measurementKind IN ('CUMULATIVE_SNAPSHOT','POINT_IN_TIME')")
    suspend fun metric(channel: Long, date: String, type: GrowthMetric): MetricEntity?
    @Query("SELECT * FROM channel_metrics WHERE channelId = :channel AND metricType = :type AND measurementKey = :key")
    suspend fun metricByKey(channel: Long, type: GrowthMetric, key: String): MetricEntity?
    @Query("SELECT * FROM channel_metrics WHERE id = :id") suspend fun metricById(id: Long): MetricEntity?
    @Query("SELECT * FROM ocr_imports WHERE screenshotSha256 = :hash") suspend fun ocrImport(hash: String): OcrImportEntity?
    @Insert suspend fun insertOcrImport(row: OcrImportEntity): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertOcrEvidence(row: OcrEvidenceEntity)
    @Insert suspend fun insertMetric(row: MetricEntity): Long
    @Update suspend fun updateMetric(row: MetricEntity): Int
    @Query("DELETE FROM channel_metrics WHERE id = :id") suspend fun deleteMetric(id: Long): Int
}
