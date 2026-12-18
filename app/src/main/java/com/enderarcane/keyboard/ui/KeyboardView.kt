package com.enderarcane.keyboard.ui

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.enderarcane.keyboard.ime.EASInputMethodService

/**
 * Simple, crash-resistant TR-Q keyboard.
 * Always shows something – never blank.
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
        const val KEYCODE_EMOJI = -14
        const val KEYCODE_CLIPBOARD = -16
        const val KEYCODE_SETTINGS = -17
        const val KEYCODE_COMMA = 44
        const val KEYCODE_PERIOD = 46
    }

    private var onKeyListener: ((Int, Boolean) -> Unit)? = null
    private var isShifted = false
    private var isSymbols = false

    private val bg = Color.parseColor("#1F1F1F")
    private val keyBg = Color.parseColor("#3C3C3C")
    private val keySp = Color.parseColor("#2C2C2C")
    private val accent = Color.parseColor("#8AB4F8")
    private val txt = Color.parseColor("#E8EAED")

    private val rowsBox = LinearLayout(context).apply { orientation = VERTICAL }

    init {
        try {
            orientation = VERTICAL
            setBackgroundColor(bg)
            setPadding(4, 6, 4, 10)
            minimumHeight = dp(220)

            // Toolbar
            addView(makeToolbar())
            addView(rowsBox)
            showLetters()
        } catch (e: Exception) {
            // Absolute fallback so screen is never blank
            removeAllViews()
            orientation = VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(24, 40, 24, 40)
            addView(TextView(context).apply {
                text = "EAS Keyboard hata:\n${e.message}\n\nAyarlardan tekrar seç."
                setTextColor(Color.WHITE)
                textSize = 14f
            })
        }
    }

    fun setOnKeyListener(l: (Int, Boolean) -> Unit) { onKeyListener = l }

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
        rebuild(symbols())
    }

    fun showLetters() {
        isSymbols = false
        rebuild(letters())
    }

    fun setCalculatorVisible(v: Boolean) {
        // simple: just toast for now, full panel later
        Toast.makeText(context, if (v) "Hesap: rakamlarla yaz, = için uzun bas (yakında panel)" else "", Toast.LENGTH_SHORT).show()
    }

    fun showToast(msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density).toInt()

    private fun makeToolbar(): LinearLayout {
        val bar = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(6, 4, 6, 6)
        }
        fun btn(label: String, action: () -> Unit): TextView {
            return TextView(context).apply {
                text = label
                gravity = Gravity.CENTER
                setTextColor(txt)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                setPadding(dp(10), dp(8), dp(10), dp(8))
                background = GradientDrawable().apply {
                    setColor(keySp)
                    cornerRadius = dp(8).toFloat()
                }
                setOnClickListener { action() }
            }
        }
        bar.addView(btn("Emoji") {
            (context as? EASInputMethodService)?.commitText("😊")
        })
        bar.addView(gap())
        bar.addView(btn("Pano") {
            Toast.makeText(context, "Gizli pano: yazdığın metin otomatik saklanır (yakında)", Toast.LENGTH_SHORT).show()
        })
        bar.addView(gap())
        bar.addView(btn("Hesap") {
            Toast.makeText(context, "Hesap makinesi paneli sonraki sürümde", Toast.LENGTH_SHORT).show()
        })
        val spacer = View(context)
        spacer.layoutParams = LayoutParams(0, 1, 1f)
        bar.addView(spacer)
        bar.addView(btn("Ayarlar") {
            try {
                val i = Intent(context, SettingsActivity::class.java)
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(i)
            } catch (e: Exception) {
                Toast.makeText(context, "Ayarlar açılamadı", Toast.LENGTH_SHORT).show()
            }
        })
        return bar
    }

    private fun gap(): View = View(context).apply {
        layoutParams = LayoutParams(dp(6), 1)
    }

    private data class K(val label: String, val code: Int, val wide: Boolean = false, val special: Boolean = false)

    private fun letters(): List<List<K>> = listOf(
        listOf("1","2","3","4","5","6","7","8","9","0").map { K(it, it[0].code) },
        listOf("q","w","e","r","t","y","u","ı","o","p","ğ","ü").map { K(it, it[0].code) },
        listOf("a","s","d","f","g","h","j","k","l","ş","i").map { K(it, it[0].code) },
        listOf(
            K("⇧", KEYCODE_SHIFT, wide = true, special = true),
            K("z", 'z'.code), K("x", 'x'.code), K("c", 'c'.code),
            K("v", 'v'.code), K("b", 'b'.code), K("n", 'n'.code),
            K("m", 'm'.code), K("ö", 'ö'.code), K("ç", 'ç'.code),
            K("⌫", KEYCODE_DELETE, wide = true, special = true)
        ),
        listOf(
            K("?123", KEYCODE_SYMBOLS, wide = true, special = true),
            K(",", KEYCODE_COMMA, special = true),
            K(" ", KEYCODE_SPACE),
            K(".", KEYCODE_PERIOD, special = true),
            K("⏎", KEYCODE_ENTER, wide = true, special = true)
        )
    )

    private fun symbols(): List<List<K>> = listOf(
        listOf("1","2","3","4","5","6","7","8","9","0").map { K(it, it[0].code) },
        listOf("@","#","₺","_","&","-","+","(",")","/").map { K(it, it[0].code) },
        listOf("=","*","\"","'",":",";","!","?","%","€").map { K(it, it[0].code) },
        listOf(
            K("~", '~'.code), K("\\", '\\'.code), K("|", '|'.code),
            K("<", '<'.code), K(">", '>'.code), K("[", '['.code),
            K("]", ']'.code), K("{", '{'.code), K("}", '}'.code),
            K("⌫", KEYCODE_DELETE, wide = true, special = true)
        ),
        listOf(
            K("ABC", KEYCODE_ABC, wide = true, special = true),
            K(",", KEYCODE_COMMA, special = true),
            K(" ", KEYCODE_SPACE),
            K(".", KEYCODE_PERIOD, special = true),
            K("⏎", KEYCODE_ENTER, wide = true, special = true)
        )
    )

    private fun rebuild(rows: List<List<K>>) {
        rowsBox.removeAllViews()
        rows.forEach { row ->
            val rl = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = dp(4)
                }
            }
            row.forEach { k -> rl.addView(keyBtn(k)) }
            rowsBox.addView(rl)
        }
    }

    private fun keyBtn(k: K): TextView {
        val label = if (isShifted && k.label.length == 1 && k.label[0].isLetter())
            k.label.uppercase() else k.label
        return TextView(context).apply {
            text = label
            gravity = Gravity.CENTER
            setTextColor(txt)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, when {
                k.code == KEYCODE_SPACE -> 13f
                k.wide || k.label.length > 1 -> 12f
                else -> 16f
            })
            setPadding(0, dp(14), 0, dp(14))
            background = GradientDrawable().apply {
                setColor(if (k.special) keySp else keyBg)
                cornerRadius = dp(9).toFloat()
            }
            isClickable = true
            setOnClickListener {
                animate().scaleX(0.94f).scaleY(0.94f).setDuration(30).withEndAction {
                    animate().scaleX(1f).scaleY(1f).setDuration(40).start()
                }.start()
                onKeyListener?.invoke(k.code, isShifted)
                if (k.code > 0 && isShifted && !isSymbols) {
                    isShifted = false
                    showLetters()
                }
            }
            val w = when {
                k.code == KEYCODE_SPACE -> 4.5f
                k.wide -> 1.5f
                else -> 1f
            }
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, w).apply {
                marginStart = dp(2); marginEnd = dp(2)
            }
        }
    }
}
