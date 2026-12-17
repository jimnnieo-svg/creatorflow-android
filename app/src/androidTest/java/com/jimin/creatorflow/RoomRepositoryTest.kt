package com.jimin.creatorflow

import android.content.Context
import android.content.ContextWrapper
import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jimin.creatorflow.data.*
import com.jimin.creatorflow.media.MediaStore
import com.jimin.creatorflow.ui.preview.*
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import java.io.File
import java.time.*
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class RoomRepositoryTest {
    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var repo: WorkspaceRepository
    private lateinit var store: MediaStore
    private lateinit var root: File
    private lateinit var name: String
    @Before fun setup() = runBlocking {
        context = ApplicationProvider.getApplicationContext()
        root = File(context.cacheDir,"creatorflow-test-"+UUID.randomUUID()).apply { mkdirs() }
        val isolated = object: ContextWrapper(context) { override fun getFilesDir() = root }
        store = MediaStore(isolated)
        name = "creatorflow-test-"+UUID.randomUUID()+".db"
        db = Room.databaseBuilder(context,AppDatabase::class.java,name).build()
        repo = WorkspaceRepository(db,store);repo.initialize()
    }
    @After fun cleanup() { db.close();context.deleteDatabase(name);root.deleteRecursively() }
    private fun draft(title: String="실제 테스트") = EditorDraft(channel=PreviewChannel.BLOG,type=PreviewType.BLOG_POST,
        title=title,description="원고 보존",date=LocalDate.now().plusDays(1).toString(),scheduleSpecified=true)
    @Test fun defaultChannelsAreIdempotent() = runBlocking { repo.initialize();assertEquals(3,db.workspace().channels().size) }
    @Test fun createsCaptionDescriptionAndDefaultTasksAtomically() = runBlocking {
        val id=repo.save(null,draft().copy(caption="캡션",description="설명"));val item=repo.get(id)!!
        assertEquals("캡션",item.caption);assertEquals("설명",item.description);assertEquals(4,item.tasks.size)
    }
    @Test fun databaseReopeningRestoresPersistentContent() = runBlocking {
        val id=repo.save(null,draft());db.close()
        db=Room.databaseBuilder(context,AppDatabase::class.java,name).build()
        assertEquals("실제 테스트",db.workspace().content(id)!!.title)
    }
    @Test fun staleDraftCannotOverwriteAnotherChange() = runBlocking {
        val id=repo.save(null,draft());val old=repo.get(id)!!
        repo.addTask(id,"사용자 작업")
        assertTrue(runCatching { repo.save(id,draft("오래된 수정").copy(revision=old.revision)) }.isFailure)
        assertEquals("실제 테스트",repo.get(id)!!.title)
    }
    @Test fun updatePreservesCustomChecklistAndIndependentDescription() = runBlocking {
        val id=repo.save(null,draft());repo.addTask(id,"사용자 작성")
        val old=repo.get(id)!!;repo.save(id,draft("변경").copy(revision=old.revision,caption="짧은 캡션",description="긴 본문"))
        val item=repo.get(id)!!;assertEquals(5,item.tasks.size);assertEquals("긴 본문",item.description);assertEquals("짧은 캡션",item.caption)
    }
    @Test fun checkStateIsPersistedAndDoesNotPublish() = runBlocking {
        val id=repo.save(null,draft());val task=repo.get(id)!!.tasks.first();repo.toggleTask(id,task.id,true)
        assertTrue(repo.get(id)!!.tasks.first().completed);assertEquals(PreviewStatus.PLANNING,repo.get(id)!!.status)
    }
    @Test fun boundSearchCombinesChannelStatusAndLiteralQuery() = runBlocking {
        repo.save(null,draft("검색%_문자"));repo.save(null,draft("다른 제목"))
        val channel=db.workspace().channels().first { it.type==PreviewChannel.BLOG }.id
        assertEquals(1,db.workspace().search("%_",channel,PreviewStatus.PLANNING).first().size)
        assertTrue(db.workspace().search("%_",channel,PreviewStatus.PUBLISHED).first().isEmpty())
        assertTrue(db.workspace().search("' OR 1=1 --",null,null).first().isEmpty())
    }
    @Test fun sqliteForeignKeyRejectsMissingParent() = runBlocking {
        assertTrue(runCatching { db.workspace().insertTask(ChecklistEntity(contentId=Long.MAX_VALUE,taskName="잘못된 부모")) }.isFailure)
    }
    @Test fun sqliteChannelTypeIsUnique() = runBlocking {
        val first=db.workspace().channels().first()
        db.workspace().insertChannels(listOf(first.copy(id=0)))
        assertEquals(3,db.workspace().channels().size)
    }
    @Test fun sqliteChecklistOrderIsUnique() = runBlocking {
        val id=repo.save(null,draft());assertTrue(runCatching { db.workspace().insertTask(ChecklistEntity(contentId=id,taskName="충돌",sortOrder=0)) }.isFailure)
    }
    @Test fun sqliteTransactionRollsBackParentWhenChildFails() = runBlocking {
        val before=db.workspace().observeContents().first().size
        assertTrue(runCatching { db.withTransaction {
            val ch=db.workspace().channels().first().id
            val id=db.workspace().insertContent(ContentEntity(channelId=ch,contentType=PreviewType.REELS,title="트랜잭션",targetDate="2026-12-15",createdAt=1,updatedAt=1))
            db.workspace().insertTasks(listOf(ChecklistEntity(contentId=id,taskName="첫째"),ChecklistEntity(contentId=id,taskName="충돌")))
        } }.isFailure)
        assertEquals(before,db.workspace().observeContents().first().size)
    }
    @Test fun deletionCascadesToChecklistAndReminderRows() = runBlocking {
        val id=repo.save(null,draft());assertEquals(2,db.workspace().reminders().size);repo.remove(id)
        assertNull(repo.get(id));assertTrue(db.workspace().reminders().isEmpty())
        assertEquals(0,db.openHelper.readableDatabase.query("SELECT COUNT(*) FROM checklists").use { it.moveToFirst();it.getInt(0) })
    }
    @Test fun channelDeletionIsRestrictedWhileContentExists() = runBlocking {
        val id=repo.save(null,draft());val channel=db.workspace().content(id)!!.channelId
        assertTrue(runCatching { db.openHelper.writableDatabase.execSQL("DELETE FROM channels WHERE id = ?",arrayOf(channel)) }.isFailure)
    }
    @Test fun sampleResetKeepsUserAndEditedSample() = runBlocking {
        repo.createSamples();repo.createSamples();assertEquals(3,db.workspace().sampleIds().size)
        val edited=db.workspace().sampleIds().first();repo.addTask(edited,"사용자 수정")
        val own=repo.save(null,draft("사용자 데이터"));repo.resetSamples()
        assertTrue(db.workspace().sampleIds().isEmpty());assertNotNull(repo.get(edited));assertNotNull(repo.get(own))
    }
    @Test fun metricDuplicateRequiresExplicitOverwriteAndKeepsOneRow() = runBlocking {
        assertEquals(MetricWriteResult.Saved,repo.saveMetric(PreviewChannel.YOUTUBE,"2020-01-01",GrowthMetric.VIEWS,"100"))
        val conflict=repo.saveMetric(PreviewChannel.YOUTUBE,"2020-01-01",GrowthMetric.VIEWS,"200") as MetricWriteResult.Conflict
        assertEquals(MetricWriteResult.Saved,repo.saveMetric(PreviewChannel.YOUTUBE,"2020-01-01",GrowthMetric.VIEWS,"200",conflict.current))
        val rows=db.workspace().observeMetrics().first();assertEquals(1,rows.size);assertEquals(200L,rows.single().metricValue)
        assertEquals(MetricSource.MANUAL,rows.single().source)
    }
    @Test fun manualPublishRecordsUrlViewsAndReopeningClearsSchedule() = runBlocking {
        val id=repo.save(null,draft());repo.publish(id,LocalDateTime.now().minusMinutes(1).withSecond(0).withNano(0),"https://example.com/post","22")
        val item=repo.get(id)!!;assertEquals(PreviewStatus.PUBLISHED,item.status);assertEquals(22L,item.views)
        repo.status(id,PreviewStatus.PRODUCING);assertFalse(repo.get(id)!!.scheduleSpecified)
    }
    @Test fun reminderClaimIsAtMostOnceForExpectedSchedule() = runBlocking {
        repo.save(null,draft());val row=db.workspace().reminders().first()
        assertEquals(0,db.workspace().claimReminder(row.id,row.scheduledAt+1,1))
        assertEquals(1,db.workspace().claimReminder(row.id,row.scheduledAt,1))
        assertEquals(0,db.workspace().claimReminder(row.id,row.scheduledAt,2))
    }
    @Test fun mediaReorderingPreservesIdsWithoutUniqueCollision() = runBlocking {
        val a=store.files.copy("jpg", { byteArrayOf(1).inputStream() });val b=store.files.copy("jpg", { byteArrayOf(2).inputStream() })
        val first=PreviewMedia(-1,MediaKind.PHOTO,"첫째.jpg",1,access=MediaAccess.AVAILABLE,localPath=a.relative,mimeType="image/jpeg")
        val second=first.copy(id=-2,fileName="둘째.jpg",localPath=b.relative)
        val id=repo.save(null,draft().copy(media=listOf(first,second)));val item=repo.get(id)!!
        repo.save(id,draft().copy(revision=item.revision,media=item.media.reversed()))
        assertEquals(item.media.map { it.id }.reversed(),repo.get(id)!!.media.map { it.id })
        repo.remove(id);assertFalse(store.files.resolve(a.relative).exists());assertFalse(store.files.resolve(b.relative).exists())
    }
    @Test fun multipleThumbnailsAreRejectedBeforeWrite() = runBlocking {
        val media=PreviewMedia(-1,MediaKind.PHOTO,"thumb.jpg",1,isThumbnail=true,access=MediaAccess.AVAILABLE,localPath="a.jpg")
        assertTrue(runCatching { repo.save(null,draft().copy(media=listOf(media,media.copy(id=-2,localPath="b.jpg")))) }.isFailure)
        assertTrue(db.workspace().observeContents().first().isEmpty())
    }

    @Test fun sqliteReminderOffsetIsUnique() = runBlocking {
        val id=repo.save(null,draft());val row=db.workspace().reminders().first()
        assertTrue(runCatching { db.workspace().insertReminders(listOf(row.copy(id=0,contentId=id))) }.isFailure)
    }
    @Test fun sqliteMetricCompositeKeyRejectsDuplicateRows() = runBlocking {
        repo.saveMetric(PreviewChannel.YOUTUBE,"2020-01-01",GrowthMetric.VIEWS,"1")
        val row=db.workspace().observeMetrics().first().single()
        assertTrue(runCatching { db.workspace().insertMetric(row.copy(id=0)) }.isFailure)
    }
    @Test fun sqliteMediaPathAndOrderAreUnique() = runBlocking {
        val id=repo.save(null,draft());val a=MediaEntity(contentId=id,mediaType=MediaKind.PHOTO,localPath="a.jpg",mimeType="image/jpeg",fileName="test.jpg",fileSize=1,createdAt=1)
        db.workspace().insertMedia(listOf(a))
        assertTrue(runCatching { db.workspace().insertMedia(listOf(a.copy(sortOrder=1))) }.isFailure)
        assertTrue(runCatching { db.workspace().insertMedia(listOf(a.copy(localPath="b.jpg"))) }.isFailure)
    }
    @Test fun scheduleChangeReplacesEpochButKeepsSelectionAndRejectsOldClaim() = runBlocking {
        val id=repo.save(null,draft());val old=db.workspace().reminders().first()
        val item=repo.get(id)!!;repo.save(id,draft().copy(revision=item.revision,time="20:00"))
        val row=db.workspace().reminders().first { it.offsetMinutes==old.offsetMinutes }
        assertEquals(old.id,row.id);assertNotEquals(old.scheduledAt,row.scheduledAt)
        assertEquals(0,db.workspace().claimReminder(old.id,old.scheduledAt,System.currentTimeMillis()))
    }
    @Test fun disabledRemindersSurviveEditorReloadAndReenable() = runBlocking {
        val id=repo.save(null,draft().copy(reminders=ReminderSettings(false,setOf(1440,10))))
        val item=repo.get(id)!!;assertFalse(item.reminders.enabled);assertEquals(setOf(1440,10),item.reminders.offsets)
        repo.save(id,draft().copy(revision=item.revision,reminders=item.reminders.copy(enabled=true)))
        assertTrue(repo.get(id)!!.reminders.enabled)
    }
    @Test fun missingInternalFileIsUnavailableAndDoesNotBecomeReady() = runBlocking {
        val file=store.files.copy("mp4", { byteArrayOf(1).inputStream() })
        val media=PreviewMedia(-1,MediaKind.VIDEO,"owned.mp4",1,access=MediaAccess.AVAILABLE,localPath=file.relative,mimeType="video/mp4")
        val id=repo.save(null,EditorDraft(title="영상",media=listOf(media)));store.files.remove(file.relative)
        assertEquals(MediaAccess.UNAVAILABLE,repo.get(id)!!.media.single().access);assertFalse(repo.get(id)!!.readiness.ready)
    }
    @Test fun channelSwitchRetainsUserChecklist() = runBlocking {
        val id=repo.save(null,draft());repo.addTask(id,"직접 작성한 작업");val item=repo.get(id)!!
        repo.save(id,EditorDraft(channel=PreviewChannel.YOUTUBE,type=PreviewType.SHORTS,title=item.title,revision=item.revision))
        assertEquals(5,repo.get(id)!!.tasks.size);assertTrue(repo.get(id)!!.tasks.any { it.name=="직접 작성한 작업" })
    }

    @Test fun staleMetricConsentCannotOverwriteNewerValue() = runBlocking {
        repo.saveMetric(PreviewChannel.YOUTUBE,"2020-01-01",GrowthMetric.VIEWS,"100")
        val consent=(repo.saveMetric(PreviewChannel.YOUTUBE,"2020-01-01",GrowthMetric.VIEWS,"200") as MetricWriteResult.Conflict).current
        repo.saveMetric(PreviewChannel.YOUTUBE,"2020-01-01",GrowthMetric.VIEWS,"300",consent)
        assertTrue(repo.saveMetric(PreviewChannel.YOUTUBE,"2020-01-01",GrowthMetric.VIEWS,"200",consent) is MetricWriteResult.Conflict)
        assertEquals(300L,db.workspace().observeMetrics().first().single().metricValue)
    }
    @Test fun staleMetricDeletionPreservesNewerRecord() = runBlocking {
        repo.saveMetric(PreviewChannel.YOUTUBE,"2020-01-01",GrowthMetric.VIEWS,"100")
        val old=repo.metrics.first().single()
        repo.saveMetric(PreviewChannel.YOUTUBE,"2020-01-01",GrowthMetric.VIEWS,"200",MetricRevision(old.id,old.updatedAt,old.value))
        assertTrue(runCatching { repo.deleteMetric(old) }.isFailure)
        assertEquals(200L,repo.metrics.first().single().value)
    }
    @Test fun deletedMetricConsentCannotRecreateRecord() = runBlocking {
        repo.saveMetric(PreviewChannel.YOUTUBE,"2020-01-01",GrowthMetric.VIEWS,"100")
        val old=repo.metrics.first().single();repo.deleteMetric(old)
        assertTrue(runCatching { repo.saveMetric(old.channel,old.date.toString(),old.metric,"200",MetricRevision(old.id,old.updatedAt,old.value)) }.isFailure)
        assertTrue(repo.metrics.first().isEmpty())
    }
    @Test fun publishedCannotBecomeReadyWithoutNewSchedule() = runBlocking {
        val id=repo.save(null,draft());repo.publish(id,LocalDateTime.now().minusMinutes(1),"","0")
        assertTrue(runCatching { repo.status(id,PreviewStatus.READY_TO_PUBLISH) }.isFailure)
        assertEquals(PreviewStatus.PUBLISHED,repo.get(id)!!.status)
        repo.status(id,PreviewStatus.PRODUCING)
        assertFalse(repo.get(id)!!.scheduleSpecified)
    }
    @Test fun permissionRaceReleaseCannotClearNewerDeliveryClaim() = runBlocking {
        repo.save(null,draft());val row=db.workspace().reminders().first();val dao=db.workspace()
        assertEquals(1,dao.claimReminder(row.id,row.scheduledAt,10))
        assertEquals(0,dao.releaseReminderClaim(row.id,row.scheduledAt,9))
        assertEquals(1,dao.releaseReminderClaim(row.id,row.scheduledAt,10))
        assertEquals(1,dao.claimReminder(row.id,row.scheduledAt,11))
        assertEquals(0,dao.releaseReminderClaim(row.id,row.scheduledAt,10))
    }
}
