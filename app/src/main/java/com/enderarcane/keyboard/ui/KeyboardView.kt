package com.enderarcane.keyboard.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.enderarcane.keyboard.ime.EASInputMethodService
import com.enderarcane.keyboard.util.Prefs

/**
 * EAS Keyboard – TR-Q, number row, key popup, emoji panel, private clipboard.
 */
class KeyboardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    companion object {
        const val KEYCODE_DELETE = -5
        const val KEYCODE_ENTER = -4
        const val KEYCODE_SPACE = 32
        const val KEYCODE_SHIFT = -1
        const val KEYCODE_SYMBOLS = -2
        const val KEYCODE_ABC = -3
        const val KEYCODE_CALCULATOR = -10
        const val KEYCODE_EMOJI = -14
        const val KEYCODE_CLIPBOARD = -16
        const val KEYCODE_SETTINGS = -17
        const val KEYCODE_COMMA = 44
        const val KEYCODE_PERIOD = 46
    }

    private var onKeyListener: ((Int, Boolean) -> Unit)? = null
    private var isShifted = false
    private var isSymbols = false
    private var isCalcVisible = false
    private var isEmojiVisible = false
    private var isClipVisible = false

    private val bgColor = Color.parseColor("#1F1F1F")
    private val keyBg = Color.parseColor("#3C3C3C")
    private val keySpecialBg = Color.parseColor("#2C2C2C")
    private val accent = Color.parseColor("#8AB4F8")
    private val textColor = Color.parseColor("#E8EAED")

    private val rootCol = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(bgColor)
        setPadding(3, 4, 3, 6)
    }

    private val toolbar = createToolbar()
    private val calcPanel = createCalculatorPanel()
    private val emojiPanel = createEmojiPanel()
    private val clipPanel = createClipboardPanel()
    private val rowsContainer = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }

    // Key popup (floating letter above key)
    private val popup = TextView(context).apply {
        setTextColor(Color.BLACK)
        setBackgroundColor(Color.WHITE)
        gravity = Gravity.CENTER
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f)
        setPadding(18, 12, 18, 12)
        visibility = View.GONE
        elevation = 12f
        background = GradientDrawable().apply {
            setColor(Color.WHITE)
            cornerRadius = 12f
            setStroke(2, Color.parseColor("#CCCCCC"))
        }
    }

    // Private clipboard (only this keyboard)
    private val privateClip = mutableListOf<String>()

    init {
        addView(rootCol, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        addView(popup, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
        rootCol.addView(toolbar)
        rootCol.addView(calcPanel)
        rootCol.addView(emojiPanel)
        rootCol.addView(clipPanel)
        rootCol.addView(rowsContainer)
        showLetters()
        calcPanel.visibility = View.GONE
        emojiPanel.visibility = View.GONE
        clipPanel.visibility = View.GONE
    }

    fun setOnKeyListener(listener: (Int, Boolean) -> Unit) {
        onKeyListener = listener
    }

    fun toggleShift() {
        isShifted = !isShifted
        if (!isSymbols) showLetters()
    }

    fun resetShift() {
        isShifted = false
        if (!isSymbols) showLetters()
    }

    fun showSymbols() {
        isSymbols = true
        hidePanels()
        rebuildRows(symbolsLayout())
    }

    fun showLetters() {
        isSymbols = false
        hidePanels()
        rebuildRows(lettersLayout())
    }

    fun setCalculatorVisible(visible: Boolean) {
        isCalcVisible = visible
        hidePanels()
        calcPanel.visibility = if (visible) View.VISIBLE else View.GONE
        rowsContainer.visibility = if (visible) View.GONE else View.VISIBLE
    }

    fun showToast(msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    private fun hidePanels() {
        calcPanel.visibility = View.GONE
        emojiPanel.visibility = View.GONE
        clipPanel.visibility = View.GONE
        rowsContainer.visibility = View.VISIBLE
        isCalcVisible = false
        isEmojiVisible = false
        isClipVisible = false
    }

    // ---------- Toolbar (drawn icons, no emoji) ----------
    private fun createToolbar(): LinearLayout {
        val bar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(6, 2, 6, 4)
            setBackgroundColor(bgColor)
        }
        fun toolBtn(label: String, code: Int): TextView {
            return TextView(context).apply {
                text = label
                gravity = Gravity.CENTER
                setTextColor(textColor)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                typeface = Typeface.DEFAULT_BOLD
                setPadding(12, 10, 12, 10)
                background = GradientDrawable().apply {
                    setColor(keySpecialBg)
                    cornerRadius = 8f
                }
                setOnClickListener {
                    when (code) {
                        KEYCODE_EMOJI -> toggleEmoji()
                        KEYCODE_CLIPBOARD -> toggleClipboard()
                        KEYCODE_CALCULATOR -> {
                            hidePanels()
                            isCalcVisible = !isCalcVisible
                            calcPanel.visibility = if (isCalcVisible) View.VISIBLE else View.GONE
                            rowsContainer.visibility = if (isCalcVisible) View.GONE else View.VISIBLE
                        }
                        KEYCODE_SETTINGS -> {
                            try {
                                val i = android.content.Intent(context, SettingsActivity::class.java)
                                i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(i)
                            } catch (e: Exception) {
                                showToast("Ayarlar açılamadı")
                            }
                        }
                        else -> onKeyListener?.invoke(code, false)
                    }
                }
            }
        }
        // Text labels instead of emoji icons
        bar.addView(toolBtn("Emoji", KEYCODE_EMOJI))
        bar.addView(space(6))
        bar.addView(toolBtn("Pano", KEYCODE_CLIPBOARD))
        bar.addView(space(6))
        bar.addView(toolBtn("Hesap", KEYCODE_CALCULATOR))
        val spacer = View(context)
        spacer.layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
        bar.addView(spacer)
        bar.addView(toolBtn("Ayarlar", KEYCODE_SETTINGS))
        return bar
    }

    private fun space(w: Int): View = View(context).apply {
        layoutParams = LinearLayout.LayoutParams(w, 1)
    }

    private fun toggleEmoji() {
        isEmojiVisible = !isEmojiVisible
        calcPanel.visibility = View.GONE
        clipPanel.visibility = View.GONE
        emojiPanel.visibility = if (isEmojiVisible) View.VISIBLE else View.GONE
        rowsContainer.visibility = if (isEmojiVisible) View.GONE else View.VISIBLE
    }

    private fun toggleClipboard() {
        isClipVisible = !isClipVisible
        calcPanel.visibility = View.GONE
        emojiPanel.visibility = View.GONE
        clipPanel.visibility = if (isClipVisible) View.VISIBLE else View.GONE
        rowsContainer.visibility = if (isClipVisible) View.GONE else View.VISIBLE
        refreshClipList()
    }

    // ---------- Private clipboard panel ----------
    private val clipList = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }

    private fun createClipboardPanel(): LinearLayout {
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            setPadding(10, 8, 10, 8)
            visibility = View.GONE
        }
        val title = TextView(context).apply {
            text = "Gizli Pano (sadece bu klavye)"
            setTextColor(accent)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setPadding(4, 0, 4, 8)
        }
        panel.addView(title)
        val scroll = ScrollView(context).apply {
            layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 280)
        }
        scroll.addView(clipList)
        panel.addView(scroll)
        val addBtn = TextView(context).apply {
            text = "+ Seçili metni kaydet"
            gravity = Gravity.CENTER
            setTextColor(textColor)
            setPadding(0, 12, 0, 12)
            background = GradientDrawable().apply { setColor(keyBg); cornerRadius = 8f }
            setOnClickListener {
                val ic = (context as? EASInputMethodService)?.currentInputConnection
                val selected = ic?.getSelectedText(0)?.toString()
                val before = ic?.getTextBeforeCursor(200, 0)?.toString()
                val text = when {
                    !selected.isNullOrBlank() -> selected
                    !before.isNullOrBlank() -> before.takeLast(80)
                    else -> null
                }
                if (text != null) {
                    privateClip.add(0, text)
                    if (privateClip.size > 30) privateClip.removeLast()
                    Prefs.savePrivateClip(privateClip)
                    refreshClipList()
                    showToast("Kaydedildi")
                } else showToast("Metin yok")
            }
        }
        panel.addView(addBtn)
        return panel
    }

    private fun refreshClipList() {
        clipList.removeAllViews()
        val items = Prefs.loadPrivateClip().ifEmpty { privateClip }
        if (items.isEmpty()) {
            clipList.addView(TextView(context).apply {
                text = "Pano boş – yazdığın metinleri buraya kaydedebilirsin.\nDiğer uygulamalar erişemez."
                setTextColor(Color.parseColor("#888888"))
                setPadding(8, 16, 8, 16)
            })
            return
        }
        items.forEach { item ->
            val row = TextView(context).apply {
                text = item.take(60) + if (item.length > 60) "…" else ""
                setTextColor(textColor)
                setPadding(12, 14, 12, 14)
                background = GradientDrawable().apply {
                    setColor(keyBg)
                    cornerRadius = 8f
                }
                setOnClickListener {
                    (context as? EASInputMethodService)?.commitText(item)
                    hidePanels()
                }
                setOnLongClickListener {
                    privateClip.remove(item)
                    Prefs.savePrivateClip(privateClip)
                    refreshClipList()
                    true
                }
            }
            val lp = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            lp.bottomMargin = 6
            clipList.addView(row, lp)
        }
    }

    // ---------- Emoji panel ----------
    private fun createEmojiPanel(): LinearLayout {
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            setPadding(6, 6, 6, 6)
            visibility = View.GONE
        }
        val emojis = listOf(
            "😀","😁","😂","🤣","😊","😍","😘","😜","🤔","😎",
            "😢","😭","😡","👍","👎","👏","🙏","🔥","❤️","💔",
            "✨","⭐","🎉","💯","✅","❌","👋","🤝","💪","👀",
            "😅","😆","😉","😋","😌","😴","🤗","🤭","🤫","🤐",
            "😷","🤒","🤕","🤢","🤮","🥵","🥶","🥴","😵","🤯"
        )
        emojis.chunked(10).forEach { rowE ->
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            rowE.forEach { e ->
                val b = TextView(context).apply {
                    text = e
                    gravity = Gravity.CENTER
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
                    setPadding(0, 10, 0, 10)
                    layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
                    setOnClickListener {
                        (context as? EASInputMethodService)?.commitText(e)
                    }
                }
                row.addView(b)
            }
            panel.addView(row)
        }
        val close = TextView(context).apply {
            text = "Kapat"
            gravity = Gravity.CENTER
            setTextColor(accent)
            setPadding(0, 10, 0, 6)
            setOnClickListener { hidePanels() }
        }
        panel.addView(close)
        return panel
    }

    // ---------- TR-Q layouts ----------
    private data class KeyDef(val label: String, val code: Int, val wide: Boolean = false, val special: Boolean = false)

    private fun numberRow() = listOf("1","2","3","4","5","6","7","8","9","0").map { KeyDef(it, it[0].code) }

    private fun lettersLayout(): List<List<KeyDef>> {
        // Turkish-Q: extra letters on bottom / accessible
        return listOf(
            numberRow(),
            listOf("q","w","e","r","t","y","u","ı","o","p","ğ","ü").map { KeyDef(it, it[0].code) },
            listOf("a","s","d","f","g","h","j","k","l","ş","i").map { KeyDef(it, it[0].code) },
            listOf(
                KeyDef("⇧", KEYCODE_SHIFT, wide = true, special = true),
                KeyDef("z", 'z'.code), KeyDef("x", 'x'.code), KeyDef("c", 'c'.code),
                KeyDef("v", 'v'.code), KeyDef("b", 'b'.code), KeyDef("n", 'n'.code),
                KeyDef("m", 'm'.code), KeyDef("ö", 'ö'.code), KeyDef("ç", 'ç'.code),
                KeyDef("⌫", KEYCODE_DELETE, wide = true, special = true)
            ),
            listOf(
                KeyDef("?123", KEYCODE_SYMBOLS, wide = true, special = true),
                KeyDef(",", KEYCODE_COMMA, special = true),
                KeyDef(" ", KEYCODE_SPACE),
                KeyDef(".", KEYCODE_PERIOD, special = true),
                KeyDef("⏎", KEYCODE_ENTER, wide = true, special = true)
            )
        )
    }

    private fun symbolsLayout(): List<List<KeyDef>> = listOf(
        numberRow(),
        listOf("@","#","₺","_","&","-","+","(",")","/").map { KeyDef(it, it[0].code) },
        listOf("=", "*", "\"", "'", ":", ";", "!", "?", "%", "€").map { KeyDef(it, it[0].code) },
        listOf(
            KeyDef("~", '~'.code), KeyDef("\\", '\\'.code), KeyDef("|", '|'.code),
            KeyDef("<", '<'.code), KeyDef(">", '>'.code), KeyDef("[", '['.code),
            KeyDef("]", ']'.code), KeyDef("{", '{'.code), KeyDef("}", '}'.code),
            KeyDef("⌫", KEYCODE_DELETE, wide = true, special = true)
        ),
        listOf(
            KeyDef("ABC", KEYCODE_ABC, wide = true, special = true),
            KeyDef(",", KEYCODE_COMMA, special = true),
            KeyDef(" ", KEYCODE_SPACE),
            KeyDef(".", KEYCODE_PERIOD, special = true),
            KeyDef("⏎", KEYCODE_ENTER, wide = true, special = true)
        )
    )

    private fun rebuildRows(rows: List<List<KeyDef>>) {
        rowsContainer.removeAllViews()
        rows.forEach { row ->
            val rowLayout = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = 4
                }
            }
            row.forEach { key -> rowLayout.addView(createKeyButton(key)) }
            rowsContainer.addView(rowLayout)
        }
    }

    private fun createKeyButton(key: KeyDef): View {
        val display = if (isShifted && key.label.length == 1 && key.label[0].isLetter())
            key.label.uppercase() else key.label

        val btn = TextView(context).apply {
            text = display
            gravity = Gravity.CENTER
            setTextColor(textColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, when {
                key.code == KEYCODE_SPACE -> 14f
                key.wide || key.label.length > 1 -> 13f
                else -> 17f
            })
            setPadding(0, 15, 0, 15)
            background = GradientDrawable().apply {
                setColor(if (key.special) keySpecialBg else keyBg)
                cornerRadius = 10f
            }
            isClickable = true
            isFocusable = true

            setOnTouchListener { v, ev ->
                when (ev.action) {
                    MotionEvent.ACTION_DOWN -> {
                        v.animate().scaleX(0.94f).scaleY(0.94f).setDuration(30).start()
                        if (key.code > 0 && key.label.length == 1) showPopup(v, display)
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(40).start()
                        hidePopup()
                        if (ev.action == MotionEvent.ACTION_UP) {
                            onKeyListener?.invoke(key.code, isShifted)
                            if (key.code > 0 && isShifted && !isSymbols) {
                                isShifted = false
                                showLetters()
                            }
                        }
                    }
                }
                true
            }
        }
        val weight = when {
            key.code == KEYCODE_SPACE -> 4.5f
            key.wide -> 1.55f
            else -> 1f
        }
        btn.layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, weight).apply {
            marginStart = 2; marginEnd = 2
        }
        return btn
    }

    private fun showPopup(anchor: View, text: String) {
        popup.text = text
        popup.visibility = View.VISIBLE
        popup.measure(0, 0)
        val loc = IntArray(2)
        anchor.getLocationInWindow(loc)
        val rootLoc = IntArray(2)
        getLocationInWindow(rootLoc)
        val x = loc[0] - rootLoc[0] + (anchor.width - popup.measuredWidth) / 2
        val y = loc[1] - rootLoc[1] - popup.measuredHeight - 8
        popup.x = x.toFloat().coerceAtLeast(0f)
        popup.y = y.toFloat().coerceAtLeast(0f)
    }

    private fun hidePopup() {
        popup.visibility = View.GONE
    }

    // ---------- Calculator ----------
    private fun createCalculatorPanel(): LinearLayout {
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            setPadding(10, 8, 10, 8)
            visibility = View.GONE
        }
        val display = TextView(context).apply {
            text = "0"
            setTextColor(textColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f)
            gravity = Gravity.END
            setPadding(8, 8, 8, 10)
        }
        panel.addView(display)
        val buttons = listOf(
            listOf("C", "⌫", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("±", "0", ".", "=")
        )
        var current = "0"
        var operator: String? = null
        var operand: Double? = null
        fun update() { display.text = current }
        buttons.forEach { row ->
            val rowL = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply { bottomMargin = 4 }
            }
            row.forEach { label ->
                val b = TextView(context).apply {
                    text = label
                    gravity = Gravity.CENTER
                    setTextColor(if (label in listOf("÷","×","-","+","=")) accent else textColor)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
                    setPadding(0, 14, 0, 14)
                    background = GradientDrawable().apply { setColor(keyBg); cornerRadius = 10f }
                    layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f).apply {
                        marginStart = 3; marginEnd = 3
                    }
                    setOnClickListener {
                        when (label) {
                            "C" -> { current = "0"; operator = null; operand = null }
                            "⌫" -> current = if (current.length > 1) current.dropLast(1) else "0"
                            "±" -> current = if (current.startsWith("-")) current.drop(1) else "-$current"
                            "%" -> current = (current.toDoubleOrNull()?.div(100) ?: 0.0).toString()
                            in listOf("÷","×","-","+") -> {
                                operand = current.toDoubleOrNull(); operator = label; current = "0"
                            }
                            "=" -> {
                                val bVal = current.toDoubleOrNull() ?: 0.0
                                val a = operand ?: 0.0
                                val result = when (operator) {
                                    "+" -> a + bVal; "-" -> a - bVal; "×" -> a * bVal
                                    "÷" -> if (bVal != 0.0) a / bVal else Double.NaN
                                    else -> bVal
                                }
                                current = if (result == result.toLong().toDouble()) result.toLong().toString()
                                          else String.format("%.6f", result).trimEnd('0').trimEnd('.')
                                operator = null; operand = null
                                (context as? EASInputMethodService)?.commitText(current)
                            }
                            else -> current = if (current == "0" && label != ".") label else current + label
                        }
                        update()
                    }
                }
                rowL.addView(b)
            }
            panel.addView(rowL)
        }
        return panel
    }
}
