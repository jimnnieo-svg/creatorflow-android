package com.jimin.creatorflow

import android.content.Context
import android.content.ContextWrapper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jimin.creatorflow.data.*
import com.jimin.creatorflow.media.MediaStore
import com.jimin.creatorflow.ocr.*
import com.jimin.creatorflow.ui.preview.*
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class OcrRepositoryTest {
    private lateinit var db: AppDatabase;private lateinit var store: OcrRepository;private lateinit var repo: WorkspaceRepository;private lateinit var root: File
    @Before fun setup()= runBlocking {
        val context=ApplicationProvider.getApplicationContext<Context>();root=File(context.cacheDir,"ocr-test-"+UUID.randomUUID()).apply { mkdirs() }
        db=Room.inMemoryDatabaseBuilder(context,AppDatabase::class.java).build();repo=WorkspaceRepository(db,MediaStore(object:ContextWrapper(context) { override fun getFilesDir()=root }));repo.initialize();store=OcrRepository(db)
    }
    @After fun cleanup() { db.close();root.deleteRecursively() }
    private fun candidate(hash: String="a".repeat(64), value: Long=100)=OcrCandidate(hash,hash,PreviewChannel.YOUTUBE,GrowthMetric.VIEWS,ParsedNumber(value,MetricUnit.COUNT,false,value.toString()),"Views",OcrBox(0,0,100,50),MeasurementKind.CUMULATIVE_SNAPSHOT,"2020-01-30",channelConfirmed=true)
    private suspend fun count(table: String)=db.openHelper.readableDatabase.query("SELECT COUNT(*) FROM $table").use { it.moveToFirst();it.getInt(0) }
    @Test fun confirmedActualCandidatesPersistWithOcrSourceAndEvidence()=runBlocking {
        assertTrue(store.save(listOf(candidate())) is OcrSaveResult.Saved);assertEquals(MetricSource.OCR,repo.metrics.first().single().source);assertEquals(1,count("ocr_imports"));assertEquals(1,count("ocr_import_metrics"))
    }
    @Test fun duplicateScreenshotRequiresExplicitReprocessing()=runBlocking {
        store.save(listOf(candidate()));assertTrue(store.save(listOf(candidate())) is OcrSaveResult.DuplicateImages);assertEquals(1,count("channel_metrics"))
    }
    @Test fun explicitReprocessingKeepsSingleImportMetricAndEvidence()=runBlocking {
        store.save(listOf(candidate()));store.save(listOf(candidate()),reprocess=true);assertEquals(1,count("ocr_imports"));assertEquals(1,count("channel_metrics"));assertEquals(1,count("ocr_import_metrics"))
    }
    @Test fun existingManualRecordIsProtectedUntilRevisionConsent()=runBlocking {
        repo.saveMetric(PreviewChannel.YOUTUBE,"2020-01-30",GrowthMetric.VIEWS,"200")
        val c=candidate();val conflict=store.save(listOf(c)) as OcrSaveResult.Conflicts
        assertEquals(200L,repo.metrics.first().single().value);assertEquals(0,count("ocr_imports"))
        store.save(listOf(c),conflict.rows.mapValues { (_,r)->MetricRevision(r.id,r.updatedAt,r.metricValue) })
        assertEquals(100L,repo.metrics.first().single().value)
    }
    @Test fun staleConfirmationDoesNotOverwriteNewerManualData()=runBlocking {
        repo.saveMetric(PreviewChannel.YOUTUBE,"2020-01-30",GrowthMetric.VIEWS,"200");val c=candidate();val old=(store.save(listOf(c)) as OcrSaveResult.Conflicts).rows
        val revision=old.mapValues { (_,r)->MetricRevision(r.id,r.updatedAt,r.metricValue) }
        repo.saveMetric(PreviewChannel.YOUTUBE,"2020-01-30",GrowthMetric.VIEWS,"300",revision.values.single())
        assertTrue(store.save(listOf(c),revision) is OcrSaveResult.Conflicts);assertEquals(300L,repo.metrics.first().single().value)
    }
    @Test fun conflictingImagesCannotSilentlyChooseLastValue()=runBlocking {
        assertTrue(runCatching { store.save(listOf(candidate(),candidate("b".repeat(64),200))) }.isFailure);assertEquals(0,count("ocr_imports"));assertEquals(0,count("channel_metrics"))
    }
    @Test fun unknownMeasurementDoesNotWriteAnyRows()=runBlocking {
        assertTrue(runCatching { store.save(listOf(candidate().copy(kind=MeasurementKind.UNKNOWN))) }.isFailure);assertEquals(0,count("channel_metrics"))
    }
    @Test fun forcedSqliteFailureRollsBackImportAndMetricTogether()=runBlocking {
        db.openHelper.writableDatabase.execSQL("CREATE TRIGGER fixture_failure BEFORE INSERT ON channel_metrics BEGIN SELECT RAISE(ABORT,'synthetic transaction failure'); END")
        assertTrue(runCatching { store.save(listOf(candidate())) }.isFailure);assertEquals(0,count("ocr_imports"));assertEquals(0,count("channel_metrics"))
    }
    @Test fun periodDoesNotReplaceSameDayCumulativeSnapshot()=runBlocking {
        repo.saveMetric(PreviewChannel.YOUTUBE,"2020-01-30",GrowthMetric.VIEWS,"999")
        val period=candidate().copy(kind=MeasurementKind.PERIOD_TOTAL,periodStart="2020-01-24",periodEnd="2020-01-30")
        store.save(listOf(period));assertEquals(2,count("channel_metrics"));assertEquals(999L,repo.metrics.first().first { it.kind==MeasurementKind.CUMULATIVE_SNAPSHOT }.value)
    }
    @Test fun deletedConsentCannotResurrectRecord()=runBlocking {
        repo.saveMetric(PreviewChannel.YOUTUBE,"2020-01-30",GrowthMetric.VIEWS,"200");val c=candidate();val old=(store.save(listOf(c)) as OcrSaveResult.Conflicts).rows;val record=repo.metrics.first().single();repo.deleteMetric(record)
        assertTrue(runCatching { store.save(listOf(c),old.mapValues { (_,r)->MetricRevision(r.id,r.updatedAt,r.metricValue) }) }.isFailure);assertEquals(0,count("ocr_imports"))
    }
    @Test fun reviseOcrPeriodMetricKeepsItsSourceAndMeasurementBasis()=runBlocking {
        val period=candidate().copy(kind=MeasurementKind.PERIOD_TOTAL,periodStart="2020-01-24",periodEnd="2020-01-30")
        store.save(listOf(period))
        val before=repo.metrics.first().single()
        assertEquals(MetricWriteResult.Saved,repo.reviseMetric(before,"135"))
        val after=repo.metrics.first().single()
        assertEquals(135L,after.value);assertEquals(MetricSource.OCR,after.source)
        assertEquals(MeasurementKind.PERIOD_TOTAL,after.kind);assertEquals("2020-01-24",after.periodStart)
        assertEquals("2020-01-30",after.periodEnd);assertEquals(before.id,after.id)
    }
    @Test fun staleDashboardEditCannotOverwriteNewerMetricRevision()=runBlocking {
        store.save(listOf(candidate()))
        val stale=repo.metrics.first().single()
        assertEquals(MetricWriteResult.Saved,repo.reviseMetric(stale,"125"))
        assertTrue(repo.reviseMetric(stale,"150") is MetricWriteResult.Conflict)
        assertEquals(125L,repo.metrics.first().single().value)
    }
}
