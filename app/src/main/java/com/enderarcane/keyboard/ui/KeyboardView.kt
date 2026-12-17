package com.enderarcane.keyboard.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.*
import com.enderarcane.keyboard.ime.EASInputMethodService

/**
 * Gboard-style keyboard:
 * - Always-visible number row
 * - Top toolbar (emoji / theme / one-hand / calc)
 * - Rounded keys, Turkish support
 * - Globe cycles language label (TR ↔ EN)
 * - Calculator panel
 */
class KeyboardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    companion object {
        const val KEYCODE_DELETE = -5
        const val KEYCODE_ENTER = -4
        const val KEYCODE_SPACE = 32
        const val KEYCODE_SHIFT = -1
        const val KEYCODE_SYMBOLS = -2
        const val KEYCODE_ABC = -3
        const val KEYCODE_CALCULATOR = -10
        const val KEYCODE_VOICE = -11
        const val KEYCODE_ONE_HANDED = -12
        const val KEYCODE_GLOBE = -13
        const val KEYCODE_EMOJI = -14
        const val KEYCODE_THEME = -15
        const val KEYCODE_COMMA = 44
        const val KEYCODE_PERIOD = 46
    }

    private var onKeyListener: ((Int, Boolean) -> Unit)? = null
    private var onActionListener: ((String) -> Unit)? = null
    private var isShifted = false
    private var isSymbols = false
    private var isOneHanded = false
    private var isCalcVisible = false
    private var langTr = true   // true = TR, false = EN label

    // Theme colors (dark default, Gboard-like)
    private var bgColor = Color.parseColor("#1F1F1F")
    private var keyBg = Color.parseColor("#3C3C3C")
    private var keySpecialBg = Color.parseColor("#2A2A2A")
    private var accent = Color.parseColor("#8AB4F8")   // Gboard blue-ish, or keep red
    private var textColor = Color.parseColor("#E8EAED")
    private var toolbarBg = Color.parseColor("#1F1F1F")

    private val mainContainer = LinearLayout(context).apply {
        orientation = VERTICAL
        setBackgroundColor(bgColor)
        setPadding(4, 6, 4, 8)
    }

    private val toolbar = createToolbar()
    private val calcPanel = createCalculatorPanel()
    private val rowsContainer = LinearLayout(context).apply { orientation = VERTICAL }

    init {
        orientation = VERTICAL
        addView(mainContainer, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        mainContainer.addView(toolbar)
        mainContainer.addView(calcPanel)
        mainContainer.addView(rowsContainer)
        showLetters()
        calcPanel.visibility = View.GONE
    }

    fun setOnKeyListener(listener: (Int, Boolean) -> Unit) {
        onKeyListener = listener
    }

    fun setOnActionListener(listener: (String) -> Unit) {
        onActionListener = listener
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
        rebuildRows(symbolsLayout())
    }

    fun showLetters() {
        isSymbols = false
        rebuildRows(lettersLayout())
    }

    fun setOneHanded(enabled: Boolean) {
        isOneHanded = enabled
        if (enabled) {
            mainContainer.setPadding(72, 6, 8, 8)
        } else {
            mainContainer.setPadding(4, 6, 4, 8)
        }
        requestLayout()
    }

    fun setCalculatorVisible(visible: Boolean) {
        isCalcVisible = visible
        calcPanel.visibility = if (visible) View.VISIBLE else View.GONE
        toolbar.visibility = if (visible) View.GONE else View.VISIBLE
    }

    fun applyTheme(dark: Boolean) {
        if (dark) {
            bgColor = Color.parseColor("#1F1F1F")
            keyBg = Color.parseColor("#3C3C3C")
            keySpecialBg = Color.parseColor("#2A2A2A")
            textColor = Color.parseColor("#E8EAED")
            accent = Color.parseColor("#8AB4F8")
        } else {
            bgColor = Color.parseColor("#E8EAED")
            keyBg = Color.parseColor("#FFFFFF")
            keySpecialBg = Color.parseColor("#D2D4D7")
            textColor = Color.parseColor("#202124")
            accent = Color.parseColor("#1A73E8")
        }
        mainContainer.setBackgroundColor(bgColor)
        toolbar.setBackgroundColor(bgColor)
        if (!isSymbols) showLetters() else showSymbols()
        // rebuild toolbar colors simply by recreating would be heavy; skip for now
    }

    // ---------- Toolbar (Gboard style top icons) ----------
    private fun createToolbar(): LinearLayout {
        val bar = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(8, 4, 8, 6)
            setBackgroundColor(toolbarBg)
        }
        fun iconBtn(label: String, code: Int): TextView {
            return TextView(context).apply {
                text = label
                gravity = Gravity.CENTER
                setTextColor(textColor)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                setPadding(14, 10, 14, 10)
                setOnClickListener { onKeyListener?.invoke(code, false) }
            }
        }
        bar.addView(iconBtn("😊", KEYCODE_EMOJI))
        bar.addView(iconBtn("📋", -20)) // clipboard placeholder
        bar.addView(iconBtn("🎨", KEYCODE_THEME))
        bar.addView(iconBtn("🖐", KEYCODE_ONE_HANDED))
        bar.addView(iconBtn("🧮", KEYCODE_CALCULATOR))
        val spacer = View(context)
        spacer.layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
        bar.addView(spacer)
        bar.addView(iconBtn("🎤", KEYCODE_VOICE))
        return bar
    }

    // ---------- Layouts ----------
    private data class KeyDef(val label: String, val code: Int, val wide: Boolean = false, val special: Boolean = false)

    private fun numberRow(): List<KeyDef> =
        listOf("1","2","3","4","5","6","7","8","9","0").map { KeyDef(it, it[0].code) }

    private fun lettersLayout(): List<List<KeyDef>> {
        val shiftLabel = if (isShifted) "⇧" else "⇧"
        return listOf(
            numberRow(),
            listOf("q","w","e","r","t","y","u","i","o","p").map { KeyDef(it, it[0].code) },
            listOf("a","s","d","f","g","h","j","k","l").map { KeyDef(it, it[0].code) },
            listOf(
                KeyDef(shiftLabel, KEYCODE_SHIFT, wide = true, special = true),
                KeyDef("z", 'z'.code), KeyDef("x", 'x'.code), KeyDef("c", 'c'.code),
                KeyDef("v", 'v'.code), KeyDef("b", 'b'.code), KeyDef("n", 'n'.code),
                KeyDef("m", 'm'.code),
                KeyDef("⌫", KEYCODE_DELETE, wide = true, special = true)
            ),
            listOf(
                KeyDef("?123", KEYCODE_SYMBOLS, wide = true, special = true),
                KeyDef(",", KEYCODE_COMMA, special = true),
                KeyDef("🌐", KEYCODE_GLOBE, special = true),
                KeyDef(if (langTr) "TR" else "EN", KEYCODE_GLOBE, special = true),
                KeyDef(" ", KEYCODE_SPACE),
                KeyDef(".", KEYCODE_PERIOD, special = true),
                KeyDef("⏎", KEYCODE_ENTER, wide = true, special = true)
            )
        )
    }

    private fun symbolsLayout(): List<List<KeyDef>> = listOf(
        numberRow(),
        listOf("1","2","3","4","5","6","7","8","9","0").map { KeyDef(it, it[0].code) }, // keep numbers
        listOf("@","#","₺","_","&","-","+","(",")","/").map { KeyDef(it, it[0].code) },
        listOf(
            KeyDef("=", '='.code), KeyDef("*", '*'.code), KeyDef("\"", '"'.code),
            KeyDef("'", '\''.code), KeyDef(":", ':'.code), KeyDef(";", ';'.code),
            KeyDef("!", '!'.code), KeyDef("?", '?'.code),
            KeyDef("⌫", KEYCODE_DELETE, wide = true, special = true)
        ),
        listOf(
            KeyDef("ABC", KEYCODE_ABC, wide = true, special = true),
            KeyDef(",", KEYCODE_COMMA, special = true),
            KeyDef("🌐", KEYCODE_GLOBE, special = true),
            KeyDef(" ", KEYCODE_SPACE),
            KeyDef(".", KEYCODE_PERIOD, special = true),
            KeyDef("⏎", KEYCODE_ENTER, wide = true, special = true)
        )
    )

    private fun rebuildRows(rows: List<List<KeyDef>>) {
        rowsContainer.removeAllViews()
        rows.forEach { row ->
            val rowLayout = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = 5
                }
            }
            row.forEach { key ->
                rowLayout.addView(createKeyButton(key))
            }
            rowsContainer.addView(rowLayout)
        }
    }

    private fun createKeyButton(key: KeyDef): View {
        val display = when {
            isShifted && key.label.length == 1 && key.label[0].isLetter() -> key.label.uppercase()
            else -> key.label
        }
        val btn = TextView(context).apply {
            text = display
            gravity = Gravity.CENTER
            setTextColor(textColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, when {
                key.label == " " -> 14f
                key.wide -> 15f
                key.label.length > 1 -> 13f
                else -> 18f
            })
            typeface = Typeface.DEFAULT
            setPadding(0, 16, 0, 16)
            background = createKeyBackground(key.special)
            isClickable = true
            isFocusable = true

            setOnClickListener {
                animatePress()
                when (key.code) {
                    KEYCODE_GLOBE -> {
                        langTr = !langTr
                        if (!isSymbols) showLetters()
                        Toast.makeText(context, if (langTr) "TR" else "EN", Toast.LENGTH_SHORT).show()
                    }
                    KEYCODE_THEME -> {
                        // toggle simple theme
                        val isDark = bgColor == Color.parseColor("#1F1F1F")
                        applyTheme(!isDark)
                        Toast.makeText(context, if (isDark) "Açık tema" else "Koyu tema", Toast.LENGTH_SHORT).show()
                    }
                    else -> onKeyListener?.invoke(key.code, isShifted)
                }
                if (key.code == KEYCODE_SHIFT) {
                    // handled outside
                } else if (key.code > 0 && isShifted && !isSymbols) {
                    isShifted = false
                    showLetters()
                }
            }
            setOnLongClickListener {
                // Long press for Turkish chars on base letters
                val longMap = mapOf(
                    'c' to "ç", 'g' to "ğ", 'i' to "ı", 'o' to "ö",
                    's' to "ş", 'u' to "ü", 'C' to "Ç", 'G' to "Ğ",
                    'I' to "İ", 'O' to "Ö", 'S' to "Ş", 'U' to "Ü"
                )
                val ch = key.label.firstOrNull()
                if (ch != null && longMap.containsKey(ch)) {
                    val alt = longMap[ch]!!
                    onKeyListener?.invoke(alt[0].code, false)
                    true
                } else false
            }
        }

        val weight = when {
            key.code == KEYCODE_SPACE -> 4.8f
            key.wide -> 1.6f
            else -> 1f
        }
        btn.layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, weight).apply {
            marginStart = 2
            marginEnd = 2
        }
        return btn
    }

    private fun createKeyBackground(special: Boolean = false): GradientDrawable {
        return GradientDrawable().apply {
            setColor(if (special) keySpecialBg else keyBg)
            cornerRadius = 10f
        }
    }

    private fun View.animatePress() {
        animate().scaleX(0.94f).scaleY(0.94f).setDuration(35).withEndAction {
            animate().scaleX(1f).scaleY(1f).setDuration(50).start()
        }.start()
    }

    fun showToast(msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    // ---------- Calculator (same as before, cleaned) ----------
    private fun createCalculatorPanel(): LinearLayout {
        val panel = LinearLayout(context).apply {
            orientation = VERTICAL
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
                orientation = HORIZONTAL
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = 4
                }
            }
            row.forEach { label ->
                val b = TextView(context).apply {
                    text = label
                    gravity = Gravity.CENTER
                    setTextColor(if (label in listOf("÷","×","-","+","=")) accent else textColor)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
                    setPadding(0, 14, 0, 14)
                    background = createKeyBackground()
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
                                operand = current.toDoubleOrNull()
                                operator = label
                                current = "0"
                            }
                            "=" -> {
                                val bVal = current.toDoubleOrNull() ?: 0.0
                                val a = operand ?: 0.0
                                val result = when (operator) {
                                    "+" -> a + bVal
                                    "-" -> a - bVal
                                    "×" -> a * bVal
                                    "÷" -> if (bVal != 0.0) a / bVal else Double.NaN
                                    else -> bVal
                                }
                                current = if (result == result.toLong().toDouble()) result.toLong().toString()
                                          else String.format("%.6f", result).trimEnd('0').trimEnd('.')
                                operator = null
                                operand = null
                                (context as? EASInputMethodService)?.commitText(current)
                            }
                            else -> {
                                current = if (current == "0" && label != ".") label else current + label
                            }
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
