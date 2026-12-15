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
import android.os.Build
import android.os.PowerManager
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

/** Local inference only. This screen never sends prompts to the PROTOTIP Worker. */
class LocalAiActivity : Activity(), TextToSpeech.OnInitListener {
    private data class ModelOption(
        val title: String,
        val url: String,
        val fileName: String,
        val expectedBytes: Long,
        val license: String,
        val note: String
    )

    private val models = listOf(
        ModelOption(
            "Qwen 0.5B • около 647 МБ",
            "https://huggingface.co/litert-community/Qwen2-0.5B-Instruct/resolve/main/Qwen2_0.5B_Instruct.litertlm",
            "klick-qwen2-05b.litertlm",
            647L * 1024L * 1024L,
            "Apache-2.0",
            "Самая лёгкая стартовая модель из доступных в этом каталоге."
        ),
        ModelOption(
            "Qwen3 0.6B • около 614 МБ",
            "https://huggingface.co/litert-community/Qwen3-0.6B/resolve/main/Qwen3-0.6B.litertlm",
            "klick-qwen3-06b.litertlm",
            614L * 1024L * 1024L,
            "Apache-2.0",
            "Более новая модель. На некоторых телефонах может потребовать заметно больше ОЗУ."
        )
    )

    private val worker = Executors.newSingleThreadExecutor()
    private val modelDispatcher = worker.asCoroutineDispatcher()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var engine: Engine? = null
    private var conversation: Conversation? = null
    private var activeBackend = "не выбран"
    private var selectedModelIndex = 0
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var downloadJob: Job? = null
    private val selectedModel: ModelOption get() = models[selectedModelIndex]
    private val modelFile: File get() = File(filesDir, selectedModel.fileName)
    private val partialFile: File get() = File(filesDir, selectedModel.fileName + ".download")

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
    private lateinit var modelSpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()
        deviceInfo.text = deviceReport()
        refreshSelectedModel()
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
        modelSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@LocalAiActivity, android.R.layout.simple_spinner_dropdown_item, models.map { it.title })
            setSelection(0, false)
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: AdapterView<*>?) {}
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    if (position != selectedModelIndex && downloadJob?.isActive != true) switchModel(position)
                }
            }
        }
        modelCard.addView(modelSpinner)
        deviceInfo = TextView(this).apply {
            textSize = 12f; setTextColor(muted); setPadding(0, dp(8), 0, dp(4))
        }
        modelCard.addView(deviceInfo)
        downloadButton = Button(this).apply {
            text = "Скачать выбранную модель"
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
        val availableGb = memory.availMem / (1024.0 * 1024.0 * 1024.0)
        val freeGb = StatFs(filesDir.absolutePath).availableBytes / (1024.0 * 1024.0 * 1024.0)
        val openCl = hasOpenClRuntime()
        val npuHints = findVendorNpuLibraries()
        val soc = socModelName()
        val npuSocSupported = isKnownNpuSoc(soc)
        val thermal = thermalStatusText()
        val advice = when {
            totalGb < 3.0 -> "Мало общей ОЗУ: возможны вылеты при загрузке модели."
            availableGb < 1.0 -> "Сейчас мало свободной ОЗУ. Закрой тяжёлые приложения."
            totalGb < 4.0 -> "ОЗУ ограничена. Начни с Qwen 0.5B и проверь стабильность."
            else -> "Памяти достаточно для пробного запуска, но это не гарантия."
        }
        val npuText = "SoC: " + soc + "\nNPU для этого SoC в таблице LiteRT-LM: " +
            if (npuSocSupported) "есть известная поддержка; нужны совместимая модель и runtime-библиотеки"
            else "поддержка не подтверждена" +
            (if (npuHints.isEmpty()) "\nNPU-библиотеки: не обнаружены" else "\nВозможные NPU-библиотеки: " + npuHints.joinToString())
        return Build.MANUFACTURER + " " + Build.MODEL + " • Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")\n" +
            Build.SUPPORTED_ABIS.joinToString() + "\n" +
            String.format(Locale.US, "ОЗУ: %.1f ГБ всего / %.1f ГБ доступно • хранилище: %.1f ГБ свободно", totalGb, availableGb, freeGb) +
            "\nGPU OpenCL: " + (if (openCl) "библиотека найдена" else "библиотека не найдена") +
            "\n" + npuText + "\nТемпературный режим: " + thermal + "\n" + advice
    }

    private fun socModelName(): String {
        val reported = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Build.SOC_MODEL else ""
        return reported.takeIf { it.isNotBlank() } ?: (Build.HARDWARE + " / " + Build.BOARD)
    }

    private fun isKnownNpuSoc(soc: String): Boolean {
        val normalized = soc.uppercase(Locale.ROOT)
        return listOf("SM8750", "SM8650", "SM8550", "MT6989", "MT6991").any { normalized.contains(it) }
    }

    private fun hasOpenClRuntime(): Boolean {
        val candidates = listOf(
            "/system/lib64/libOpenCL.so", "/vendor/lib64/libOpenCL.so",
            "/system/lib/libOpenCL.so", "/vendor/lib/libOpenCL.so"
        )
        return candidates.any { File(it).exists() }
    }

    private fun findVendorNpuLibraries(): List<String> {
        val dirs = listOf(File("/vendor/lib64"), File("/vendor/lib"))
        val patterns = listOf("qnn", "hexagon", "neuron", "htp", "apu", "mtk")
        return runCatching {
            dirs.flatMap { dir ->
                dir.listFiles()?.map { it.name } ?: emptyList()
            }.filter { name -> patterns.any { name.lowercase(Locale.ROOT).contains(it) } }
                .distinct().take(4)
        }.getOrDefault(emptyList())
    }

    private fun thermalStatusText(): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return "Android не предоставляет показатель"
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        return when (pm.currentThermalStatus) {
            PowerManager.THERMAL_STATUS_NONE -> "нормальный"
            PowerManager.THERMAL_STATUS_LIGHT -> "слегка повышен"
            PowerManager.THERMAL_STATUS_MODERATE -> "умеренный нагрев"
            PowerManager.THERMAL_STATUS_SEVERE -> "сильный нагрев"
            PowerManager.THERMAL_STATUS_CRITICAL -> "критический нагрев"
            PowerManager.THERMAL_STATUS_EMERGENCY -> "аварийный"
            PowerManager.THERMAL_STATUS_SHUTDOWN -> "система близка к отключению"
            else -> "неизвестен"
        }
    }

    private fun refreshSelectedModel() {
        val file = modelFile
        val model = selectedModel
        downloadButton.text = "Скачать • " + model.title
        if (file.exists() && file.length() > 100L * 1024L * 1024L) {
            status.text = "Модель найдена • " + formatBytes(file.length()) + " • " + model.license
            initializeModel()
        } else {
            status.text = "Не установлена • " + model.note
            activityStage.text = "  ВЫБЕРИ МОДЕЛЬ"
            sendButton.isEnabled = false
        }
    }

    private fun switchModel(index: Int) {
        if (index !in models.indices || index == selectedModelIndex) return
        if (downloadJob?.isActive == true) return
        selectedModelIndex = index
        sendButton.isEnabled = false
        downloadButton.isEnabled = false
        chooseButton.isEnabled = false
        status.text = "Переключаю модель…"
        scope.launch {
            withContext(modelDispatcher) {
                try { conversation?.close() } catch (_: Exception) {}
                try { engine?.close() } catch (_: Exception) {}
                conversation = null
                engine = null
            }
            downloadButton.isEnabled = true
            chooseButton.isEnabled = true
            refreshSelectedModel()
        }
    }

    private fun confirmModelDownload() {
        val free = StatFs(filesDir.absolutePath).availableBytes
        val required = selectedModel.expectedBytes + 300L * 1024L * 1024L
        if (free < required) {
            showError("Нужно примерно " + formatBytes(required) + " свободного места. Сейчас доступно " + formatBytes(free) + ".")
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Скачать " + selectedModel.title + "?")
            .setMessage("Модель будет загружена на телефон. После установки ответы генерируются локально. Для скачивания нужен интернет; трафик может быть большим.")
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Скачать") { _, _ -> downloadModel() }
            .show()
    }

    private fun downloadModel() {
        if (downloadJob?.isActive == true) return
        downloadButton.isEnabled = false
        chooseButton.isEnabled = false
        modelSpinner.isEnabled = false
        sendButton.isEnabled = false
        progress.visibility = View.VISIBLE
        progress.isIndeterminate = false
        progress.progress = 0
        status.text = "Подключаюсь к каталогу моделей…"
        activityStage.text = "  ЗАГРУЗКА МОДЕЛИ"
        downloadJob = scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val connection = (URL(selectedModel.url).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 20000
                        readTimeout = 30000
                        instanceFollowRedirects = true
                        setRequestProperty("User-Agent", "Klick-Local-Android")
                    }
                    try {
                        connection.connect()
                        if (connection.responseCode !in 200..299) error("Сервер модели ответил кодом " + connection.responseCode)
                        val total = connection.contentLengthLong.takeIf { it > 0 } ?: selectedModel.expectedBytes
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
                        if (partialFile.length() < selectedModel.expectedBytes / 2) error("Файл загрузился не полностью")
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
                appendLine("Модель скачана. Проверяю запуск движка.")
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
                modelSpinner.isEnabled = true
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

    private fun createEngine(path: String, backend: Backend, label: String): Triple<Engine, Conversation, String> {
        val candidate = Engine(EngineConfig(
            modelPath = path,
            backend = backend,
            cacheDir = cacheDir.absolutePath
        ))
        try {
            candidate.initialize()
            return Triple(candidate, candidate.createConversation(), label)
        } catch (error: Exception) {
            try { candidate.close() } catch (_: Exception) {}
            throw error
        }
    }

    private fun initializeModel() {
        if (!modelFile.exists()) return
        chooseButton.isEnabled = false
        downloadButton.isEnabled = false
        modelSpinner.isEnabled = false
        sendButton.isEnabled = false
        progress.visibility = View.VISIBLE
        progress.isIndeterminate = true
        status.text = if (hasOpenClRuntime()) "Обнаружен OpenCL. Проверяю GPU; при ошибке попробую CPU…" else "OpenCL не найден. Запускаю на CPU…"
        activityStage.text = "  ПРОВЕРКА УСКОРЕНИЯ"
        scope.launch {
            try {
                withContext(modelDispatcher) {
                    var loaded: Triple<Engine, Conversation, String>? = null
                    val soc = socModelName()
                    if (isKnownNpuSoc(soc)) {
                        try {
                            loaded = createEngine(
                                modelFile.absolutePath,
                                Backend.NPU(nativeLibraryDir = applicationInfo.nativeLibraryDir),
                                "NPU"
                            )
                        } catch (npuError: Exception) {
                            withContext(Dispatchers.Main) {
                                appendLine("NPU недоступен для этой модели или нет нужных библиотек: " + (npuError.message ?: "ошибка инициализации"))
                            }
                        }
                    }
                    if (loaded == null && hasOpenClRuntime()) {
                        try {
                            loaded = createEngine(modelFile.absolutePath, Backend.GPU(), "GPU")
                        } catch (gpuError: Exception) {
                            withContext(Dispatchers.Main) {
                                appendLine("GPU недоступен, перехожу на CPU: " + (gpuError.message ?: "ошибка инициализации"))
                            }
                        }
                    }
                    if (loaded == null) {
                        loaded = createEngine(modelFile.absolutePath, Backend.CPU(), "CPU")
                    }
                    engine = loaded.first
                    conversation = loaded.second
                    activeBackend = loaded.third
                }
                status.text = "Готово • " + activeBackend + " • " + selectedModel.title
                activityStage.text = "  РАБОТА НА УСТРОЙСТВЕ"
                appendLine("Локальная модель загружена. Ускоритель: " + activeBackend + ". Интернет для генерации не нужен.")
            } catch (e: Exception) {
                status.text = "Не удалось запустить эту модель"
                activityStage.text = "  НУЖНА ПРОВЕРКА"
                showError("Модель не подошла движку или телефону. " + (e.message ?: ""))
            } finally {
                progress.visibility = View.GONE
                progress.isIndeterminate = false
                chooseButton.isEnabled = true
                downloadButton.isEnabled = true
                modelSpinner.isEnabled = true
                sendButton.isEnabled = conversation != null
            }
        }
    }

    private fun sendPrompt() {
        val text = prompt.text.toString().trim()
        if (text.isEmpty()) return
        val chat = conversation ?: run { showError("Сначала установи совместимую модель"); return }
        prompt.setText("")
        appendLine("\nТы: " + text + "\nKlick: ")
        sendButton.isEnabled = false
        modelSpinner.isEnabled = false
        progress.visibility = View.VISIBLE
        progress.isIndeterminate = false
        progress.progress = 10
        status.text = "Подготавливаю запрос на устройстве…"
        activityStage.text = "  ПОДГОТОВКА"
        val response = StringBuilder()
        val startedAt = System.nanoTime()
        var firstChunkAt = 0L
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
                        val chunk = message.contents.toString()
                        if (chunk.isNotEmpty()) {
                            if (firstChunkAt == 0L) firstChunkAt = System.nanoTime()
                            response.append(chunk)
                            withContext(Dispatchers.Main) { transcript.append(chunk) }
                        }
                    }
                }
                val elapsedSeconds = ((System.nanoTime() - startedAt) / 1_000_000_000.0).coerceAtLeast(0.001)
                val firstTokenSeconds = if (firstChunkAt == 0L) 0.0 else (firstChunkAt - startedAt) / 1_000_000_000.0
                val charsPerSecond = response.length / elapsedSeconds
                val thermalAfterRun = thermalStatusText()
                val availableRamAfterRun = (getSystemService(ACTIVITY_SERVICE) as ActivityManager).let { manager -> ActivityManager.MemoryInfo().also { manager.getMemoryInfo(it) }.availMem }
                status.text = String.format(Locale.US, "Готово • %s • %.1f симв./с • первый фрагмент %.1f с", activeBackend, charsPerSecond, firstTokenSeconds)
                activityStage.text = "  ОТВЕТ ГОТОВ"
                progress.progress = 100
                appendLine("\n[Замер: " + String.format(Locale.US, "%.1f с; %.1f символов/с", elapsedSeconds, charsPerSecond) + "; доступно ОЗУ " + formatBytes(availableRamAfterRun) + "; нагрев: " + thermalAfterRun + "]")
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
                modelSpinner.isEnabled = true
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