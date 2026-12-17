package com.enderarcane.keyboard.ime

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import com.enderarcane.keyboard.ui.KeyboardView
import com.enderarcane.keyboard.util.Prefs
import com.enderarcane.keyboard.plugins.PluginManager

/**
 * Core Input Method Service.
 * Features: QWERTY, one-handed, calculator panel, voice, shortcuts, plugins.
 */
class EASInputMethodService : InputMethodService() {

    private var keyboardView: KeyboardView? = null
    private var isOneHanded = false
    private var isCalculatorVisible = false

    override fun onCreate() {
        super.onCreate()
        Prefs.init(this)
        PluginManager.init(this)
    }

    override fun onCreateInputView(): View {
        keyboardView = KeyboardView(this).also {
            it.setOnKeyListener { keyCode, isShift -> handleKey(keyCode, isShift) }
            it.setOnActionListener { action -> handleAction(action) }
        }
        applyOneHanded(Prefs.isOneHanded)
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
            KeyboardView.KEYCODE_CALCULATOR -> toggleCalculator()
            KeyboardView.KEYCODE_VOICE -> startVoiceInput()
            KeyboardView.KEYCODE_ONE_HANDED -> toggleOneHanded()
            KeyboardView.KEYCODE_GLOBE -> { /* handled in view */ }
            KeyboardView.KEYCODE_THEME -> { /* handled in view */ }
            KeyboardView.KEYCODE_EMOJI -> {
                // simple emoji insert for now
                currentInputConnection?.commitText("😊", 1)
            }
            else -> {
                var char = code.toChar()
                if (isShift && char.isLetter()) char = char.uppercaseChar()
                // Apply shortcuts then plugins
                var text = applyShortcut(char.toString())
                text = PluginManager.processText(text)
                ic.commitText(text, 1)
            }
        }
    }

    private fun handleAction(action: String) {
        when (action) {
            "calc_result" -> { /* handled inside view */ }
        }
    }

    private fun applyShortcut(input: String): String {
        // Simple abbreviation system (expand later with user dictionary)
        val shortcuts = Prefs.getShortcuts()
        return shortcuts[input] ?: input
    }

    private fun toggleCalculator() {
        isCalculatorVisible = !isCalculatorVisible
        keyboardView?.setCalculatorVisible(isCalculatorVisible)
    }

    private fun toggleOneHanded() {
        isOneHanded = !isOneHanded
        Prefs.isOneHanded = isOneHanded
        applyOneHanded(isOneHanded)
    }

    private fun applyOneHanded(enabled: Boolean) {
        keyboardView?.setOneHanded(enabled)
    }

    private fun startVoiceInput() {
        // Placeholder – uses system SpeechRecognizer in full version
        keyboardView?.showToast("Sesli yazma yakında…")
    }

    fun commitText(text: String) {
        currentInputConnection?.commitText(text, 1)
    }
}
