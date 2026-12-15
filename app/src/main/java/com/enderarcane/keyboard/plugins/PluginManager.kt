package com.enderarcane.keyboard.plugins

import android.content.Context
import android.util.Log
import java.io.File

/**
 * Simple plugin loader.
 * - Built-in plugins registered in code
 * - Future: load .jar / .dex from filesDir/plugins/
 * - Python plugins will be handled via Chaquopy wrapper
 */
object PluginManager {
    private val plugins = mutableListOf<KeyboardPlugin>()
    private const val TAG = "EAS-PluginManager"

    fun init(context: Context) {
        plugins.clear()
        // Register built-in sample plugins
        plugins += SampleGreetingPlugin()
        plugins += SampleUpperPlugin()
        plugins.forEach {
            try {
                it.onLoad()
                Log.i(TAG, "Loaded plugin: ${it.name} (${it.id})")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load ${it.id}", e)
            }
        }
    }

    fun processText(text: String): String {
        var result = text
        for (p in plugins) {
            try {
                result = p.onTextCommit(result)
            } catch (e: Exception) {
                Log.e(TAG, "Plugin ${p.id} error", e)
            }
        }
        return result
    }

    fun getSuggestions(composing: String): List<String> {
        return plugins.flatMap {
            try { it.getSuggestions(composing) } catch (_: Exception) { emptyList() }
        }.distinct()
    }

    fun listPlugins(): List<KeyboardPlugin> = plugins.toList()
}

/** Örnek: "sa" yazınca "Selam!" */
class SampleGreetingPlugin : KeyboardPlugin {
    override val id = "eas.sample.greeting"
    override val name = "Selamlama"
    override val version = "1.0"
    override fun onTextCommit(text: String): String {
        return when (text.lowercase()) {
            "sa" -> "Selam! "
            "as" -> "Aleyküm selam "
            "nbr" -> "Naber? "
            else -> text
        }
    }
}

/** Örnek: "//upper " ile başlayan metni büyütür */
class SampleUpperPlugin : KeyboardPlugin {
    override val id = "eas.sample.upper"
    override val name = "Büyük Harf"
    override val version = "1.0"
    override fun onTextCommit(text: String): String {
        return if (text.startsWith("//upper ")) text.removePrefix("//upper ").uppercase() else text
    }
}
