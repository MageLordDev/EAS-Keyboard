package com.enderarcane.keyboard.ime

import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.widget.TextView
import com.enderarcane.keyboard.plugins.PluginManager
import com.enderarcane.keyboard.ui.KeyboardView
import com.enderarcane.keyboard.util.Prefs

class EASInputMethodService : InputMethodService() {

    private var keyboardView: KeyboardView? = null

    override fun onCreate() {
        super.onCreate()
        try {
            Prefs.init(this)
            PluginManager.init(this)
        } catch (e: Exception) {
            Log.e("EAS-IME", "init error", e)
        }
    }

    override fun onCreateInputView(): View {
        return try {
            keyboardView = KeyboardView(this).also {
                it.setOnKeyListener { keyCode, isShift -> handleKey(keyCode, isShift) }
            }
            keyboardView!!
        } catch (e: Exception) {
            Log.e("EAS-IME", "onCreateInputView crash", e)
            // Never return null / blank
            TextView(this).apply {
                text = "EAS Keyboard yüklenemedi:\n${e.message}"
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.BLACK)
                setPadding(40, 60, 40, 60)
                gravity = Gravity.CENTER
                textSize = 14f
                minimumHeight = 300
            }
        }
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        try { keyboardView?.resetShift() } catch (_: Exception) {}
    }

    private fun handleKey(code: Int, isShift: Boolean) {
        val ic: InputConnection = currentInputConnection ?: return
        try {
            when (code) {
                KeyboardView.KEYCODE_DELETE -> ic.deleteSurroundingText(1, 0)
                KeyboardView.KEYCODE_ENTER -> ic.performEditorAction(EditorInfo.IME_ACTION_DONE)
                KeyboardView.KEYCODE_SPACE -> ic.commitText(" ", 1)
                KeyboardView.KEYCODE_SHIFT -> keyboardView?.toggleShift()
                KeyboardView.KEYCODE_SYMBOLS -> keyboardView?.showSymbols()
                KeyboardView.KEYCODE_ABC -> keyboardView?.showLetters()
                KeyboardView.KEYCODE_CALCULATOR -> keyboardView?.setCalculatorVisible(true)
                else -> {
                    var char = code.toChar()
                    if (isShift && char.isLetter()) char = char.uppercaseChar()
                    var text = char.toString()
                    // simple shortcuts
                    val shortcuts = mapOf("sa" to "Selam! ", "nbr" to "Naber? ")
                    text = shortcuts[text] ?: text
                    try { text = PluginManager.processText(text) } catch (_: Exception) {}
                    ic.commitText(text, 1)
                }
            }
        } catch (e: Exception) {
            Log.e("EAS-IME", "handleKey", e)
        }
    }

    fun commitText(text: String) {
        try {
            currentInputConnection?.commitText(text, 1)
        } catch (_: Exception) {}
    }
}
