package com.enderarcane.keyboard.ime

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import com.enderarcane.keyboard.plugins.PluginManager
import com.enderarcane.keyboard.ui.KeyboardView
import com.enderarcane.keyboard.util.Prefs

class EASInputMethodService : InputMethodService() {

    private var keyboardView: KeyboardView? = null

    override fun onCreate() {
        super.onCreate()
        Prefs.init(this)
        PluginManager.init(this)
    }

    override fun onCreateInputView(): View {
        keyboardView = KeyboardView(this).also {
            it.setOnKeyListener { keyCode, isShift -> handleKey(keyCode, isShift) }
        }
        return keyboardView!!
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        keyboardView?.resetShift()
    }

    private fun handleKey(code: Int, isShift: Boolean) {
        val ic: InputConnection = currentInputConnection ?: return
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
                var text = applyShortcut(char.toString())
                text = PluginManager.processText(text)
                ic.commitText(text, 1)
            }
        }
    }

    private fun applyShortcut(input: String): String {
        return Prefs.getShortcuts()[input] ?: input
    }

    fun commitText(text: String) {
        currentInputConnection?.commitText(text, 1)
    }
}
