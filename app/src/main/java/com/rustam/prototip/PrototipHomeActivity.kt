package com.rustam.prototip

import android.app.Activity
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextClock
import android.widget.TextView
import android.widget.Toast
import java.util.Locale
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

/** Optional native home screen. The user chooses it in Android's Home app settings. */
class PrototipHomeActivity : Activity() {
    private lateinit var appGrid: GridLayout
    private lateinit var search: EditText
    private lateinit var remoteStatus: TextView
    private var launchableApps: List<ResolveInfo> = emptyList()

    private val screenBackground = Color.rgb(16, 19, 22)
    private val panel = Color.rgb(29, 36, 39)
    private val accent = Color.rgb(200, 241, 105)
    private val foregroundColor = Color.rgb(239, 245, 239)
    private val muted = Color.rgb(155, 169, 164)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildShell()
        loadApps()
        refreshRemoteConfig()
    }

    override fun onResume() {
        super.onResume()
        if (::appGrid.isInitialized) loadApps()
    }

    private fun buildShell() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(18))
            setBackgroundColor(screenBackground)
        }
        root.addView(TextView(this).apply {
            text = "PROTOTIP OS"
            textSize = 25f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setTextColor(accent)
        })
        remoteStatus = TextView(this).apply {
            text = "PROTOTIP готов"
            textSize = 12f
            setTextColor(muted)
            setPadding(0, dp(4), 0, dp(10))
        }
        root.addView(remoteStatus)
        root.addView(TextClock(this).apply {
            format12Hour = "HH:mm"
            format24Hour = "HH:mm"
            textSize = 42f
            setTextColor(foregroundColor)
            setPadding(0, dp(8), 0, 0)
        })
        root.addView(TextClock(this).apply {
            format12Hour = "EEEE, d MMMM"
            format24Hour = "EEEE, d MMMM"
            textSize = 13f
            setTextColor(muted)
            setPadding(0, 0, 0, dp(16))
        })

        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(actionButton("ИИ онлайн") {
            startActivity(Intent(this, RemoteActivity::class.java))
        }, LinearLayout.LayoutParams(0, dp(46), 1f))
        actions.addView(actionButton("ИИ офлайн") {
            startActivity(Intent(this, LocalAiActivity::class.java))
        }, LinearLayout.LayoutParams(0, dp(46), 1f).apply { leftMargin = dp(8) })
        root.addView(actions)
        root.addView(actionButton("Управление телефоном") {
            startActivity(Intent(this, PrototipControlActivity::class.java))
        }, LinearLayout.LayoutParams(-1, dp(46)).apply { topMargin = dp(8) })

        search = EditText(this).apply {
            hint = "Найти приложение"
            textSize = 15f
            setSingleLine(true)
            setTextColor(foregroundColor)
            setHintTextColor(muted)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = rounded(panel, 16)
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { renderApps() }
                override fun afterTextChanged(s: Editable?) {}
            })
        }
        root.addView(search, LinearLayout.LayoutParams(-1, dp(48)).apply {
            topMargin = dp(16)
            bottomMargin = dp(10)
        })

        appGrid = GridLayout(this).apply { columnCount = 4 }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(appGrid)
        }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        root.addView(TextView(this).apply {
            text = "Это дополнительный экран «Домой». Текущий лаунчер Android не меняется, пока ты сам не выберешь PROTOTIP в настройках."
            textSize = 11f
            setTextColor(muted)
            setPadding(0, dp(10), 0, 0)
        })
        setContentView(root)
    }

    private fun refreshRemoteConfig() {
        remoteStatus.text = "Проверяю удалённые обновления…"
        Thread {
            var connection: HttpURLConnection? = null
            try {
                connection = (URL("https://raw.githubusercontent.com/rustam21057l-cell/PROTOTIP/prototip-os-foundation/launcher-config.json").openConnection() as HttpURLConnection).apply {
                    connectTimeout = 4000
                    readTimeout = 4000
                    requestMethod = "GET"
                    setRequestProperty("Cache-Control", "no-cache")
                }
                if (connection.responseCode != HttpURLConnection.HTTP_OK) throw IllegalStateException("Remote config unavailable")
                val payload = connection.inputStream.bufferedReader().use { it.readText() }
                val config = JSONObject(payload)
                val version = config.optString("version", "1")
                val announcement = config.optString("announcement", "").take(180)
                runOnUiThread {
                    if (!isFinishing && ::remoteStatus.isInitialized) {
                        remoteStatus.text = if (announcement.isBlank()) "Интерфейс актуален · v$version" else "$announcement · v$version"
                    }
                }
            } catch (_: Exception) {
                runOnUiThread {
                    if (!isFinishing && ::remoteStatus.isInitialized) remoteStatus.text = "Офлайн · основные функции доступны"
                }
            } finally {
                connection?.disconnect()
            }
        }.start()
    }
    @Suppress("DEPRECATION")
    private fun loadApps() {
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        launchableApps = packageManager.queryIntentActivities(query, 0)
            .filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.ROOT) }
        renderApps()
    }

    private fun renderApps() {
        if (!::appGrid.isInitialized) return
        appGrid.removeAllViews()
        val needle = if (::search.isInitialized) search.text.toString().trim() else ""
        val filtered = launchableApps.filter {
            it.loadLabel(packageManager).toString().contains(needle, ignoreCase = true)
        }
        filtered.forEach { info ->
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(3), dp(8), dp(3), dp(8))
                background = rounded(Color.TRANSPARENT, 14)
                isClickable = true
                isFocusable = true
                setOnClickListener { launch(info) }
            }
            tile.addView(ImageView(this).apply {
                setImageDrawable(info.loadIcon(packageManager))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }, LinearLayout.LayoutParams(dp(42), dp(42)))
            tile.addView(TextView(this).apply {
                text = info.loadLabel(packageManager)
                textSize = 11f
                setTextColor(foregroundColor)
                gravity = Gravity.CENTER
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
                setPadding(0, dp(5), 0, 0)
            }, LinearLayout.LayoutParams(-1, dp(34)))
            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = dp(92)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
            appGrid.addView(tile, params)
        }
        if (filtered.isEmpty()) {
            appGrid.addView(TextView(this).apply {
                text = if (needle.isBlank()) "Не удалось получить список приложений." else "Ничего не найдено."
                setTextColor(muted)
                textSize = 14f
                setPadding(dp(8), dp(18), dp(8), dp(18))
            }, GridLayout.LayoutParams().apply { columnSpec = GridLayout.spec(0, 4) })
        }
    }

    private fun launch(info: ResolveInfo) {
        val activity = info.activityInfo ?: return
        val intent = Intent(Intent.ACTION_MAIN).apply {
            setClassName(activity.packageName, activity.name)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "Не удалось открыть приложение.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun actionButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(screenBackground)
            setBackground(rounded(accent, 14))
            setOnClickListener { action() }
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}