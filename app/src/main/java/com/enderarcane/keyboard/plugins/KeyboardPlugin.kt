package com.enderarcane.keyboard.plugins

/**
 * Plugin interface – Java/Kotlin plugins implement this.
 * Python plugins will be wrapped via Chaquopy later.
 */
interface KeyboardPlugin {
    val id: String
    val name: String
    val version: String

    /** Called when a key is about to be committed. Return modified text or original. */
    fun onTextCommit(text: String): String = text

    /** Optional suggestions for current composing text */
    fun getSuggestions(composing: String): List<String> = emptyList()

    /** Called when plugin is loaded */
    fun onLoad() {}

    /** Called when plugin is unloaded */
    fun onUnload() {}
}
