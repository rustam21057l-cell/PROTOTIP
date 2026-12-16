package com.rustam.prototip

import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioFormat
import android.media.AudioTrack
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.PI
import kotlin.math.sin

/**
 * Local-only Sky Keyboard input method.
 * It does not inspect surrounding text or transmit keystrokes.
 */
class SkyKeyboardService : InputMethodService() {
    private var shifted = false
    private var symbols = false
    private var russian = true
    private var chirpLevel = 2 // 0 = off, 1 = quiet, 2 = normal
    private var panelColor = Color.rgb(218, 234, 238)
    private var ink = Color.rgb(35, 48, 57)
    private var skyBlue = Color.rgb(133, 190, 207)
    private var keyFace = Color.rgb(247, 250, 250)
    private var chirpStartHz = 2850.0
    private var chirpPeakHz = 3500.0
    private var chirpDurationMs = 105
    private val remoteConfigUrl = "https://raw.githubusercontent.com/rustam21057l-cell/PROTOTIP/main/sky-keyboard/remote-config.json"

    override fun onCreate() {
        super.onCreate()
        chirpLevel = getSharedPreferences("sky_keyboard", MODE_PRIVATE).getInt("chirp_level", 2)
        fetchRemoteConfig()
    }

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(9))
            background = rounded(panelColor, 22)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "🦜  SKY KEYBOARD"
            textSize = 11f
            letterSpacing = .12f
            setTextColor(Color.rgb(75, 111, 124))
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(brand, LinearLayout.LayoutParams(0, dp(30), 1f))
        val sound = TextView(this).apply {
            text = when (chirpLevel) { 0 -> "Звук: выкл"; 1 -> "Звук: тихо"; else -> "Звук: вкл" }
            textSize = 10f
            setTextColor(Color.rgb(58, 103, 118))
            gravity = Gravity.CENTER
            setPadding(dp(9), dp(6), dp(9), dp(6))
            background = rounded(Color.rgb(239, 247, 248), 14)
            setOnClickListener {
                chirpLevel = (chirpLevel + 1) % 3
                getSharedPreferences("sky_keyboard", MODE_PRIVATE).edit().putInt("chirp_level", chirpLevel).apply()
                setInputView(onCreateInputView())
            }
        }
        header.addView(sound)
        root.addView(header, LinearLayout.LayoutParams(-1, dp(34)))

        val rows = if (symbols) listOf(
            listOf("1","2","3","4","5","6","7","8","9","0"),
            listOf("@","#","$","%","&","-","+","(",")","/"),
            listOf("=","*","\"","'",":",";","!","?"),
            listOf("АБВ","🌐","space","⌫","↵")
        ) else if (russian) listOf(
            listOf("й","ц","у","к","е","н","г","ш","щ","з","х"),
            listOf("ф","ы","в","а","п","р","о","л","д","ж","э"),
            listOf("⇧","я","ч","с","м","и","т","ь","б","ю","⌫"),
            listOf("?123","🌐","space",".","↵")
        ) else listOf(
            listOf("q","w","e","r","t","y","u","i","o","p"),
            listOf("a","s","d","f","g","h","j","k","l"),
            listOf("⇧","z","x","c","v","b","n","m","⌫"),
            listOf("?123","🌐","space",".","↵")
        )

        rows.forEach { labels ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            labels.forEach { label ->
                val special = label in listOf("space", "⇧", "⌫", "?123", "АБВ", "🌐", "↵")
                val button = Button(this).apply {
                    text = when (label) {
                        "space" -> "Русский / English"
                        else -> if (!symbols && shifted && label.length == 1) label.uppercase() else label
                    }
                    textSize = when (label) { "space" -> 10f; "↵" -> 17f; else -> 15f }
                    isAllCaps = false
                    setTextColor(if (label == "↵") Color.WHITE else ink)
                    background = rounded(if (label == "↵") skyBlue else if (special) Color.rgb(232, 242, 244) else keyFace, 10)
                    stateListAnimator = null
                    minWidth = 0; minimumWidth = 0; minHeight = 0; minimumHeight = 0
                    setPadding(0, 0, 0, 0)
                    typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                    setOnClickListener { handleKey(label) }
                }
                val weight = when (label) {
                    "space" -> 3.7f
                    "⇧", "⌫", "?123", "АБВ", "🌐", "↵" -> 1.35f
                    else -> 1f
                }
                row.addView(button, LinearLayout.LayoutParams(0, dp(43), weight).apply {
                    setMargins(dp(2), dp(3), dp(2), dp(3))
                })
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
            "?123", "АБВ" -> { symbols = !symbols; setInputView(onCreateInputView()) }
            "🌐" -> { russian = !russian; symbols = false; shifted = false; setInputView(onCreateInputView()) }
            else -> {
                if (key.length == 1 && key[0].isLetter()) playSkyChirp()
                val value = if (shifted) key.uppercase() else key
                ic.commitText(value, 1)
                if (shifted) { shifted = false; setInputView(onCreateInputView()) }
            }
        }
    }

    // A tiny synthesized two-part chirp, generated locally. No audio recording or network access.
    private fun playSkyChirp() {
        if (chirpLevel == 0) return
        Thread {
            try {
                val sampleRate = 22050
                val durationMs = chirpDurationMs.coerceIn(55, 180)
                val count = sampleRate * durationMs / 1000
                val bytes = ByteArray(count * 2)
                for (i in 0 until count) {
                    val t = i.toDouble() / count
                    val freq = if (t < 0.52) chirpStartHz + (chirpPeakHz - chirpStartHz) * (t / 0.52) else chirpPeakHz - 500.0 * ((t - 0.52) / 0.48)
                    val envelope = minOf(1.0, t * 18.0, (1.0 - t) * 16.0)
                    val sample = (sin(2.0 * PI * freq * i / sampleRate) * envelope * 5200.0 * (chirpLevel / 2.0)).toInt().toShort()
                    bytes[i * 2] = (sample.toInt() and 0xff).toByte()
                    bytes[i * 2 + 1] = (sample.toInt() shr 8).toByte()
                }
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
                val format = AudioFormat.Builder().setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()
                val track = AudioTrack(attrs, format, bytes.size, AudioTrack.MODE_STATIC, AudioManager.AUDIO_SESSION_ID_GENERATE)
                track.write(bytes, 0, bytes.size)
                track.play()
                Thread.sleep(durationMs.toLong() + 25)
                track.release()
            } catch (_: Exception) { }
        }.start()
    }

    /** Fetch a public appearance/sound config. No text or keystrokes are sent. */
    private fun fetchRemoteConfig() {
        Thread {
            var connection: HttpURLConnection? = null
            try {
                connection = (URL(remoteConfigUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 3500
                    readTimeout = 3500
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("Cache-Control", "no-cache")
                }
                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                    val prefs = getSharedPreferences("sky_keyboard", MODE_PRIVATE)
                    panelColor = parseColor(json.optString("panelColor"), panelColor)
                    ink = parseColor(json.optString("keyTextColor"), ink)
                    skyBlue = parseColor(json.optString("enterKeyColor"), skyBlue)
                    keyFace = parseColor(json.optString("keyColor"), keyFace)
                    chirpStartHz = json.optDouble("chirpStartHz", chirpStartHz).coerceIn(1800.0, 4200.0)
                    chirpPeakHz = json.optDouble("chirpPeakHz", chirpPeakHz).coerceIn(2200.0, 5200.0)
                    chirpDurationMs = json.optInt("chirpDurationMs", chirpDurationMs).coerceIn(55, 180)
                    if (!prefs.contains("chirp_level") && json.has("defaultChirpLevel")) {
                        chirpLevel = json.optInt("defaultChirpLevel", 2).coerceIn(0, 2)
                    }
                    Handler(Looper.getMainLooper()).post {
                        if (window?.window?.decorView != null) setInputView(onCreateInputView())
                    }
                }
            } catch (_: Exception) {
                // Keep built-in defaults when offline or when config cannot be loaded.
            } finally {
                connection?.disconnect()
            }
        }.start()
    }

    private fun parseColor(value: String, fallback: Int): Int =
        try { if (value.isBlank()) fallback else Color.parseColor(value) } catch (_: Exception) { fallback }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}