
package com.example._764sinisteralarm

import android.content.*

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        if (intent.action ==
            Intent.ACTION_BOOT_COMPLETED
        ) {

            val prefs = context.getSharedPreferences(
                "764sinisteralarm_data",
                Context.MODE_PRIVATE
            )

            val alarms = prefs.getStringSet(
                "alarms",
                emptySet()
            ) ?: emptySet()

            AlarmScheduler.scheduleAll(
                context,
                alarms
            )
        }
    }
}
