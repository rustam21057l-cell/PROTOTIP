package com.rustam.prototip

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.*
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import kotlinx.coroutines.*
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.collect
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors

/** On-device inference. Prompts are never sent to the PROTOTIP Worker from this screen. */
class LocalAiActivity : Activity(), TextToSpeech.OnInitListener {
    private val worker = Executors.newSingleThreadExecutor()
    private val modelDispatcher = worker.asCoroutineDispatcher()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var engine: Engine? = null
    private var conversation: Conversation? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private val modelFile: File by lazy { File(filesDir, "prototip-local-model.litertlm") }

    private lateinit var status: TextView
    private lateinit var transcript: TextView
    private lateinit var prompt: EditText
    private lateinit var progress: ProgressBar
    private lateinit var voiceToggle: CheckBox
    private lateinit var chooseButton: Button
    private lateinit var sendButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()
        if (modelFile.exists() && modelFile.length() > 1024 * 1024) {
            status.text = "Модель найдена • ${formatBytes(modelFile.length())}"
            initializeModel()
        } else {
            status.text = "Модель ещё не установлена"
            appendLine("Это локальный режим PROTOTIP. Выбери совместимый файл .litertlm. После загрузки запросы будут обрабатываться на этом телефоне.")
        }
    }

    private fun buildScreen() {
        val bg = Color.rgb(12, 15, 20)
        val panel = Color.rgb(24, 29, 37)
        val white = Color.rgb(239, 242, 247)
        val muted = Color.rgb(147, 158, 174)
        val accent = Color.rgb(185, 203, 255)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(16))
            setBackgroundColor(bg)
        }
        root.addView(TextView(this).apply {
            text = "PROTOTIP  /  LOCAL"
            textSize = 11f
            letterSpacing = .18f
            setTextColor(accent)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        })
        root.addView(TextView(this).apply {
            text = "Локальный интеллект"
            textSize = 27f
            setTextColor(white)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setPadding(0, dp(5), 0, dp(3))
        })
        root.addView(TextView(this).apply {
            text = "Запросы обрабатываются на этом телефоне"
            textSize = 13f
            setTextColor(muted)
        })

        val modelCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(13), dp(15), dp(13))
            background = rounded(panel, 18)
        }
        status = TextView(this).apply { textSize = 13f; setTextColor(white); text = "Проверка модели…" }
        modelCard.addView(status)
        chooseButton = Button(this).apply {
            text = "Выбрать модель .litertlm"
            isAllCaps = false
            setOnClickListener { chooseModel() }
        }
        modelCard.addView(chooseButton)
        root.addView(modelCard, LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(20); bottomMargin = dp(14)
        })

        val stage = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        progress = ProgressBar(this).apply { visibility = View.GONE }
        stage.addView(progress, LinearLayout.LayoutParams(dp(20), dp(20)))
        stage.addView(TextView(this).apply {
            text = "  ЛОКАЛЬНАЯ СЕССИЯ"
            textSize = 10f; letterSpacing = .12f; setTextColor(accent)
        })
        root.addView(stage)

        val scroll = ScrollView(this).apply { isFillViewport = true; setPadding(0, dp(10), 0, dp(10)) }
        transcript = TextView(this).apply {
            textSize = 15f; setTextColor(white); setLineSpacing(dp(4).toFloat(), 1f)
        }
        scroll.addView(transcript)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        voiceToggle = CheckBox(this).apply {
            text = "Озвучивать ответы"; textSize = 13f; setTextColor(muted)
            buttonTintList = ColorStateList.valueOf(accent)
        }
        root.addView(voiceToggle)
        prompt = EditText(this).apply {
            hint = "Напиши сообщение локальной модели…"
            textSize = 15f; setTextColor(white); setHintTextColor(muted)
            minLines = 1; maxLines = 4
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(panel, 16)
        }
        root.addView(prompt, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        sendButton = Button(this).apply {
            text = "Отправить локально"; isAllCaps = false
            setOnClickListener { sendPrompt() }
        }
        root.addView(sendButton, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        setContentView(root)
    }

    private fun rounded(color: Int, radius: Int) = android.graphics.drawable.GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun chooseModel() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE); type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/octet-stream", "application/x-binary"))
        }
        try { startActivityForResult(intent, 910) }
        catch (_: Exception) { Toast.makeText(this, "Не удалось открыть выбор файла", Toast.LENGTH_LONG).show() }
    }

    @Deprecated("Uses the Android document picker for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 910 || resultCode != RESULT_OK || data?.data == null) return
        val uri: Uri = data.data!!
        scope.launch {
            try {
                status.text = "Копирую модель в память приложения…"
                withContext(Dispatchers.IO) {
                    contentResolver.openInputStream(uri).use { input ->
                        requireNotNull(input) { "Не удалось прочитать файл" }
                        modelFile.outputStream().use { output -> input.copyTo(output) }
                    }
                }
                if (modelFile.length() < 1024L * 1024L) {
                    modelFile.delete()
                    error("Файл слишком маленький для языковой модели")
                }
                status.text = "Модель сохранена • ${formatBytes(modelFile.length())}"
                initializeModel()
            } catch (e: Exception) {
                status.text = "Импорт не удался"
                showError(e.message ?: "Неизвестная ошибка")
            }
        }
    }

    private fun initializeModel() {
        if (!modelFile.exists()) return
        chooseButton.isEnabled = false
        sendButton.isEnabled = false
        progress.visibility = View.VISIBLE
        status.text = "Загружаю модель в память телефона…"
        scope.launch {
            try {
                withContext(modelDispatcher) {
                    val candidate = Engine(EngineConfig(
                        modelPath = modelFile.absolutePath,
                        backend = Backend.CPU(),
                        cacheDir = cacheDir.absolutePath
                    ))
                    candidate.initialize()
                    val chat = candidate.createConversation()
                    engine = candidate
                    conversation = chat
                }
                status.text = "Готово • модель работает на устройстве"
                appendLine("Локальная модель загружена. Для генерации интернет не требуется.")
            } catch (e: Exception) {
                status.text = "Не удалось запустить эту модель"
                showError("Проверь совместимость файла с LiteRT-LM. ${e.message ?: ""}")
            } finally {
                progress.visibility = View.GONE
                chooseButton.isEnabled = true
                sendButton.isEnabled = conversation != null
            }
        }
    }

    private fun sendPrompt() {
        val text = prompt.text.toString().trim()
        if (text.isEmpty()) return
        val chat = conversation ?: run {
            showError("Сначала выбери совместимую модель .litertlm"); return
        }
        prompt.setText("")
        appendLine("\nТы: $text\nPROTOTIP: ")
        sendButton.isEnabled = false
        progress.visibility = View.VISIBLE
        status.text = "Модель обрабатывает запрос на этом телефоне…"
        val response = StringBuilder()
        scope.launch {
            try {
                withContext(modelDispatcher) {
                    chat.sendMessageAsync(text).collect { message ->
                        if (message.finishReason == null) {
                            val chunk = message.contents.toString()
                            if (chunk.isNotEmpty()) {
                                response.append(chunk)
                                withContext(Dispatchers.Main) { transcript.append(chunk) }
                            }
                        }
                    }
                }
                status.text = "Готово • запрос обработан локально"
                if (voiceToggle.isChecked && response.isNotEmpty() && ttsReady) {
                    tts?.speak(response.toString(), TextToSpeech.QUEUE_FLUSH, null, "prototip-local-answer")
                }
            } catch (e: Exception) {
                appendLine("\nОшибка локальной модели: ${e.message ?: "неизвестная ошибка"}")
                status.text = "Ошибка генерации"
            } finally {
                progress.visibility = View.GONE
                sendButton.isEnabled = conversation != null
            }
        }
    }

    private fun appendLine(value: String) { transcript.append(value + "\n") }
    private fun showError(message: String) {
        AlertDialog.Builder(this).setTitle("PROTOTIP Local").setMessage(message)
            .setPositiveButton("Понятно", null).show()
    }
    private fun formatBytes(bytes: Long): String {
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1024) String.format(Locale.US, "%.2f ГБ", mb / 1024.0)
        else String.format(Locale.US, "%.0f МБ", mb)
    }
    override fun onInit(code: Int) {
        ttsReady = code == TextToSpeech.SUCCESS
        if (ttsReady) tts?.language = Locale("ru", "RU")
    }
    override fun onDestroy() {
        scope.cancel()
        try { tts?.stop(); tts?.shutdown() } catch (_: Exception) {}
        worker.execute {
            try { conversation?.close() } catch (_: Exception) {}
            try { engine?.close() } catch (_: Exception) {}
        }
        worker.shutdown()
        super.onDestroy()
    }
}
