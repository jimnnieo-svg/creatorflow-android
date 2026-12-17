package com.jimin.creatorflow.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.jimin.creatorflow.CreatorFlowApp
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in setOf(ReminderCoordinator.ACTION_DELIVER, Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_MY_PACKAGE_REPLACED,
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED")) return
        val result = goAsync()
        val graph = (context.applicationContext as CreatorFlowApp).graph
        graph.scope.launch {
            try {
                withTimeout(9000) {
                    graph.awaitReady()
                    if (intent.action == ReminderCoordinator.ACTION_DELIVER && intent.hasExtra("reminderId"))
                        graph.reminders.deliver(intent.getLongExtra("reminderId", -1), intent.getLongExtra("expectedAt", -1))
                    else graph.reminders.reconcile()
                }
            } catch (_: Exception) { /* Reconciled at next app start; never crash the receiver. */ } finally { result.finish() }
        }
    }
}
