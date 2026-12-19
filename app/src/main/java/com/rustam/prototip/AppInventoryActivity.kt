package com.rustam.prototip

import android.app.Activity
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.OutputStreamWriter
import java.util.Locale

/**
 * Read-only inventory of apps that expose a launcher icon.
 *
 * Android package visibility intentionally limits this list to launchable apps.
 * The export contains app names, package IDs and version names only. It never
 * reads private app data, account tokens, messages or passwords.
 */
class AppInventoryActivity : Activity() {
    private lateinit var summary: TextView
    private lateinit var preview: TextView
    private var csvToExport: String? = null
    private var appCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 24, 22, 20)
            setBackgroundColor(0xFF101316.toInt())
        }
        root.addView(TextView(this).apply {
            text = "РЕЗЕРВНЫЙ СПИСОК ПРИЛОЖЕНИЙ"
            textSize = 21f
            setTextColor(0xFFC8F169.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Собираем перечень приложений, чтобы перед будущим переходом на PROTOTIP OS ничего не забыть. Это только список, не копия приложений и не резервная копия их данных."
            textSize = 14f
            setTextColor(0xFFB8C4BE.toInt())
            setPadding(0, 10, 0, 16)
        })
        summary = TextView(this).apply {
            text = "Подготовка списка…"
            textSize = 15f
            setTextColor(0xFFF2F5EF.toInt())
            setPadding(0, 8, 0, 12)
        }
        root.addView(summary)
        val export = Button(this).apply {
            text = "Сохранить список в файл"
            isEnabled = false
            setOnClickListener { chooseExportLocation() }
        }
        root.addView(export, LinearLayout.LayoutParams(-1, -2))
        preview = TextView(this).apply {
            textSize = 13f
            setTextColor(0xFFDCE5DE.toInt())
            setPadding(0, 16, 0, 12)
        }
        root.addView(ScrollView(this).apply {
            addView(preview)
        }, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(TextView(this).apply {
            text = "Важно: Android не разрешает обычному приложению копировать закрытые данные других приложений. Для чатов, банковских приложений и аутентификаторов используй их собственные функции резервного копирования."
            textSize = 12f
            setTextColor(0xFFFFD18A.toInt())
            setPadding(0, 12, 0, 0)
        })
        setContentView(root)

        val entries = collectLaunchableApps()
        appCount = entries.size
        val userApps = entries.count { !it.isSystem }
        val systemApps = entries.size - userApps
        summary.text = "Найдено: $appCount приложений\nПользовательские: $userApps · Системные: $systemApps"
        preview.text = entries.joinToString("\n") { "• ${it.label}  (${it.version})" }
        csvToExport = buildCsv(entries)
        export.isEnabled = entries.isNotEmpty()
        if (entries.isEmpty()) {
            summary.text = "Не удалось получить список приложений с иконками запуска."
        }
    }

    private data class AppEntry(
        val label: String,
        val packageName: String,
        val version: String,
        val isSystem: Boolean
    )

    @Suppress("DEPRECATION")
    private fun collectLaunchableApps(): List<AppEntry> {
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = packageManager.queryIntentActivities(launcher, 0)
        val unique = linkedMapOf<String, AppEntry>()
        for (item in resolved) {
            val info = item.activityInfo?.applicationInfo ?: continue
            val packageName = info.packageName ?: continue
            if (unique.containsKey(packageName)) continue
            val label = packageManager.getApplicationLabel(info).toString()
            val version = try {
                packageManager.getPackageInfo(packageName, 0).versionName ?: "не указана"
            } catch (_: Exception) { "не удалось прочитать" }
            val system = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            unique[packageName] = AppEntry(label, packageName, version, system)
        }
        return unique.values.sortedBy { it.label.lowercase(Locale.ROOT) }
    }

    private fun csvEscape(value: String): String =
        "\"" + value.replace("\"", "\"\"") + "\""

    private fun buildCsv(entries: List<AppEntry>): String {
        val rows = mutableListOf("Название,Пакет,Версия,Тип")
        entries.forEach {
            rows += listOf(
                csvEscape(it.label),
                csvEscape(it.packageName),
                csvEscape(it.version),
                csvEscape(if (it.isSystem) "Системное" else "Пользовательское")
            ).joinToString(",")
        }
        return "\uFEFF" + rows.joinToString("\r\n")
    }

    private fun chooseExportLocation() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/csv"
            putExtra(Intent.EXTRA_TITLE, "prototip-app-inventory.csv")
        }
        try { startActivityForResult(intent, REQUEST_CREATE_FILE) }
        catch (_: Exception) {
            Toast.makeText(this, "Не удалось открыть выбор места сохранения.", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Deprecated Android callback retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_CREATE_FILE || resultCode != Activity.RESULT_OK) return
        val uri: Uri = data?.data ?: return
        val csv = csvToExport ?: return
        try {
            contentResolver.openOutputStream(uri)?.use { stream ->
                OutputStreamWriter(stream, Charsets.UTF_8).use { it.write(csv) }
            } ?: throw IllegalStateException("Output stream unavailable")
            Toast.makeText(this, "Список из $appCount приложений сохранён.", Toast.LENGTH_LONG).show()
        } catch (_: Exception) {
            Toast.makeText(this, "Не удалось сохранить файл. Попробуй другое место.", Toast.LENGTH_LONG).show()
        }
    }

    companion object { private const val REQUEST_CREATE_FILE = 8101 }
}
