package com.dontmissalert.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == AlarmForegroundService.ACTION_STOP) {
            AlarmForegroundService.stop(context)
        }
    }
}
