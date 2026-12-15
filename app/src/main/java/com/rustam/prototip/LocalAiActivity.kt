package com.rustam.prototip

import android.app.Activity
import android.app.ActivityManager
import android.app.DownloadManager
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
import android.os.Environment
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
import java.io.FileOutputStream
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
    private var monitorJob: Job? = null
    private var testPassed = false
    private var pendingDownloadId = -1L
    private val downloadManager: DownloadManager get() = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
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
    private lateinit var testButton: Button
    private lateinit var sendButton: Button
    private lateinit var deviceInfo: TextView
    private lateinit var activityStage: TextView
    private lateinit var modelSpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        selectedModelIndex = getSharedPreferences("local_ai_downloads", MODE_PRIVATE)
            .getInt("model_index", 0).coerceIn(models.indices)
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
            setSelection(selectedModelIndex, false)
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
        testButton = Button(this).apply {
            text = "Проверить PROTOTIP"
            isAllCaps = false
            setOnClickListener { testOnlineAi() }
            background = rounded(Color.rgb(54, 61, 73), 16)
            setTextColor(white)
            elevation = dp(2).toFloat()
        }
        modelCard.addView(testButton)
        downloadButton = Button(this).apply {
            text = "Скачать выбранную модель"
            isAllCaps = false
            isEnabled = false
            setOnClickListener { confirmModelDownload() }
            background = rounded(Color.rgb(225, 229, 236), 16)
            setTextColor(Color.rgb(20, 24, 31))
            elevation = dp(3).toFloat()
        }
        modelCard.addView(downloadButton)
        chooseButton = Button(this).apply {
            text = "Импортировать файл .litertlm"
            isAllCaps = false
            setOnClickListener { chooseModel() }
            background = rounded(Color.rgb(38, 44, 54), 16)
            setTextColor(white)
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
            activityStage.text = if (testPassed) "  ГОТОВ К СКАЧИВАНИЮ" else "  СНАЧАЛА ПРОВЕРЬ ИИ"
            sendButton.isEnabled = false
            downloadButton.isEnabled = testPassed
        }
    }

    private fun switchModel(index: Int) {
        if (index !in models.indices || index == selectedModelIndex) return
        if (downloadJob?.isActive == true) return
        selectedModelIndex = index
        getSharedPreferences("local_ai_downloads", MODE_PRIVATE).edit().putInt("model_index", index).apply()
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
        if (pendingDownloadId > 0L) {
            Toast.makeText(this, "Загрузка уже запущена", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val request = DownloadManager.Request(Uri.parse(selectedModel.url)).apply {
                setTitle("PROTOTIP • " + selectedModel.title)
                setDescription("Модель скачивается в фоне. Можно пользоваться другими приложениями.")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(false)
                setDestinationInExternalFilesDir(
                    this@LocalAiActivity,
                    Environment.DIRECTORY_DOWNLOADS,
                    selectedModel.fileName + ".download"
                )
                addRequestHeader("User-Agent", "PROTOTIP-Android")
            }
            pendingDownloadId = downloadManager.enqueue(request)
            getSharedPreferences("local_ai_downloads", MODE_PRIVATE).edit()
                .putLong("download_id", pendingDownloadId)
                .putString("model_file", selectedModel.fileName)
                .putInt("model_index", selectedModelIndex)
                .apply()
            downloadButton.isEnabled = false
            chooseButton.isEnabled = false
            modelSpinner.isEnabled = false
            sendButton.isEnabled = false
            progress.visibility = View.VISIBLE
            progress.isIndeterminate = true
            status.text = "Загрузка идёт в фоне • можно открыть TikTok"
            activityStage.text = "  ФОНОВАЯ ЗАГРУЗКА"
            appendLine("Загрузка модели передана Android Download Manager. Она продолжится при сворачивании PROTOTIP.")
            monitorDownload()
        } catch (e: Exception) {
            pendingDownloadId = -1L
            showError("Не удалось запустить фоновую загрузку: " + (e.message ?: "ошибка"))
        }
    }

    private fun testOnlineAi() {
        if (testButton.isEnabled.not()) return
        testButton.isEnabled = false
        status.text = "Проверяю ответ PROTOTIP…"
        activityStage.text = "  ТЕСТ ИИ"
        scope.launch {
            try {
                val answer = withContext(Dispatchers.IO) {
                    val connection = (URL("https://prototip-ai.rustam21057l.workers.dev/").openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        doOutput = true
                        connectTimeout = 15000
                        readTimeout = 45000
                        setRequestProperty("Content-Type", "application/json")
                    }
                    try {
                        val messages = org.json.JSONArray().put(
                            org.json.JSONObject()
                                .put("role", "user")
                                .put("content", "Это проверка связи перед загрузкой локальной модели. Ответь коротко и по-русски: «PROTOTIP отвечает, тест пройден».")
                        )
                        val body = org.json.JSONObject().put("messages", messages).toString()
                        connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                        val code = connection.responseCode
                        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                        val raw = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                        if (code !in 200..299) error("Сервер ответил HTTP " + code + ": " + raw.take(250))
                        org.json.JSONObject(raw).getJSONArray("choices")
                            .getJSONObject(0).getJSONObject("message").optString("content").trim()
                            .ifBlank { error("ИИ вернул пустой ответ") }
                    } finally {
                        connection.disconnect()
                    }
                }
                testPassed = true
                status.text = "Онлайн PROTOTIP отвечает • проверка пройдена"
                activityStage.text = "  МОЖНО СКАЧИВАТЬ"
                downloadButton.isEnabled = !modelFile.exists()
                AlertDialog.Builder(this@LocalAiActivity)
                    .setTitle("Проверка пройдена")
                    .setMessage("Реальный ответ онлайн-ИИ:\n\n" + answer + "\n\nЭто проверяет интернет и онлайн PROTOTIP. Работу именно локальной модели можно проверить только после её загрузки.")
                    .setPositiveButton("Понятно", null)
                    .show()
            } catch (e: Exception) {
                status.text = "Проверка не пройдена"
                activityStage.text = "  НЕТ ОТВЕТА"
                showError("PROTOTIP пока не ответил. Модель не скачивалась. " + (e.message ?: ""))
            } finally {
                testButton.isEnabled = true
                if (!modelFile.exists()) downloadButton.isEnabled = testPassed
            }
        }
    }

    private fun monitorDownload() {
        if (monitorJob?.isActive == true || pendingDownloadId <= 0L) return
        monitorJob = scope.launch {
            while (isActive && pendingDownloadId > 0L) {
                val query = DownloadManager.Query().setFilterById(pendingDownloadId)
                val cursor = downloadManager.query(query)
                var state = -1
                var reason = 0
                cursor?.use {
                    if (it.moveToFirst()) {
                        state = it.getInt(it.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                        reason = it.getInt(it.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))
                    }
                }
                when (state) {
                    DownloadManager.STATUS_SUCCESSFUL -> {
                        try {
                            downloadManager.openDownloadedFile(pendingDownloadId).use { descriptor ->
                                FileOutputStream(modelFile).use { output ->
                                    java.io.FileInputStream(descriptor.fileDescriptor).use { input -> input.copyTo(output) }
                                }
                            }
                            if (modelFile.length() < selectedModel.expectedBytes / 2) error("Файл загрузился не полностью")
                            getSharedPreferences("local_ai_downloads", MODE_PRIVATE).edit().remove("download_id").apply()
                            pendingDownloadId = -1L
                            progress.visibility = View.GONE
                            progress.isIndeterminate = false
                            status.text = "Модель скачана • " + formatBytes(modelFile.length())
                            appendLine("Модель скачана. Проверяю запуск локального движка.")
                            initializeModel()
                        } catch (e: Exception) {
                            pendingDownloadId = -1L
                            progress.visibility = View.GONE
                            showError("Файл скачан, но не удалось подготовить модель: " + (e.message ?: ""))
                        }
                        break
                    }
                    DownloadManager.STATUS_FAILED -> {
                        pendingDownloadId = -1L
                        getSharedPreferences("local_ai_downloads", MODE_PRIVATE).edit().remove("download_id").apply()
                        progress.visibility = View.GONE
                        progress.isIndeterminate = false
                        status.text = "Загрузка не удалась"
                        activityStage.text = "  ОШИБКА ЗАГРУЗКИ"
                        showError("Android Download Manager не смог скачать модель. Код ошибки: " + reason)
                        downloadButton.isEnabled = testPassed
                        chooseButton.isEnabled = true
                        modelSpinner.isEnabled = true
                        break
                    }
                    else -> {
                        status.text = "Модель скачивается в фоне. Можно перейти в TikTok."
                        delay(1200)
                    }
                }
            }
        }
    }

    private fun resumePendingDownload() {
        if (pendingDownloadId > 0L) {
            monitorDownload()
            return
        }
        val saved = getSharedPreferences("local_ai_downloads", MODE_PRIVATE)
        val id = saved.getLong("download_id", -1L)
        if (id > 0L && saved.getInt("model_index", -1) == selectedModelIndex) {
            pendingDownloadId = id
            monitorDownload()
        }
    }

    override fun onResume() {
        super.onResume()
        resumePendingDownload()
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
        monitorJob?.cancel()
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