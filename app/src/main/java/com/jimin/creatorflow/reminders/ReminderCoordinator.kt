package com.jimin.creatorflow.reminders

import android.Manifest
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.net.toUri
import androidx.core.content.edit
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.room.withTransaction
import com.jimin.creatorflow.MainActivity
import com.jimin.creatorflow.R
import com.jimin.creatorflow.data.*
import com.jimin.creatorflow.ui.preview.PreviewStatus
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.*
import java.time.format.DateTimeFormatter

class ReminderCoordinator(private val context: Context, private val db: AppDatabase) {
    private val alarms = context.getSystemService(AlarmManager::class.java)
    private val preferences = context.getSharedPreferences("reminder_registry", Context.MODE_PRIVATE)
    private val lock = Mutex()
    @Volatile private var lastSyncFailed = false
    fun exactAllowed() = Build.VERSION.SDK_INT < 31 || alarms.canScheduleExactAlarms()
    fun notificationsAllowed() = NotificationManagerCompat.from(context).areNotificationsEnabled() &&
        (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
    fun status(): String = when {
        lastSyncFailed -> "예약 갱신을 완료하지 못했습니다. 콘텐츠는 저장되어 있으며 앱을 다시 열면 예약을 복구합니다."
        !notificationsAllowed() -> "알림 권한이 꺼져 있습니다. 설정에서 허용해 주세요."
        !exactAllowed() -> "일반 알림 예약 사용 중 · 절전 정책에 따라 지연될 수 있습니다."
        else -> "정확한 예약 사용 가능 · 제조사 절전·강제 중지에 따라 전달이 제한될 수 있습니다."
    }
    private fun pending(id: Long, at: Long): PendingIntent = PendingIntent.getBroadcast(context, 0,
        Intent(context, ReminderReceiver::class.java).setAction(ACTION_DELIVER).setData(CoreRules.alarmIdentity(id).toUri())
            .putExtra("reminderId", id).putExtra("expectedAt", at), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    private fun channel() {
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL, context.getString(R.string.reminder_channel), NotificationManager.IMPORTANCE_DEFAULT))
    }
    suspend fun reconcile() {
        try { lock.withLock {
        channel()
        val dao = db.workspace(); val rows = dao.reminders()
        val old = preferences.getStringSet("ids", emptySet()).orEmpty().toSet()
        // Registry is committed before touching the OS, allowing retry after interrupted cancellation/scheduling.
        val known = old + rows.map { it.id.toString() }
        preferences.edit(commit = true) { putStringSet("ids", known) }
        known.forEach { raw -> raw.toLongOrNull()?.let { alarms.cancel(pending(it, 0)) } }
        val scheduled = mutableSetOf<String>(); val now = System.currentTimeMillis()
        for (row in rows) {
            val content = dao.content(row.contentId) ?: continue
            if (!CoreRules.reminderMatches(row, content)) continue
            if (!CoreRules.futureReminder(row.scheduledAt, row.isEnabled, row.deliveredAt,
                    content.status == PreviewStatus.PUBLISHED, now) || !notificationsAllowed()) continue
            val pi = pending(row.id, row.scheduledAt)
            // Persist all candidates first. A denied exact alarm falls back without failing content save.
            try {
                if (exactAllowed()) alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, row.scheduledAt, pi)
                else alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, row.scheduledAt, pi)
            } catch (_: SecurityException) { alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, row.scheduledAt, pi) }
            scheduled += row.id.toString()
        }
        preferences.edit(commit = true) { putStringSet("ids", scheduled) }
        }; lastSyncFailed = false
        } catch (cancel: kotlinx.coroutines.CancellationException) { throw cancel }
          catch (error: Exception) { lastSyncFailed = true; throw error }
    }
    suspend fun deliver(id: Long, expected: Long) = lock.withLock {
        if (!notificationsAllowed()) return@withLock
        val dao = db.workspace(); val now = System.currentTimeMillis()
        val data = db.withTransaction {
            val row = dao.reminder(id) ?: return@withTransaction null
            val content = dao.content(row.contentId) ?: return@withTransaction null
            if (!CoreRules.deliverable(row, content, expected, now)) return@withTransaction null
            if (dao.claimReminder(id, expected, now) != 1) return@withTransaction null
            content to dao.channels().first { it.id == content.channelId }
        } ?: return@withLock
        val (content, channel) = data
        val zone = ZoneId.of(content.timeZoneId ?: ZoneId.systemDefault().id)
        val time = Instant.ofEpochMilli(requireNotNull(content.scheduledAt)).atZone(zone).format(DateTimeFormatter.ofPattern("M/d HH:mm"))
        val left = ((content.scheduledAt - now) / 60000L).coerceAtLeast(0)
        val intent = Intent(context, MainActivity::class.java).setAction("com.jimin.creatorflow.OPEN_CONTENT")
            .setData("creatorflow://content/${content.id}".toUri())
            .putExtra("contentId", content.id).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val open = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        channel()
        val notification = NotificationCompat.Builder(context, CHANNEL).setSmallIcon(R.drawable.ic_bell)
            .setContentTitle(content.title).setContentText("${channel.name} · $time · ${left}분 남음")
            .setSubText(context.getString(R.string.app_name)).setContentIntent(open).setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .addAction(R.drawable.ic_library, context.getString(R.string.open_content), open).build()
        // Permission may be revoked between checking and posting. Never crash a receiver.
        try { NotificationManagerCompat.from(context).notify("reminder-$id", 0, notification) } catch (_: SecurityException) {
            // A permission race is not a successful delivery. Conditional rollback cannot undo a newer claim.
            dao.releaseReminderClaim(id, expected, now)
        }
    }
    companion object { const val ACTION_DELIVER = "com.jimin.creatorflow.DELIVER_REMINDER"; const val CHANNEL = "publishing_reminders" }
}
