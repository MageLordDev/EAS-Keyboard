package com.enderarcane.keyboard.ui

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.core.content.ContextCompat
import com.enderarcane.keyboard.R
import com.enderarcane.keyboard.ime.EASInputMethodService

/**
 * Custom keyboard view – Gboard-inspired layout.
 * Supports: letters, symbols, one-handed, calculator panel.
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
    }

    private var onKeyListener: ((Int, Boolean) -> Unit)? = null
    private var onActionListener: ((String) -> Unit)? = null
    private var isShifted = false
    private var isSymbols = false
    private var isOneHanded = false
    private var isCalcVisible = false

    private val keyBg = Color.parseColor("#2A2A2A")
    private val accent = Color.parseColor("#E10600")
    private val textColor = Color.parseColor("#F0F0F0")

    private val mainContainer = LinearLayout(context).apply {
        orientation = VERTICAL
        setBackgroundColor(Color.parseColor("#0D0D0D"))
        setPadding(6, 8, 6, 10)
    }

    private val calcPanel = createCalculatorPanel()
    private val rowsContainer = LinearLayout(context).apply { orientation = VERTICAL }

    init {
        orientation = VERTICAL
        addView(mainContainer, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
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
        // Simple visual: reduce width / align
        val lp = mainContainer.layoutParams as? LayoutParams
        if (enabled) {
            mainContainer.setPadding(80, 8, 8, 10) // left bias for right-hand one-handed
        } else {
            mainContainer.setPadding(6, 8, 6, 10)
        }
        requestLayout()
    }

    fun setCalculatorVisible(visible: Boolean) {
        isCalcVisible = visible
        calcPanel.visibility = if (visible) View.VISIBLE else View.GONE
    }

    fun showToast(msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    private fun rebuildRows(rows: List<List<KeyDef>>) {
        rowsContainer.removeAllViews()
        rows.forEach { row ->
            val rowLayout = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = 6
                }
            }
            row.forEach { key ->
                rowLayout.addView(createKeyButton(key))
            }
            rowsContainer.addView(rowLayout)
        }
    }

    private fun createKeyButton(key: KeyDef): View {
        val btn = TextView(context).apply {
            text = if (isShifted && key.label.length == 1 && key.label[0].isLetter()) {
                key.label.uppercase()
            } else key.label
            gravity = Gravity.CENTER
            setTextColor(textColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, if (key.wide) 15f else 17f)
            setPadding(0, 18, 0, 18)
            background = createKeyBackground()
            isClickable = true
            isFocusable = true

            setOnClickListener {
                animatePress()
                onKeyListener?.invoke(key.code, isShifted)
                if (key.code == KEYCODE_SHIFT) {
                    // already handled
                } else if (key.code !in listOf(KEYCODE_SYMBOLS, KEYCODE_ABC, KEYCODE_CALCULATOR, KEYCODE_VOICE, KEYCODE_ONE_HANDED)) {
                    // auto unshift after letter (Gboard style)
                    if (isShifted && key.code > 0) {
                        isShifted = false
                        if (!isSymbols) showLetters()
                    }
                }
            }
            setOnLongClickListener {
                // Future: long-press for variants / secondary characters
                true
            }
        }

        val weight = when {
            key.wide -> 2.2f
            key.code == KEYCODE_SPACE -> 4.5f
            else -> 1f
        }
        btn.layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, weight).apply {
            marginStart = 3
            marginEnd = 3
        }
        return btn
    }

    private fun createKeyBackground(): GradientDrawable {
        return GradientDrawable().apply {
            setColor(keyBg)
            cornerRadius = 12f
        }
    }

    private fun View.animatePress() {
        animate().scaleX(0.92f).scaleY(0.92f).setDuration(40).withEndAction {
            animate().scaleX(1f).scaleY(1f).setDuration(60).start()
        }.start()
    }

    // ---------- Layouts ----------

    data class KeyDef(val label: String, val code: Int, val wide: Boolean = false)

    private fun lettersLayout(): List<List<KeyDef>> = listOf(
        listOf("q","w","e","r","t","y","u","i","o","p").map { KeyDef(it, it[0].code) },
        listOf("a","s","d","f","g","h","j","k","l").map { KeyDef(it, it[0].code) },
        listOf(
            KeyDef("⇧", KEYCODE_SHIFT, true),
            KeyDef("z", 'z'.code), KeyDef("x", 'x'.code), KeyDef("c", 'c'.code),
            KeyDef("v", 'v'.code), KeyDef("b", 'b'.code), KeyDef("n", 'n'.code),
            KeyDef("m", 'm'.code),
            KeyDef("⌫", KEYCODE_DELETE, true)
        ),
        listOf(
            KeyDef("?123", KEYCODE_SYMBOLS, true),
            KeyDef("🎤", KEYCODE_VOICE),
            KeyDef(" ", KEYCODE_SPACE),
            KeyDef("🧮", KEYCODE_CALCULATOR),
            KeyDef("⏎", KEYCODE_ENTER, true)
        )
    )

    private fun symbolsLayout(): List<List<KeyDef>> = listOf(
        listOf("1","2","3","4","5","6","7","8","9","0").map { KeyDef(it, it[0].code) },
        listOf("@","#","₺","_","&","-","+","(",")","/").map { KeyDef(it, it[0].code) },
        listOf(
            KeyDef("=", '='.code), KeyDef("*", '*'.code), KeyDef("\"", '"'.code),
            KeyDef("'", '\''.code), KeyDef(":", ':'.code), KeyDef(";", ';'.code),
            KeyDef("!", '!'.code), KeyDef("?", '?'.code),
            KeyDef("⌫", KEYCODE_DELETE, true)
        ),
        listOf(
            KeyDef("ABC", KEYCODE_ABC, true),
            KeyDef(",", ','.code),
            KeyDef(" ", KEYCODE_SPACE),
            KeyDef(".", '.'.code),
            KeyDef("⏎", KEYCODE_ENTER, true)
        )
    )

    // ---------- Calculator Panel ----------

    private fun createCalculatorPanel(): LinearLayout {
        val panel = LinearLayout(context).apply {
            orientation = VERTICAL
            setBackgroundColor(Color.parseColor("#1A1A1A"))
            setPadding(12, 10, 12, 10)
            visibility = View.GONE
        }

        val display = TextView(context).apply {
            text = "0"
            setTextColor(textColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f)
            gravity = Gravity.END
            setPadding(8, 8, 8, 12)
            tag = "calc_display"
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

        fun updateDisplay() {
            display.text = current
        }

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
                            "% " , "%" -> current = (current.toDoubleOrNull()?.div(100) ?: 0.0).toString()
                            in listOf("÷","×","-","+") -> {
                                operand = current.toDoubleOrNull()
                                operator = label
                                current = "0"
                            }
                            "=" -> {
                                val b = current.toDoubleOrNull() ?: 0.0
                                val a = operand ?: 0.0
                                val result = when (operator) {
                                    "+" -> a + b
                                    "-" -> a - b
                                    "×" -> a * b
                                    "÷" -> if (b != 0.0) a / b else Double.NaN
                                    else -> b
                                }
                                current = if (result == result.toLong().toDouble()) result.toLong().toString()
                                          else String.format("%.6f", result).trimEnd('0').trimEnd('.')
                                operator = null
                                operand = null
                                // commit result to text field
                                (context as? EASInputMethodService)?.commitText(current)
                            }
                            else -> { // digit or .
                                current = if (current == "0" && label != ".") label else current + label
                            }
                        }
                        updateDisplay()
                    }
                }
                rowL.addView(b)
            }
            panel.addView(rowL)
        }
        return panel
    }
}
