package com.rustam.prototip

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Sky Keyboard: local-only Android input method.
 * It never reads surrounding text, stores typed content, or sends keystrokes over the network.
 */
class SkyKeyboardService : InputMethodService() {
    private var shifted = false
    private var symbols = false
    private val ink = Color.rgb(35, 48, 57)
    private val skyBlue = Color.rgb(133, 190, 207)
    private val keyFace = Color.rgb(247, 250, 250)

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(9), dp(8), dp(10))
            background = rounded(Color.rgb(218, 234, 238), 22)
        }

        val brand = TextView(this).apply {
            text = "SKY  •  keyboard"
            textSize = 11f
            letterSpacing = .16f
            setTextColor(Color.rgb(75, 111, 124))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(7))
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        root.addView(brand, LinearLayout.LayoutParams(-1, dp(24)))

        val rows = if (symbols) listOf(
            listOf("1","2","3","4","5","6","7","8","9","0"),
            listOf("@","#","$","%","&","-","+","(",")","/"),
            listOf("=","*","\"","' ",":",";","!","?"),
            listOf("?123","☺","space","⌫","↵")
        ) else listOf(
            listOf("q","w","e","r","t","y","u","i","o","p"),
            listOf("a","s","d","f","g","h","j","k","l"),
            listOf("⇧","z","x","c","v","b","n","m","⌫"),
            listOf("?123","☺","space",".","↵")
        )

        rows.forEachIndexed { index, labels ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            labels.forEach { label ->
                val button = Button(this).apply {
                    text = when (label) {
                        "space" -> "Русский / English"
                        else -> if (!symbols && shifted && label.length == 1) label.uppercase() else label
                    }
                    textSize = when (label) { "space" -> 11f; "↵" -> 17f; else -> 16f }
                    isAllCaps = false
                    setTextColor(if (label == "↵") Color.WHITE else ink)
                    background = rounded(if (label == "↵") skyBlue else keyFace, 10)
                    stateListAnimator = null
                    minWidth = 0
                    minimumWidth = 0
                    minHeight = 0
                    minimumHeight = 0
                    setPadding(0, 0, 0, 0)
                    typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                    setOnClickListener { handleKey(label) }
                }
                val weight = when (label) {
                    "space" -> 4.2f
                    "⇧", "⌫", "?123", "↵", "☺" -> 1.35f
                    else -> 1f
                }
                val params = LinearLayout.LayoutParams(0, dp(43), weight).apply {
                    setMargins(dp(2), dp(3), dp(2), dp(3))
                }
                row.addView(button, params)
            }
            root.addView(row, LinearLayout.LayoutParams(-1, dp(49)))
        }
        return root
    }

    private fun handleKey(key: String) {
        val ic: InputConnection = currentInputConnection ?: return
        when (key) {
            "⌫" -> ic.deleteSurroundingText(1, 0)
            "↵" -> ic.commitText("\n", 1)
            "space" -> ic.commitText(" ", 1)
            "⇧" -> { shifted = !shifted; setInputView(onCreateInputView()) }
            "?123" -> { symbols = !symbols; setInputView(onCreateInputView()) }
            "☺" -> requestShowSelf(0)
            else -> {
                val value = if (shifted) key.uppercase() else key
                ic.commitText(value, 1)
                if (shifted) { shifted = false; setInputView(onCreateInputView()) }
            }
        }
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}