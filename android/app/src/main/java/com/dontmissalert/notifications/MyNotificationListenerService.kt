package com.dontmissalert.notifications

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.text.TextUtils
import java.util.Locale

class MyNotificationListenerService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (!Prefs.isEnabled(applicationContext)) return

        val n = sbn.notification ?: return
        val extras = n.extras

        val packageName = sbn.packageName ?: ""
        val title = (extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: "").trim()
        val text  = (extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()  ?: "").trim()
        val conv  = (extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString() ?: "").trim()

        // Send to JS (when app is alive), purely for debugging/UI use
        EventSender.send("onNotification", mapOf(
            "packageName" to packageName,
            "title" to title,
            "text" to text,
            "conversationTitle" to conv
        ))

        val haystack = listOf(title, text, conv)
            .filter { it.isNotEmpty() }
            .joinToString(" ")
            .lowercase(Locale.getDefault())

        val targets = Prefs.getTargets(applicationContext).map { it.lowercase(Locale.getDefault()) }

        val matched = targets.any { t ->
            !TextUtils.isEmpty(t) && haystack.contains(t)
        }

        if (matched) {
            // Start alarm even if app/JS is not running
            val alarmTitle = if (title.isNotEmpty()) title else "Priority Message"
            val alarmText  = if (text.isNotEmpty()) text else packageName
            AlarmForegroundService.start(applicationContext, alarmTitle, alarmText)
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        // optional: stop alarm when notification dismissed
        // AlarmForegroundService.stop(applicationContext)
    }
}
