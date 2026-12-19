package com.rustam.prototip

import android.app.Activity
import android.Manifest
import android.content.pm.PackageManager
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

/** Native PROTOTIP CONTROL foundation. Text and speech share one command parser. */
class PrototipControlActivity : Activity() {
    private lateinit var input: EditText
    private lateinit var log: TextView
    private lateinit var audio: AudioManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        audio = getSystemService(AUDIO_SERVICE) as AudioManager
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 24, 22, 18)
            setBackgroundColor(0xFF101316.toInt())
        }
        root.addView(TextView(this).apply {
            text = "PROTOTIP CONTROL"; textSize = 25f; setTextColor(0xFFC8F169.toInt())
        })
        root.addView(makeButton("Список приложений для переноса") {
            startActivity(Intent(this, AppInventoryActivity::class.java))
        }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 14 })
        root.addView(TextView(this).apply {
            text = "Пиши или говори. Команды обрабатываются на устройстве."
            textSize = 14f; setTextColor(0xFFB8C4BE.toInt()); setPadding(0, 8, 0, 20)
        })
        input = EditText(this).apply {
            hint = "Например: открой YouTube"; textSize = 16f; setSingleLine(true)
            setTextColor(0xFFF2F5EF.toInt()); setHintTextColor(0xFF9BA9A5.toInt())
            setBackgroundColor(0xFF222A2D.toInt()); setPadding(14, 12, 14, 12)
        }
        root.addView(input, LinearLayout.LayoutParams(-1, -2))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        row.addView(makeButton("Выполнить") { runTypedCommand() }, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(makeButton("🎙 Сказать") { startVoiceInput() }, LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = 8 })
        root.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 12 })
        log = TextView(this).apply {
            text = "Готов к работе. Доступны запуск приложений и регулировка громкости."
            textSize = 14f; setTextColor(0xFFE0E8E2.toInt()); setPadding(0, 22, 0, 12)
        }
        val help = TextView(this).apply {
            text = "Примеры:\n• открой YouTube\n• открой настройки\n• громкость выше\n• громкость ниже\n\nВажные действия не выполняются без отдельного подтверждения."
            textSize = 13f; setTextColor(0xFF9BA9A5.toInt()); setPadding(0, 12, 0, 0)
        }
        root.addView(ScrollView(this).apply {
            addView(LinearLayout(this@PrototipControlActivity).apply {
                orientation = LinearLayout.VERTICAL; addView(log); addView(help)
            })
        }, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun makeButton(label: String, action: () -> Unit) =
        Button(this).apply { text = label; setOnClickListener { action() } }

    private fun runTypedCommand() {
        val command = input.text.toString().trim()
        if (command.isBlank()) { input.error = "Введи команду"; return }
        executeCommand(command)
    }

    private fun startVoiceInput() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), REQUEST_MIC_PERMISSION)
            return
        }
        launchSpeechRecognizer()
    }

    private fun launchSpeechRecognizer() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Скажи команду для PROTOTIP")
        }
        try { startActivityForResult(intent, REQUEST_SPEECH) }
        catch (_: Exception) { Toast.makeText(this, "Распознавание речи недоступно", Toast.LENGTH_LONG).show() }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_MIC_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) launchSpeechRecognizer()
            else Toast.makeText(this, "Без доступа к микрофону голосовой ввод не работает. Текстовый ввод доступен.", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Deprecated by Android, retained for device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_SPEECH && resultCode == Activity.RESULT_OK) {
            val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            if (spoken.isNotBlank()) { input.setText(spoken); executeCommand(spoken) }
        }
    }

    private fun executeCommand(raw: String) {
        val command = raw.lowercase(Locale("ru", "RU")).trim()
        when {
            command.contains("громкость") && (command.contains("выше") || command.contains("увелич")) -> {
                audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
                report("Громкость увеличена.")
            }
            command.contains("громкость") && (command.contains("ниже") || command.contains("уменьш")) -> {
                audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
                report("Громкость уменьшена.")
            }
            command.startsWith("открой ") || command.startsWith("запусти ") -> {
                val name = raw.substringAfter(' ').trim()
                if (name.isBlank()) report("Укажи название приложения.") else launchApp(name)
            }
            command.contains("настройки") -> {
                startActivity(Intent(android.provider.Settings.ACTION_SETTINGS)); report("Открываю настройки Android.")
            }
            else -> report("Пока не знаю эту команду. Поддерживаются запуск приложений, настройки и громкость.")
        }
    }

    private fun launchApp(query: String) {
        val apps = packageManager.getInstalledApplications(0)
        val match = apps.firstOrNull { app ->
            packageManager.getApplicationLabel(app).toString().contains(query, ignoreCase = true)
        }
        if (match == null) { report("Не нашёл приложение «$query». Проверь название."); return }
        val intent = packageManager.getLaunchIntentForPackage(match.packageName)
        if (intent == null) report("У приложения «$query» нет доступного экрана запуска.")
        else { startActivity(intent); report("Запускаю " + packageManager.getApplicationLabel(match) + ".") }
    }

    private fun report(message: String) { log.text = message }
    companion object { private const val REQUEST_SPEECH = 701; private const val REQUEST_MIC_PERMISSION = 702 }
}
