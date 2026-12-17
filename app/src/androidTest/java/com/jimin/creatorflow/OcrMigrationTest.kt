package com.jimin.creatorflow

import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jimin.creatorflow.data.*
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import java.util.UUID

/** Actual Android migration/SQLite assertions; compilation is NOT execution. */
@RunWith(AndroidJUnit4::class)
class OcrMigrationTest {
    @get:Rule val helper=MigrationTestHelper(InstrumentationRegistry.getInstrumentation(),AppDatabase::class.java)
    private val name="ocr-migration-"+UUID.randomUUID()
    @After fun cleanup() { ApplicationProvider.getApplicationContext<android.content.Context>().deleteDatabase(name) }
    private fun seed() {
        helper.createDatabase(name,1).apply {
            execSQL("INSERT INTO channels(id,name,type,colorHex) VALUES(1,'YouTube','YOUTUBE','#DC2626')")
            execSQL("INSERT INTO contents(id,channelId,contentType,title,targetDate,createdAt,updatedAt,caption,description) VALUES(11,1,'SHORTS','migration fixture','2020-01-01',1,2,'caption','independent description')")
            execSQL("INSERT INTO checklists(id,contentId,taskName,sortOrder,isCompleted) VALUES(21,11,'task',0,1)")
            execSQL("INSERT INTO content_media(id,contentId,mediaType,localPath,mimeType,fileName,fileSize,createdAt) VALUES(31,11,'PHOTO','test.jpg','image/jpeg','synthetic.jpg',12,3)")
            execSQL("INSERT INTO content_reminders(id,contentId,offsetMinutes,scheduledAt) VALUES(41,11,60,1000)")
            execSQL("INSERT INTO channel_metrics(id,channelId,recordedDate,metricType,metricValue,source,createdAt,updatedAt) VALUES(51,1,'2020-01-01','VIEWS',1234,'MANUAL',10,11)")
            execSQL("INSERT INTO channel_metrics(id,channelId,recordedDate,metricType,metricValue,source,createdAt,updatedAt) VALUES(52,1,'2020-01-01','SUBSCRIBERS',50,'MANUAL',12,13)")
            close()
        }
    }
    @Test fun versionOneRowsAndMeaningSurviveValidatedMigration() {
        seed();val db=helper.runMigrationsAndValidate(name,2,true,Migrations.FROM_1_TO_2)
        for(table in listOf("channels","contents","checklists","content_media","content_reminders")) db.query("SELECT COUNT(*) FROM $table").use { assertTrue(it.moveToFirst());assertEquals(1,it.getInt(0)) }
        db.query("SELECT id,metricValue,source,createdAt,updatedAt,measurementKind,measurementKey FROM channel_metrics WHERE id=51").use {
            assertTrue(it.moveToFirst());assertEquals(51L,it.getLong(0));assertEquals(1234L,it.getLong(1));assertEquals("MANUAL",it.getString(2));assertEquals(10L,it.getLong(3));assertEquals(11L,it.getLong(4));assertEquals("CUMULATIVE_SNAPSHOT",it.getString(5));assertEquals("SNAPSHOT:2020-01-01",it.getString(6))
        }
        db.query("SELECT measurementKind,measurementKey FROM channel_metrics WHERE id=52").use { assertTrue(it.moveToFirst());assertEquals("POINT_IN_TIME",it.getString(0));assertEquals("POINT:2020-01-01",it.getString(1)) }
        db.query("SELECT description FROM contents WHERE id=11").use { assertTrue(it.moveToFirst());assertEquals("independent description",it.getString(0)) }
        db.query("SELECT COUNT(*) FROM ocr_imports").use { assertTrue(it.moveToFirst());assertEquals(0,it.getInt(0)) };db.close()
    }
    @Test fun periodAndSnapshotCoexistButDuplicatePeriodIsRejectedAfterMigration() {
        seed();val db=helper.runMigrationsAndValidate(name,2,true,Migrations.FROM_1_TO_2)
        val sql="INSERT INTO channel_metrics(channelId,recordedDate,metricType,metricValue,source,createdAt,updatedAt,measurementKind,measurementKey,periodStart,periodEnd) VALUES(1,'2020-01-01','VIEWS',100,'OCR',20,20,'PERIOD_TOTAL','PERIOD:2019-12-26:2020-01-01','2019-12-26','2020-01-01')"
        db.execSQL(sql);assertTrue(runCatching { db.execSQL(sql) }.isFailure)
        db.query("PRAGMA foreign_key_check").use { assertEquals(0,it.count) };db.close()
    }
}
