package com.nutricore.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class HealthyMotivationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                if (HealthyMotivationScheduler.isEnabled(context)) {
                    HealthyMotivationScheduler.scheduleAllDailyReminders(context)
                }
            }
            "com.nutricore.app.ACTION_DAILY_MOTIVATION" -> {
                if (HealthyMotivationScheduler.isEnabled(context)) {
                    val slot = intent.getIntExtra(
                        HealthyMotivationScheduler.EXTRA_SLOT,
                        HealthyMotivationScheduler.SLOT_MORNING
                    )
                    HealthyMotivationScheduler.showNotificationForSlot(context, slot)
                }
            }
        }
    }
}
