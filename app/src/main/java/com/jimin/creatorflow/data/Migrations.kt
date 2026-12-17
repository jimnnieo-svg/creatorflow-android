package com.jimin.creatorflow.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object Migrations {
    val SQL_1_TO_2 = listOf(
        "ALTER TABLE channel_metrics ADD COLUMN measurementKind TEXT NOT NULL DEFAULT 'CUMULATIVE_SNAPSHOT'",
        "ALTER TABLE channel_metrics ADD COLUMN unit TEXT NOT NULL DEFAULT 'COUNT'",
        "ALTER TABLE channel_metrics ADD COLUMN periodStart TEXT",
        "ALTER TABLE channel_metrics ADD COLUMN periodEnd TEXT",
        "ALTER TABLE channel_metrics ADD COLUMN measurementKey TEXT NOT NULL DEFAULT ''",
        "ALTER TABLE channel_metrics ADD COLUMN isEstimated INTEGER NOT NULL DEFAULT 0",
        "ALTER TABLE channel_metrics ADD COLUMN rawNumberText TEXT NOT NULL DEFAULT ''",
        "ALTER TABLE channel_metrics ADD COLUMN collectionRef TEXT",
        "UPDATE channel_metrics SET measurementKind = CASE WHEN metricType IN ('SUBSCRIBERS','FOLLOWERS','NEIGHBORS') THEN 'POINT_IN_TIME' ELSE 'CUMULATIVE_SNAPSHOT' END",
        "UPDATE channel_metrics SET measurementKey = CASE WHEN measurementKind = 'POINT_IN_TIME' THEN 'POINT:' ELSE 'SNAPSHOT:' END || recordedDate",
        "DROP INDEX index_channel_metrics_channelId_recordedDate_metricType",
        "CREATE UNIQUE INDEX index_channel_metrics_channelId_metricType_measurementKey ON channel_metrics(channelId,metricType,measurementKey)",
        "CREATE TABLE IF NOT EXISTS ocr_imports (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, screenshotSha256 TEXT NOT NULL, channelId INTEGER NOT NULL, confirmedAt INTEGER NOT NULL, engineVersion TEXT NOT NULL, FOREIGN KEY(channelId) REFERENCES channels(id) ON UPDATE NO ACTION ON DELETE RESTRICT)",
        "CREATE UNIQUE INDEX index_ocr_imports_screenshotSha256 ON ocr_imports(screenshotSha256)",
        "CREATE INDEX index_ocr_imports_channelId ON ocr_imports(channelId)",
        "CREATE TABLE IF NOT EXISTS ocr_import_metrics (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, importId INTEGER NOT NULL, metricId INTEGER NOT NULL, rawLabel TEXT NOT NULL, rawNumberText TEXT NOT NULL, bounds TEXT NOT NULL, editedFields TEXT NOT NULL, annotations TEXT NOT NULL DEFAULT '', FOREIGN KEY(importId) REFERENCES ocr_imports(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(metricId) REFERENCES channel_metrics(id) ON UPDATE NO ACTION ON DELETE CASCADE)",
        "CREATE UNIQUE INDEX index_ocr_import_metrics_importId_metricId ON ocr_import_metrics(importId,metricId)",
        "CREATE INDEX index_ocr_import_metrics_metricId ON ocr_import_metrics(metricId)",
    )
    val FROM_1_TO_2 = object : Migration(1,2) {
        override fun migrate(db: SupportSQLiteDatabase) { SQL_1_TO_2.forEach(db::execSQL) }
    }
}
