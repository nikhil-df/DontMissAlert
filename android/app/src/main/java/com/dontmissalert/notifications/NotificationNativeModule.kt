package com.dontmissalert.notifications

import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.facebook.react.bridge.*

class NotificationNativeModule(private val reactCtx: ReactApplicationContext)
    : ReactContextBaseJavaModule(reactCtx) {

    init {
        EventSender.setContext(reactCtx)
    }

    override fun getName() = "NotificationNative"

    @ReactMethod
    fun isNotificationAccessGranted(promise: Promise) {
        try {
            val enabled = Settings.Secure.getString(
                reactCtx.contentResolver,
                "enabled_notification_listeners"
            )?.contains(reactCtx.packageName) == true
            promise.resolve(enabled)
        } catch (e: Exception) {
            promise.reject("ERR", e)
        }
    }

    @ReactMethod
    fun openNotificationAccessSettings() {
        val i = Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        reactCtx.startActivity(i)
    }

    @ReactMethod
    fun setTargets(array: ReadableArray) {
        val list = mutableListOf<String>()
        for (i in 0 until array.size()) list.add(array.getString(i) ?: "")
        Prefs.setTargets(reactCtx, list)
    }

    @ReactMethod
    fun setEnabled(enabled: Boolean) {
        Prefs.setEnabled(reactCtx, enabled)
    }

    @ReactMethod
    fun triggerTestAlarm(title: String?, text: String?) {
        AlarmForegroundService.start(
            reactCtx,
            title ?: "Test Alarm",
            text ?: "Triggered manually"
        )
    }

    @ReactMethod
    fun stopAlarm() {
        AlarmForegroundService.stop(reactCtx)
    }
}
