package com.enderarcane.keyboard.util

import android.content.Context
import android.content.SharedPreferences

object Prefs {
    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences("eas_keyboard", Context.MODE_PRIVATE)
    }

    var isOneHanded: Boolean
        get() = prefs.getBoolean("one_handed", false)
        set(value) = prefs.edit().putBoolean("one_handed", value).apply()

    var theme: String
        get() = prefs.getString("theme", "dark") ?: "dark"
        set(value) = prefs.edit().putString("theme", value).apply()

    fun getShortcuts(): Map<String, String> {
        // Example defaults – user can expand later
        return mapOf(
            "brb" to "birazdan dönerim",
            "ty" to "teşekkürler",
            "np" to "rica ederim",
            "omw" to "yoldayım"
        )
    }
}
