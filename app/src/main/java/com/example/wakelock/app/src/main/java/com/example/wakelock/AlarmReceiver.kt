
package com.example._764sinisteralarm

import android.app.*
import android.content.*
import android.os.Build

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        val time =
            intent.getStringExtra("alarm_time") ?: return

        val id =
            intent.getIntExtra("alarm_id", 0)

        // Schedule the next day's occurrence.
        AlarmScheduler.schedule(context, time)

        val openAlarm = Intent(
            context,
            AlarmRingingActivity::class.java
        ).apply {

            putExtra("alarm_id", id)
            putExtra("alarm_time", time)

            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val fullScreenIntent = PendingIntent.getActivity(
            context,
            id,
            openAlarm,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val builder = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(
                context,
                "764sinisteralarm_alarms"
            )
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }

        val notification = builder
            .setSmallIcon(
                android.R.drawable.ic_lock_idle_alarm
            )
            .setContentTitle("WAKE UP!")
            .setContentText("Your $time alarm is ringing.")
            .setCategory(Notification.CATEGORY_ALARM)
            .setPriority(Notification.PRIORITY_MAX)
            .setAutoCancel(false)
            .setOngoing(true)
            .setFullScreenIntent(
                fullScreenIntent,
                true
            )
            .build()

        val manager = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        try {
            manager.notify(id, notification)
        } catch (_: SecurityException) {
            // Notifications may not be permitted.
        }
    }
}
