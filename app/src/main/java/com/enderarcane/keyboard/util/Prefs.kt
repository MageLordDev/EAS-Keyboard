package com.enderarcane.keyboard.util

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

object Prefs {
    private lateinit var sp: SharedPreferences

    fun init(ctx: Context) {
        sp = ctx.getSharedPreferences("eas_keyboard", Context.MODE_PRIVATE)
    }

    var isOneHanded: Boolean
        get() = sp.getBoolean("one_handed", false)
        set(v) = sp.edit().putBoolean("one_handed", v).apply()

    fun getShortcuts(): Map<String, String> {
        // built-in + user later
        return mapOf(
            "sa" to "Selam! ",
            "nbr" to "Naber? ",
            "tm" to "Tamam ",
            "slm" to "Selam "
        )
    }

    fun savePrivateClip(items: List<String>) {
        val arr = JSONArray()
        items.take(30).forEach { arr.put(it) }
        sp.edit().putString("private_clip", arr.toString()).apply()
    }

    fun loadPrivateClip(): List<String> {
        val raw = sp.getString("private_clip", "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.getString(it) }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
