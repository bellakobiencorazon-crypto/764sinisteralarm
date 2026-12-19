
package com.example._764sinisteralarm

import android.app.*
import android.content.*
import android.os.Build
import java.time.LocalDateTime
import java.time.LocalTime

object AlarmScheduler {

    fun scheduleAll(context: Context, alarms: Set<String>) {
        alarms.forEach {
            schedule(context, it)
        }
    }

    fun schedule(context: Context, time: String) {

        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE)
                    as AlarmManager

        val parsed = LocalTime.parse(time)

        val now = LocalDateTime.now()

        var next = now.toLocalDate().atTime(parsed)

        if (!next.isAfter(now)) {
            next = next.plusDays(1)
        }

        val id = parsed.hour * 60 + parsed.minute

        val intent = Intent(
            context,
            AlarmReceiver::class.java
        ).apply {
            putExtra("alarm_time", time)
            putExtra("alarm_id", id)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = next
            .atZone(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val showIntent = PendingIntent.getActivity(
            context,
            999,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val info = AlarmManager.AlarmClockInfo(
            triggerTime,
            showIntent
        )

        if (Build.VERSION.SDK_INT >= 31 &&
            !alarmManager.canScheduleExactAlarms()
        ) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        } else {
            alarmManager.setAlarmClock(
                info,
                pendingIntent
            )
        }
    }

    fun cancel(context: Context, time: String) {

        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE)
                    as AlarmManager

        val parsed = LocalTime.parse(time)

        val id = parsed.hour * 60 + parsed.minute

        val intent = Intent(
            context,
            AlarmReceiver::class.java
        )

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_NO_CREATE or
                    PendingIntent.FLAG_IMMUTABLE
        )

        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
