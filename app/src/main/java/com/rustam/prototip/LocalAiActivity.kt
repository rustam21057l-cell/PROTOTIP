package com.rustam.prototip

import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.os.StatFs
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
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.Executors

/** All prompts in this screen are processed on-device and are not sent to the PROTOTIP Worker. */
class LocalAiActivity : Activity(), TextToSpeech.OnInitListener {
    private val worker = Executors.newSingleThreadExecutor()
    private val modelDispatcher = worker.asCoroutineDispatcher()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var engine: Engine? = null
    private var conversation: Conversation? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var downloadJob: Job? = null
    private val modelFile: File by lazy { File(filesDir, "prototip-local-model.litertlm") }
    private val partialFile: File by lazy { File(filesDir, "prototip-local-model.download") }
    private val modelUrl = "https://huggingface.co/litert-community/Qwen2-0.5B-Instruct/resolve/main/Qwen2_0.5B_Instruct.litertlm"

    private lateinit var status: TextView
    private lateinit var transcript: TextView
    private lateinit var prompt: EditText
    private lateinit var progress: ProgressBar
    private lateinit var voiceToggle: CheckBox
    private lateinit var chooseButton: Button
    private lateinit var downloadButton: Button
    private lateinit var sendButton: Button
    private lateinit var deviceInfo: TextView
    private lateinit var activityStage: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()
        deviceInfo.text = deviceReport()
        if (modelFile.exists() && modelFile.length() > 100L * 1024L * 1024L) {
            status.text = "Модель установлена • " + formatBytes(modelFile.length())
            initializeModel()
        } else {
            status.text = "Модель ещё не установлена"
            appendLine("Это локальный режим Klick. Скачай рекомендованную модель или импортируй совместимый файл .litertlm. Запросы после установки обрабатываются на телефоне.")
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
            text = "KLICK  /  LOCAL AI"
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
            text = "Запросы обрабатываются на этом телефоне, без отправки текста на сервер"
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
        deviceInfo = TextView(this).apply { textSize = 12f; setTextColor(muted); setPadding(0, dp(8), 0, dp(4)) }
        modelCard.addView(deviceInfo)
        downloadButton = Button(this).apply {
            text = "Скачать Qwen 0.5B • 647 МБ"
            isAllCaps = false
            setOnClickListener { confirmModelDownload() }
        }
        modelCard.addView(downloadButton)
        chooseButton = Button(this).apply {
            text = "Импортировать файл .litertlm"
            isAllCaps = false
            setOnClickListener { chooseModel() }
        }
        modelCard.addView(chooseButton)
        root.addView(modelCard, LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(18); bottomMargin = dp(12)
        })
        val stage = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            visibility = View.GONE
            max = 100
            progressTintList = ColorStateList.valueOf(accent)
        }
        stage.addView(progress, LinearLayout.LayoutParams(0, dp(5), 1f))
        activityStage = TextView(this).apply {
            text = "  ГОТОВ К РАБОТЕ"
            textSize = 10f; letterSpacing = .08f; setTextColor(accent)
        }
        stage.addView(activityStage)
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
            isEnabled = false
        }
        root.addView(sendButton, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        setContentView(root)
    }

    private fun rounded(color: Int, radius: Int) = android.graphics.drawable.GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun deviceReport(): String {
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memory)
        val totalGb = memory.totalMem / (1024.0 * 1024.0 * 1024.0)
        val freeGb = StatFs(filesDir.absolutePath).availableBytes / (1024.0 * 1024.0 * 1024.0)
        val ramText = String.format(Locale.US, "%.1f ГБ ОЗУ", totalGb)
        val storageText = String.format(Locale.US, "%.1f ГБ свободно", freeGb)
        val advice = when {
            totalGb < 3.0 -> "Модель 0.5B может не запуститься: мало оперативной памяти."
            totalGb < 4.0 -> "Запас памяти небольшой. Возможны замедления."
            else -> "Небольшая модель 0.5B выглядит разумным первым тестом."
        }
        return ramText + " • " + storageText + "\n" + advice
    }

    private fun confirmModelDownload() {
        val free = StatFs(filesDir.absolutePath).availableBytes
        val required = 900L * 1024L * 1024L
        if (free < required) {
            showError("Нужно минимум около 900 МБ свободного места. Сейчас доступно " + formatBytes(free) + ".")
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Скачать Qwen 0.5B?")
            .setMessage("Размер файла около 647 МБ. Скачивание использует интернет и мобильный трафик, если ты не подключён к Wi‑Fi. После установки генерация будет работать локально.")
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Скачать") { _, _ -> downloadModel() }
            .show()
    }

    private fun downloadModel() {
        if (downloadJob?.isActive == true) return
        downloadButton.isEnabled = false
        chooseButton.isEnabled = false
        sendButton.isEnabled = false
        progress.visibility = View.VISIBLE
        progress.isIndeterminate = false
        progress.progress = 0
        status.text = "Подключаюсь к каталогу моделей…"
        activityStage.text = "  ЗАГРУЗКА МОДЕЛИ"
        downloadJob = scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val connection = (URL(modelUrl).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 20000
                        readTimeout = 30000
                        instanceFollowRedirects = true
                        setRequestProperty("User-Agent", "PROTOTIP-Klick-Android")
                    }
                    try {
                        connection.connect()
                        if (connection.responseCode !in 200..299) error("Сервер модели ответил кодом " + connection.responseCode)
                        val total = connection.contentLengthLong.takeIf { it > 0 } ?: (647L * 1024L * 1024L)
                        var copied = 0L
                        connection.inputStream.use { input ->
                            partialFile.outputStream().use { output ->
                                val buffer = ByteArray(1024 * 1024)
                                while (true) {
                                    ensureActive()
                                    val count = input.read(buffer)
                                    if (count < 0) break
                                    output.write(buffer, 0, count)
                                    copied += count
                                    val percent = ((copied * 100L) / total).toInt().coerceIn(0, 100)
                                    withContext(Dispatchers.Main) {
                                        progress.progress = percent
                                        status.text = "Скачиваю модель • " + percent + "% • " + formatBytes(copied)
                                    }
                                }
                            }
                        }
                        if (partialFile.length() < 100L * 1024L * 1024L) error("Файл загрузился не полностью")
                        if (modelFile.exists()) modelFile.delete()
                        if (!partialFile.renameTo(modelFile)) {
                            partialFile.copyTo(modelFile, overwrite = true)
                            partialFile.delete()
                        }
                    } finally {
                        connection.disconnect()
                    }
                }
                status.text = "Модель скачана • " + formatBytes(modelFile.length())
                appendLine("Qwen 0.5B установлена. Проверяю запуск движка.")
                initializeModel()
            } catch (e: CancellationException) {
                partialFile.delete()
                status.text = "Загрузка отменена"
                activityStage.text = "  ОЖИДАНИЕ"
            } catch (e: Exception) {
                partialFile.delete()
                status.text = "Не удалось скачать модель"
                showError("Проверь подключение к интернету и повтори загрузку. " + (e.message ?: ""))
            } finally {
                downloadButton.isEnabled = true
                chooseButton.isEnabled = true
                progress.visibility = View.GONE
            }
        }
    }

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
                activityStage.text = "  ИМПОРТ"
                withContext(Dispatchers.IO) {
                    contentResolver.openInputStream(uri).use { input ->
                        requireNotNull(input) { "Не удалось прочитать файл" }
                        modelFile.outputStream().use { output -> input.copyTo(output) }
                    }
                }
                if (modelFile.length() < 100L * 1024L * 1024L) {
                    modelFile.delete()
                    error("Файл слишком маленький для языковой модели")
                }
                status.text = "Модель сохранена • " + formatBytes(modelFile.length())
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
        downloadButton.isEnabled = false
        sendButton.isEnabled = false
        progress.visibility = View.VISIBLE
        progress.isIndeterminate = true
        status.text = "Загружаю модель в оперативную память…"
        activityStage.text = "  ЗАПУСК ДВИЖКА"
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
                activityStage.text = "  ЛОКАЛЬНО"
                appendLine("Локальная модель загружена. Генерация не требует интернета.")
            } catch (e: Exception) {
                status.text = "Не удалось запустить эту модель"
                activityStage.text = "  НУЖНА ПРОВЕРКА"
                showError("Модель не подошла движку или телефону. " + (e.message ?: ""))
            } finally {
                progress.visibility = View.GONE
                progress.isIndeterminate = false
                chooseButton.isEnabled = true
                downloadButton.isEnabled = true
                sendButton.isEnabled = conversation != null
            }
        }
    }

    private fun sendPrompt() {
        val text = prompt.text.toString().trim()
        if (text.isEmpty()) return
        val chat = conversation ?: run {
            showError("Сначала установи совместимую модель"); return
        }
        prompt.setText("")
        appendLine("\nТы: " + text + "\nKlick: ")
        sendButton.isEnabled = false
        progress.visibility = View.VISIBLE
        progress.isIndeterminate = false
        progress.progress = 10
        status.text = "Подготавливаю запрос на устройстве…"
        activityStage.text = "  ПОДГОТОВКА"
        val response = StringBuilder()
        scope.launch {
            val stages = listOf("  ОБРАБОТКА НА ТЕЛЕФОНЕ", "  СОЗДАНИЕ ОТВЕТА", "  ЗАВЕРШЕНИЕ")
            var stageIndex = 0
            val stageAnimator = launch {
                while (isActive) {
                    delay(1400)
                    stageIndex = (stageIndex + 1) % stages.size
                    activityStage.text = stages[stageIndex]
                    progress.progress = (progress.progress + 9).coerceAtMost(90)
                }
            }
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
                activityStage.text = "  ОТВЕТ ГОТОВ"
                progress.progress = 100
                if (voiceToggle.isChecked && response.isNotEmpty() && ttsReady) {
                    tts?.speak(response.toString(), TextToSpeech.QUEUE_FLUSH, null, "klick-local-answer")
                }
            } catch (e: Exception) {
                appendLine("\nОшибка локальной модели: " + (e.message ?: "неизвестная ошибка"))
                status.text = "Ошибка генерации"
                activityStage.text = "  ОШИБКА"
            } finally {
                stageAnimator.cancel()
                progress.visibility = View.GONE
                sendButton.isEnabled = conversation != null
            }
        }
    }

    private fun appendLine(value: String) { transcript.append(value + "\n") }
    private fun showError(message: String) {
        AlertDialog.Builder(this).setTitle("Klick Local").setMessage(message)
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
        downloadJob?.cancel()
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