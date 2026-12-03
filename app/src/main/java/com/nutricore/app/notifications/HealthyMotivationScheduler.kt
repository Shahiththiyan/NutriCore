package com.nutricore.app.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.nutricore.app.MainActivity
import com.nutricore.app.R
import java.time.LocalDate
import java.util.Calendar

data class MotivationMessage(
    val title: String,
    val body: String
)

object HealthyMotivationScheduler {

    const val CHANNEL_ID = "nutricore_healthy_motivation"
    const val EXTRA_SLOT = "extra_motivation_slot"
    const val SLOT_MORNING = 101
    const val SLOT_LUNCH = 102
    const val SLOT_EVENING = 103
    const val SLOT_TEST = 199

    private const val PREFS_NAME = "nutricore_notifications_prefs"
    private const val KEY_ENABLED = "reminders_enabled"
    private const val KEY_PERMISSION_ASKED = "permission_asked_once"

    private val morningMessages = listOf(
        MotivationMessage(
            "Fuel your morning right!",
            "Start with 20g+ protein (eggs, curd, soya, or lentils) and whole fruit for steady focus until lunch."
        ),
        MotivationMessage(
            "Morning Energy Check-In",
            "Skipping refined sugar at breakfast keeps blood sugar flat and stops mid-morning cravings. You've got this!"
        ),
        MotivationMessage(
            "Nourish your cells today",
            "A handful of soaked almonds, walnuts, or pumpkin seeds gives your brain clean Magnesium and Omega-3 right away."
        ),
        MotivationMessage(
            "Strong start, strong day!",
            "Pair 15 minutes of morning sunlight with whole foods today — your bones, mood, and immunity will thank you."
        ),
        MotivationMessage(
            "Feed your gut early",
            "Plain curd, kefir, or whole fruit with fiber wakes up your microbiome and keeps digestion smooth all day."
        ),
        MotivationMessage(
            "Small choices add up!",
            "One colorful fruit like guava, strawberries, or papaya covers 100% of your daily Vitamin C in 2 minutes."
        ),
        MotivationMessage(
            "Smart Breakfast Power",
            "Your morning insulin sensitivity is at its daily peak — fuel up with whole-food protein and fiber!"
        ),
        MotivationMessage(
            "Daily Wellness Spark",
            "Every whole-food meal is an investment in glowing skin, strong hair, and lasting energy. Log breakfast on NutriCore!"
        )
    )

    private val lunchMessages = listOf(
        MotivationMessage(
            "Balanced Plate Reminder",
            "Fill half your lunch plate with greens & colorful veggies, a quarter with protein, and a quarter with smart carbs!"
        ),
        MotivationMessage(
            "3x Iron Absorption Tip",
            "Eating spinach, moringa, lentils, or soya today? Squeeze fresh lemon right before eating — and wait 45 mins for tea/coffee!"
        ),
        MotivationMessage(
            "Beat the afternoon slump!",
            "Eat your veggies and protein first before rice or flatbread to cut post-lunch sleepiness by up to 30%."
        ),
        MotivationMessage(
            "Fight inflammation naturally",
            "Add turmeric + cracked black pepper, fresh ginger, or oily fish/flaxseeds to lunch to keep joints and arteries happy."
        ),
        MotivationMessage(
            "Midday Nutrient Boost",
            "How are your Magnesium, Zinc & Potassium bars looking today? Check NutriCore for a 1-tap whole-food boost!"
        ),
        MotivationMessage(
            "10-Minute Post-Lunch Magic",
            "A gentle 10-minute walk after lunch lets your muscles soak up glucose naturally for clean afternoon energy."
        ),
        MotivationMessage(
            "Eat the Rainbow Today",
            "Orange carrots, dark leafy greens, red tomatoes — every color delivers unique antioxidants for your heart and skin."
        ),
        MotivationMessage(
            "Protein Anchor Check",
            "Ask one quick question before lunch: 'Where is my 25g protein anchor on this plate?' Eggs, fish, chicken, soya, or thick lentils!"
        )
    )

    private val eveningMessages = listOf(
        MotivationMessage(
            "Evening Nutrition Check-In",
            "Take 10 seconds to log today's foods on NutriCore and spot any missing Magnesium, Zinc, Iron, or Vitamin C!"
        ),
        MotivationMessage(
            "Sleep Better Tonight",
            "Finish dinner 2.5 hours before bed and enjoy Magnesium-rich pumpkin seeds, spinach, or warm milk for deep, calm sleep."
        ),
        MotivationMessage(
            "Light & Nourishing Dinner",
            "Keep dinner protein- and veggie-forward so your body repairs smoothly overnight without heavy late-night sugar spikes."
        ),
        MotivationMessage(
            "Celebrate Today's Wins!",
            "Consistency beats perfection — every nutritious meal you chose today moved your health forward. Keep going!"
        ),
        MotivationMessage(
            "Close Today's Nutrient Gaps",
            "Open Gap Finder on NutriCore to see the exact whole foods that complete your nutrition for today."
        ),
        MotivationMessage(
            "Calm Mind, Restful Night",
            "A small evening handful of pistachios or pumpkin seeds provides natural melatonin and Magnesium for deeper recovery."
        ),
        MotivationMessage(
            "Gut & Recovery Boost",
            "Include fiber-rich veggies or plain curd at dinner to feed your gut microbiome while you sleep."
        ),
        MotivationMessage(
            "Tomorrow Starts Tonight",
            "Soak lentils, chickpeas, or almonds overnight right now — soaking unlocks up to 50% more minerals tomorrow!"
        )
    )

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily Healthy Eating Motivation",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Uplifting offline daily reminders to eat whole foods and stay on track with your nutrition goals."
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun isEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_ENABLED, false)
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        if (enabled) {
            scheduleAllDailyReminders(context)
        } else {
            cancelAllReminders(context)
        }
    }

    fun wasPermissionAskedOnce(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_PERMISSION_ASKED, false)
    }

    fun markPermissionAskedOnce(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_PERMISSION_ASKED, true).apply()
    }

    fun scheduleAllDailyReminders(context: Context) {
        createChannel(context)
        scheduleSlot(context, SLOT_MORNING, hour = 8, minute = 30)
        scheduleSlot(context, SLOT_LUNCH, hour = 12, minute = 45)
        scheduleSlot(context, SLOT_EVENING, hour = 18, minute = 45)
    }

    fun cancelAllReminders(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        listOf(SLOT_MORNING, SLOT_LUNCH, SLOT_EVENING).forEach { slot ->
            alarmManager.cancel(buildAlarmPendingIntent(context, slot))
        }
    }

    private fun scheduleSlot(context: Context, slot: Int, hour: Int, minute: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis() + 60_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            buildAlarmPendingIntent(context, slot)
        )
    }

    private fun buildAlarmPendingIntent(context: Context, slot: Int): PendingIntent {
        val intent = Intent(context, HealthyMotivationReceiver::class.java).apply {
            action = "com.nutricore.app.ACTION_DAILY_MOTIVATION"
            putExtra(EXTRA_SLOT, slot)
        }
        return PendingIntent.getBroadcast(
            context,
            slot,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showNotificationForSlot(context: Context, slot: Int) {
        if (!hasNotificationPermission(context)) return
        createChannel(context)

        val dayIndex = LocalDate.now().dayOfYear
        val msg = when (slot) {
            SLOT_MORNING -> morningMessages[dayIndex % morningMessages.size]
            SLOT_LUNCH -> lunchMessages[dayIndex % lunchMessages.size]
            SLOT_EVENING -> eveningMessages[dayIndex % eveningMessages.size]
            else -> {
                val all = morningMessages + lunchMessages + eveningMessages
                val idx = ((System.currentTimeMillis() / 1000L) % all.size).toInt()
                all[idx]
            }
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            slot,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_leaf)
            .setContentTitle(msg.title)
            .setContentText(msg.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(msg.body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(slot, notification)
        }
    }

    fun showWelcomeMotivation(context: Context) {
        if (!hasNotificationPermission(context)) return
        createChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            SLOT_TEST,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val body = "Daily offline reminders are active (8:30 AM, 12:45 PM & 6:45 PM). One nourishing whole-food choice at a time — you've got this!"
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_leaf)
            .setContentTitle("NutriCore Motivation Active!")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(SLOT_TEST, notification)
        }
    }
}
