package com.dontmissalert.notifications

import android.app.*
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.dontmissalert.R

class AlarmForegroundService : Service() {

    companion object {
        private const val CHANNEL_ID = "ALARM_CHANNEL"
        private const val NOTIF_ID = 1001
        const val ACTION_STOP = "com.dontmissalert.notifications.ACTION_STOP"

        fun start(ctx: Context, title: String, text: String) {
            val i = Intent(ctx, AlarmForegroundService::class.java).apply {
                putExtra("title", title)
                putExtra("text", text)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ctx.startForegroundService(i)
            } else {
                ctx.startService(i)
            }
        }

        fun stop(ctx: Context) {
            ctx.stopService(Intent(ctx, AlarmForegroundService::class.java))
        }
    }

    private var player: MediaPlayer? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        val title = intent?.getStringExtra("title") ?: "Priority Message"
        val text  = intent?.getStringExtra("text") ?: "Triggered by filter"

        val stopIntent = Intent(this, AlarmActionReceiver::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getBroadcast(
            this, 0, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher) // ✅ safer for now
            .setContentTitle(title)
            .setContentText(text)
            .setOngoing(true)
            .addAction(R.mipmap.ic_launcher, "STOP", stopPending) // ✅ with icon
            .build()

        startForeground(NOTIF_ID, notif)

        // Play alarm sound
        player?.release()
        player = MediaPlayer.create(this, R.raw.alarm).apply {
            isLooping = true
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            start()
        }

        return START_STICKY
    }

    override fun onDestroy() {
        player?.stop()
        player?.release()
        player = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (mgr.getNotificationChannel(CHANNEL_ID) == null) {
                val chan = NotificationChannel(
                    CHANNEL_ID,
                    "Priority Alarm",
                    NotificationManager.IMPORTANCE_HIGH
                )
                chan.setSound(null, null) // MediaPlayer handles sound
                mgr.createNotificationChannel(chan)
            }
        }
    }
}
