package com.dontmissalert.notifications

import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.modules.core.DeviceEventManagerModule

object EventSender {
    private var reactContext: ReactApplicationContext? = null

    fun setContext(ctx: ReactApplicationContext) {
        reactContext = ctx
    }

    fun send(name: String, data: Map<String, Any?>) {
        val ctx = reactContext ?: return
        val map = Arguments.createMap()
        data.forEach { (k, v) ->
            when (v) {
                null -> map.putNull(k)
                is String -> map.putString(k, v)
                is Boolean -> map.putBoolean(k, v)
                is Int -> map.putInt(k, v)
                is Double -> map.putDouble(k, v)
                else -> map.putString(k, v.toString())
            }
        }
        ctx.getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
            .emit(name, map)
    }
}
