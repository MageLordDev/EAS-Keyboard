package com.enderarcane.keyboard.ui

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.enderarcane.keyboard.R
import com.enderarcane.keyboard.util.Prefs

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Prefs.init(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 48)
            setBackgroundColor(0xFF0D0D0D.toInt())
        }

        val title = TextView(this).apply {
            text = "EAS Keyboard"
            setTextColor(0xFFE10600.toInt())
            textSize = 26f
            setPadding(0, 0, 0, 24)
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "Gboard tarzı özellikler · Hesap makinesi · Plugin desteği\nEnderArcane Studio"
            setTextColor(0xFFAAAAAA.toInt())
            textSize = 14f
            setPadding(0, 0, 0, 40)
        }
        root.addView(subtitle)

        fun addButton(text: String, action: () -> Unit) {
            val btn = Button(this).apply {
                this.text = text
                setOnClickListener { action() }
                setBackgroundColor(0xFF2A2A2A.toInt())
                setTextColor(0xFFF0F0F0.toInt())
            }
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
            root.addView(btn, lp)
        }

        addButton("1. Klavyeyi Etkinleştir") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
        addButton("2. Klavye Seç") {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }
        addButton("Tek El Modu: ${if (Prefs.isOneHanded) "Açık" else "Kapalı"}") {
            Prefs.isOneHanded = !Prefs.isOneHanded
            Toast.makeText(this, "Tek el: ${if (Prefs.isOneHanded) "Açık" else "Kapalı"}", Toast.LENGTH_SHORT).show()
            recreate()
        }
        addButton("Kısayollar / Kısaltmalar") {
            Toast.makeText(this, "Kısayol editörü yakında (brb → birazdan dönerim vb.)", Toast.LENGTH_LONG).show()
        }
        addButton("Eklentiler (Java / Python)") {
            Toast.makeText(this, "Plugin API v0.1 hazırlanıyor…", Toast.LENGTH_SHORT).show()
        }
        addButton("Tema: Koyu (Siyah-Kırmızı)") {
            Toast.makeText(this, "Şu an koyu tema aktif. Açık tema + özelleştirme gelecek.", Toast.LENGTH_SHORT).show()
        }

        setContentView(root)
    }
}
