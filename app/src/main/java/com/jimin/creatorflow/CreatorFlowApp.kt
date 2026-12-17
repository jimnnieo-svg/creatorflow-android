package com.jimin.creatorflow

import android.app.Application
import com.jimin.creatorflow.data.*
import com.jimin.creatorflow.media.MediaStore
import com.jimin.creatorflow.reminders.ReminderCoordinator
import kotlinx.coroutines.*

class CreatorFlowApp : Application() {
    val graph by lazy { AppGraph(this) }
    override fun onCreate() { super.onCreate(); graph }
}
class AppGraph(app: Application) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val database = AppDatabase.get(app)
    val media = MediaStore(app)
    val repository = WorkspaceRepository(database, media)
    val ocrImages = com.jimin.creatorflow.ocr.OcrImageStore(app)
    val ocrRepository = com.jimin.creatorflow.ocr.OcrRepository(database)
    val reminders = ReminderCoordinator(app, database)
    val settings = app.getSharedPreferences("creatorflow_preferences", Application.MODE_PRIVATE)
    suspend fun awaitReady() {
        try { ready.await() } catch (cancel: CancellationException) { throw cancel }
        catch (_: Exception) { repository.initialize(); runCatching { reminders.reconcile() } }
    }
    val ready = scope.async {
        repository.afterWrite = { reminders.reconcile() }
        repository.initialize()
        ocrImages.cleanup()
        runCatching { reminders.reconcile() }
    }
}
