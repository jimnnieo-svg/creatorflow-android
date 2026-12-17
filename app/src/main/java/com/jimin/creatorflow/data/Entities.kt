package com.jimin.creatorflow.data

import androidx.room.*
import com.jimin.creatorflow.ocr.*
import com.jimin.creatorflow.ui.preview.*

@Entity(tableName = "channels", indices = [Index(value = ["type"], unique = true)])
data class ChannelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, val type: PreviewChannel, val colorHex: String,
    val accountName: String? = null, val profileUrl: String? = null,
)
@Entity(tableName = "contents", foreignKeys = [ForeignKey(entity = ChannelEntity::class,
    parentColumns = ["id"], childColumns = ["channelId"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index("channelId"), Index(value = ["status", "scheduledAt"]), Index(value = ["channelId", "status"])])
data class ContentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val channelId: Long, val contentType: PreviewType, val title: String,
    @ColumnInfo(defaultValue = "''") val caption: String = "",
    @ColumnInfo(defaultValue = "''") val description: String = "",
    @ColumnInfo(defaultValue = "''") val hashtags: String = "",
    val targetDate: String, val scheduledAt: Long? = null, val timeZoneId: String? = null,
    val publishedAt: Long? = null, val publishedUrl: String? = null,
    @ColumnInfo(defaultValue = "'PLANNING'") val status: PreviewStatus = PreviewStatus.PLANNING,
    @ColumnInfo(defaultValue = "0") val views: Long = 0,
    val createdAt: Long, val updatedAt: Long,
    @ColumnInfo(defaultValue = "0") val isSample: Boolean = false,
)
@Entity(tableName = "checklists", foreignKeys = [ForeignKey(entity = ContentEntity::class,
    parentColumns = ["id"], childColumns = ["contentId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("contentId"), Index(value = ["contentId", "sortOrder"], unique = true)])
data class ChecklistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0, val contentId: Long, val taskName: String,
    @ColumnInfo(defaultValue = "0") val isCompleted: Boolean = false,
    @ColumnInfo(defaultValue = "0") val sortOrder: Int = 0,
)
@Entity(tableName = "content_media", foreignKeys = [ForeignKey(entity = ContentEntity::class,
    parentColumns = ["id"], childColumns = ["contentId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("contentId"), Index(value = ["contentId", "sortOrder"], unique = true), Index(value = ["localPath"], unique = true)])
data class MediaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0, val contentId: Long, val mediaType: MediaKind,
    val localPath: String, val mimeType: String, val fileName: String, val fileSize: Long,
    val durationMs: Long? = null, @ColumnInfo(defaultValue = "0") val sortOrder: Int = 0,
    @ColumnInfo(defaultValue = "0") val isThumbnail: Boolean = false, val createdAt: Long,
    val width: Int? = null, val height: Int? = null, val sha256: String? = null,
)
@Entity(tableName = "content_reminders", foreignKeys = [ForeignKey(entity = ContentEntity::class,
    parentColumns = ["id"], childColumns = ["contentId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("contentId"), Index(value = ["contentId", "offsetMinutes"], unique = true)])
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0, val contentId: Long, val offsetMinutes: Int,
    val scheduledAt: Long, @ColumnInfo(defaultValue = "1") val isEnabled: Boolean = true,
    val deliveredAt: Long? = null,
)
@Entity(tableName = "channel_metrics", foreignKeys = [ForeignKey(entity = ChannelEntity::class,
    parentColumns = ["id"], childColumns = ["channelId"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index("channelId"), Index(value = ["channelId", "metricType", "measurementKey"], unique = true),
        Index(value = ["recordedDate", "metricType"])])
data class MetricEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0, val channelId: Long, val recordedDate: String,
    val metricType: GrowthMetric, val metricValue: Long, val source: MetricSource = MetricSource.MANUAL,
    val createdAt: Long, val updatedAt: Long,
    @ColumnInfo(defaultValue = "'CUMULATIVE_SNAPSHOT'") val measurementKind: MeasurementKind = Measurement.defaultKind(metricType),
    @ColumnInfo(defaultValue = "'COUNT'") val unit: MetricUnit = MetricUnit.COUNT,
    val periodStart: String? = null, val periodEnd: String? = null,
    @ColumnInfo(defaultValue = "''") val measurementKey: String = Measurement.key(measurementKind,recordedDate,periodStart,periodEnd),
    @ColumnInfo(defaultValue = "0") val isEstimated: Boolean = false,
    @ColumnInfo(defaultValue = "''") val rawNumberText: String = "",
    val collectionRef: String? = null,
)
@Entity(tableName = "ocr_imports", foreignKeys = [ForeignKey(entity = ChannelEntity::class,parentColumns = ["id"],childColumns = ["channelId"],onDelete = ForeignKey.RESTRICT)],
    indices = [Index(value = ["screenshotSha256"],unique = true),Index("channelId")])
data class OcrImportEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val screenshotSha256: String,
    val channelId: Long, val confirmedAt: Long, val engineVersion: String)
@Entity(tableName = "ocr_import_metrics", foreignKeys = [
    ForeignKey(entity = OcrImportEntity::class,parentColumns = ["id"],childColumns = ["importId"],onDelete = ForeignKey.CASCADE),
    ForeignKey(entity = MetricEntity::class,parentColumns = ["id"],childColumns = ["metricId"],onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["importId","metricId"],unique = true),Index("metricId")])
data class OcrEvidenceEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val importId: Long, val metricId: Long,
    val rawLabel: String, val rawNumberText: String, val bounds: String, val editedFields: String,
    @ColumnInfo(defaultValue = "''") val annotations: String = "")
data class ContentBundle(
    @Embedded val content: ContentEntity,
    @Relation(parentColumn = "channelId", entityColumn = "id") val channel: ChannelEntity,
    @Relation(parentColumn = "id", entityColumn = "contentId") val tasks: List<ChecklistEntity>,
    @Relation(parentColumn = "id", entityColumn = "contentId") val media: List<MediaEntity>,
    @Relation(parentColumn = "id", entityColumn = "contentId") val reminders: List<ReminderEntity>,
)
class Converters {
    @TypeConverter fun kind(value: String): MeasurementKind = MeasurementKind.valueOf(value)
    @TypeConverter fun kind(value: MeasurementKind): String = value.name
    @TypeConverter fun unit(value: String): MetricUnit = MetricUnit.valueOf(value)
    @TypeConverter fun unit(value: MetricUnit): String = value.name
    @TypeConverter fun channel(value: String): PreviewChannel = PreviewChannel.valueOf(value)
    @TypeConverter fun channel(value: PreviewChannel): String = value.name
    @TypeConverter fun type(value: String): PreviewType = PreviewType.valueOf(value)
    @TypeConverter fun type(value: PreviewType): String = value.name
    @TypeConverter fun status(value: String): PreviewStatus = PreviewStatus.valueOf(value)
    @TypeConverter fun status(value: PreviewStatus): String = value.name
    @TypeConverter fun media(value: String): MediaKind = MediaKind.valueOf(value)
    @TypeConverter fun media(value: MediaKind): String = value.name
    @TypeConverter fun metric(value: String): GrowthMetric = GrowthMetric.valueOf(value)
    @TypeConverter fun metric(value: GrowthMetric): String = value.name
    @TypeConverter fun source(value: String): MetricSource = MetricSource.valueOf(value)
    @TypeConverter fun source(value: MetricSource): String = value.name
}
