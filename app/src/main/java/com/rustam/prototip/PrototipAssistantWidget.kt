package com.rustam.prototip

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.widget.RemoteViews

/** Home-screen widget with real app launch actions and current battery reading. */
class PrototipAssistantWidget : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        widgetIds: IntArray
    ) {
        val battery = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = battery?.getIntExtra("level", -1) ?: -1
        val scale = battery?.getIntExtra("scale", 100) ?: 100
        val percent = if (level >= 0 && scale > 0) (level * 100 / scale) else -1

        widgetIds.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_prototip_assistant)
            views.setTextViewText(
                R.id.widget_battery,
                if (percent >= 0) "Батарея: $percent%" else "Батарея: нет данных"
            )
            views.setOnClickPendingIntent(
                R.id.widget_open_chat,
                activityIntent(context, MainActivity::class.java, 4101)
            )
            views.setOnClickPendingIntent(
                R.id.widget_open_control,
                activityIntent(context, PrototipControlActivity::class.java, 4102)
            )
            views.setOnClickPendingIntent(
                R.id.widget_battery,
                activityIntent(context, PrototipControlActivity::class.java, 4103)
            )
            manager.updateAppWidget(id, views)
        }
    }

    private fun activityIntent(
        context: Context,
        target: Class<*>,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, target).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}