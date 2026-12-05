package com.dontmissalert.notifications

import android.content.Context
import org.json.JSONArray

object Prefs {
    private const val FILE = "notif_prefs"
    private const val KEY_TARGETS = "target_names"
    private const val KEY_ENABLED = "enabled"

    fun setTargets(ctx: Context, names: List<String>) {
        val arr = JSONArray()
        names.forEach { arr.put(it) }
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TARGETS, arr.toString())
            .apply()
    }

    fun getTargets(ctx: Context): List<String> {
        val s = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getString(KEY_TARGETS, "[]") ?: "[]"
        val arr = JSONArray(s)
        return buildList { for (i in 0 until arr.length()) add(arr.getString(i)) }
    }

    fun setEnabled(ctx: Context, enabled: Boolean) {
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun isEnabled(ctx: Context): Boolean {
        return ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, true)
    }
}
