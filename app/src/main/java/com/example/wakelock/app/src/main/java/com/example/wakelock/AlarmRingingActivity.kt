
package com.example._764sinisteralarm

import android.app.*
import android.os.*
import android.media.*
import android.content.*
import android.view.Gravity
import android.widget.*

class AlarmRingingActivity : Activity() {

    private var ringtone: Ringtone? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }

        window.addFlags(
            android.view.WindowManager.LayoutParams
                .FLAG_KEEP_SCREEN_ON
        )

        val id = intent.getIntExtra("alarm_id", 0)

        val time =
            intent.getStringExtra("alarm_time") ?: "ALARM"

        val alarmUri =
            RingtoneManager.getDefaultUri(
                RingtoneManager.TYPE_ALARM
            ) ?: RingtoneManager.getDefaultUri(
                RingtoneManager.TYPE_NOTIFICATION
            )

        ringtone = RingtoneManager.getRingtone(
            this,
            alarmUri
        )

        if (Build.VERSION.SDK_INT >= 28) {
            ringtone?.isLooping = true
        }

        ringtone?.play()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(35, 35, 35, 35)
            setBackgroundColor(0xFF101820.toInt())
        }

        val title = TextView(this).apply {
            text = "WAKE UP!"
            textSize = 40f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
        }

        val alarmTime = TextView(this).apply {
            text = time
            textSize = 35f
            gravity = Gravity.CENTER
            setTextColor(0xFF66D9A5.toInt())
            setPadding(0, 30, 0, 50)
        }

        val dismiss = Button(this).apply {
            text = "DISMISS THIS ALARM"
            textSize = 18f

            setOnClickListener {

                ringtone?.stop()

                val manager = getSystemService(
                    NOTIFICATION_SERVICE
                ) as NotificationManager

                manager.cancel(id)

                finish()
            }
        }

        layout.addView(title)
        layout.addView(alarmTime)
        layout.addView(dismiss)

        setContentView(layout)
    }

    override fun onDestroy() {
        ringtone?.stop()
        super.onDestroy()
    }
}
