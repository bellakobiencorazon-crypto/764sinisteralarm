
package com.example._764sinisteralarm

import android.app.*
import android.content.*
import android.media.*
import android.os.*
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.Duration
import java.time.format.DateTimeFormatter

class MainActivity : Activity() {

    private lateinit var layout: LinearLayout
    private val handler = Handler(Looper.getMainLooper())

    private val prefs by lazy {
        getSharedPreferences("764sinisteralarm_data", MODE_PRIVATE)
    }

    private val formatter =
        DateTimeFormatter.ofPattern("hh:mm a")

    private fun alarms(): MutableSet<String> {
        return prefs.getStringSet("alarms", emptySet())
            ?.toMutableSet() ?: mutableSetOf()
    }

    private fun saveAlarms(list: Set<String>) {
        val previous = alarms()

        (previous - list).forEach {
            AlarmScheduler.cancel(this, it)
        }

        prefs.edit().putStringSet("alarms", list).apply()
        AlarmScheduler.scheduleAll(this, list)
    }

    private fun isUnlocked(): Boolean {
        val now = LocalTime.now()
        return !now.isBefore(LocalTime.of(10, 0)) &&
                now.isBefore(LocalTime.of(13, 0))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createNotificationChannel()
        requestPermissionsIfNeeded()

        AlarmScheduler.scheduleAll(this, alarms())

        buildInterface()
        startCountdown()
    }

    private fun requestPermissionsIfNeeded() {

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(
                    android.Manifest.permission.POST_NOTIFICATIONS
                ),
                100
            )
        }

        if (Build.VERSION.SDK_INT >= 31) {
            val manager =
                getSystemService(ALARM_SERVICE) as AlarmManager

            if (!manager.canScheduleExactAlarms()) {
                startActivity(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                )
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {

            val channel = NotificationChannel(
                "764sinisteralarm_alarms",
                "764sinisteralarm Alarms",
                NotificationManager.IMPORTANCE_HIGH
            )

            channel.description = "Scheduled alarm notifications"
            channel.lockscreenVisibility =
                Notification.VISIBILITY_PUBLIC

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    private fun buildInterface() {

        layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(35, 45, 35, 30)
            setBackgroundColor(0xFF101820.toInt())
        }

        val title = TextView(this).apply {
            text = "764sinisteralarm"
            textSize = 30f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "YOUR ALARMS. YOUR ROUTINE."
            textSize = 12f
            setTextColor(0xFFAAAAAA.toInt())
            gravity = Gravity.CENTER
        }

        val countdown = TextView(this).apply {
            tag = "countdown"
            textSize = 38f
            setTextColor(0xFF66D9A5.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 40, 0, 5)
        }

        val countdownLabel = TextView(this).apply {
            text = "TIME UNTIL NEXT ALARM"
            textSize = 12f
            setTextColor(0xFFAAAAAA.toInt())
            gravity = Gravity.CENTER
        }

        val protection = TextView(this).apply {
            text = "PROTECTION WINDOW: 10 AM – 1 PM"
            textSize = 15f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 35, 0, 20)
        }

        val status = TextView(this).apply {
            tag = "status"
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, 5, 0, 20)
        }

        val addButton = Button(this).apply {
            text = "+ ADD ALARM"

            setOnClickListener {
                if (isUnlocked()) {
                    showTimePicker()
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Alarm editing is locked until 10 AM.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(countdown)
        layout.addView(countdownLabel)
        layout.addView(protection)
        layout.addView(status)
        layout.addView(addButton)

        setContentView(layout)
        refreshInterface()
    }

    private fun refreshInterface() {

        val list = alarms().sorted()
        val unlocked = isUnlocked()

        val status =
            layout.findViewWithTag<TextView>("status")

        status.text = if (unlocked) {
            "EDITING UNLOCKED"
        } else {
            "PROTECTION ACTIVE — ALARMS LOCKED"
        }

        status.setTextColor(
            if (unlocked) 0xFF66D9A5.toInt()
            else 0xFFFF7777.toInt()
        )

        layout.findViewWithTag<TextView>("countdown")
            ?.text = countdownText()

        while (layout.childCount > 7) {
            layout.removeViewAt(7)
        }

        val heading = TextView(this).apply {
            text = "YOUR SCHEDULED ALARMS"
            textSize = 15f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 20, 0, 10)
        }

        layout.addView(heading)

        if (list.isEmpty()) {
            val empty = TextView(this).apply {
                text = "No alarms yet. Add your first alarm."
                setTextColor(0xFFAAAAAA.toInt())
            }
            layout.addView(empty)
        }

        list.forEach { time ->

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(5, 8, 5, 8)
            }

            val timeText = TextView(this).apply {
                text = LocalTime.parse(time).format(formatter)
                textSize = 23f
                setTextColor(0xFFFFFFFF.toInt())

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            row.addView(timeText)

            if (unlocked) {
                val delete = Button(this).apply {
                    text = "DELETE"

                    setOnClickListener {
                        val updated = alarms()
                        updated.remove(time)
                        saveAlarms(updated)
                        refreshInterface()
                    }
                }

                row.addView(delete)

            } else {
                val locked = TextView(this).apply {
                    text = "LOCKED"
                    textSize = 11f
                    setTextColor(0xFFFF7777.toInt())
                }

                row.addView(locked)
            }

            layout.addView(row)
        }

        if (!unlocked) {
            val explanation = TextView(this).apply {
                text = "You can silence a ringing alarm, but cannot change your schedule until the protection window."
                textSize = 12f
                setTextColor(0xFFAAAAAA.toInt())
                setPadding(0, 20, 0, 0)
            }

            layout.addView(explanation)
        }
    }

    private fun showTimePicker() {

        val now = LocalTime.now()

        TimePickerDialog(
            this,
            { _, hour, minute ->

                val time = String.format(
                    "%02d:%02d",
                    hour,
                    minute
                )

                val updated = alarms()
                updated.add(time)

                saveAlarms(updated)
                refreshInterface()
            },
            now.hour,
            now.minute,
            false
        ).show()
    }

    private fun countdownText(): String {

        val list = alarms()

        if (list.isEmpty()) return "--:--:--"

        val now = LocalDateTime.now()

        val next = list.mapNotNull {

            try {
                var candidate =
                    now.toLocalDate().atTime(
                        LocalTime.parse(it)
                    )

                if (!candidate.isAfter(now)) {
                    candidate = candidate.plusDays(1)
                }

                candidate

            } catch (_: Exception) {
                null
            }

        }.minOrNull() ?: return "--:--:--"

        val duration = Duration.between(now, next)

        val hours = duration.toHours()
        val minutes = duration.toMinutes() % 60
        val seconds = duration.seconds % 60

        return String.format(
            "%02d:%02d:%02d",
            hours,
            minutes,
            seconds
        )
    }

    private fun startCountdown() {

        handler.post(object : Runnable {

            override fun run() {

                if (::layout.isInitialized) {

                    layout.findViewWithTag<TextView>("countdown")
                        ?.text = countdownText()

                    val currentStatus =
                        layout.findViewWithTag<TextView>("status")

                    if (currentStatus != null) {

                        val expected = if (isUnlocked()) {
                            "EDITING UNLOCKED"
                        } else {
                            "PROTECTION ACTIVE — ALARMS LOCKED"
                        }

                        if (currentStatus.text != expected) {
                            refreshInterface()
                        }
                    }
                }

                handler.postDelayed(this, 1000)
            }
        })
    }

    override fun onResume() {
        super.onResume()

        if (::layout.isInitialized) {
            refreshInterface()
            AlarmScheduler.scheduleAll(this, alarms())
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
