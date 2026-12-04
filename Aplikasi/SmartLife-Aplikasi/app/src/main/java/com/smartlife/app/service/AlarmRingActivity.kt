package com.smartlife.app.service

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.view.WindowManager
import android.widget.TextView
import android.widget.ImageButton
import com.smartlife.app.R

class AlarmRingActivity : Activity() {

    private var ringtone: android.media.Ringtone? = null
    private var wakeLock: PowerManager.WakeLock? = null

    private val stopReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            stopAlarmAndFinish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep screen ON and show over lockscreen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }

        // Acquire wake lock
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.FULL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
            "SmartLife:AlarmWakeLock"
        )
        wakeLock?.acquire(60 * 1000L) // Max 60 seconds

        setContentView(R.layout.activity_alarm_ring)

        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Pengingat"
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: ""

        findViewById<TextView>(R.id.tv_alarm_title)?.text = title
        findViewById<TextView>(R.id.tv_alarm_message)?.text = message
        findViewById<ImageButton>(R.id.btn_dismiss_alarm)?.setOnClickListener {
            stopAlarmAndFinish()
        }

        // Play alarm sound (LOOPING until dismissed)
        val alarmUri: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        ringtone = RingtoneManager.getRingtone(this, alarmUri)
        ringtone?.audioAttributes = android.media.AudioAttributes.Builder()
            .setUsage(android.media.AudioAttributes.USAGE_ALARM)
            .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        // Set max volume for alarm
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audioManager.setStreamVolume(
            AudioManager.STREAM_ALARM,
            audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM),
            0
        )

        // Enable looping so alarm keeps ringing until dismissed
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ringtone?.isLooping = true
        }
        ringtone?.play()

        // Register stop receiver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(stopReceiver, IntentFilter(ACTION_STOP_ALARM), RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(stopReceiver, IntentFilter(ACTION_STOP_ALARM))
        }
    }

    private fun stopAlarmAndFinish() {
        ringtone?.stop()
        wakeLock?.release()
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        ringtone?.stop()
        wakeLock?.let { if (it.isHeld) it.release() }
        try { unregisterReceiver(stopReceiver) } catch (_: Exception) {}
    }

    companion object {
        const val EXTRA_TITLE = "alarm_title"
        const val EXTRA_MESSAGE = "alarm_message"
        const val ACTION_STOP_ALARM = "com.smartlife.app.STOP_ALARM"

        fun startAlarm(context: Context, title: String, message: String) {
            val intent = Intent(context, AlarmRingActivity::class.java).apply {
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_MESSAGE, message)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION
            }
            context.startActivity(intent)
        }
    }
}
