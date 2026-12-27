package com.dayora.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.dayora.app.R
import com.dayora.app.core.calendar.JalaliDate
import com.dayora.app.data.local.DayoraDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class DayoraWidgetReceiver : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val todayIso = LocalDate.now().toString()
        val jalaliToday = JalaliDate.today().format(isPersian = false)

        CoroutineScope(Dispatchers.IO).launch {
            val tasks = DayoraDatabase.getInstance(context).taskDao().getAllOnce()
                .filter { it.dateIso == todayIso }
            val completed = tasks.count { it.isCompleted }
            val remaining = tasks.size - completed
            val pct = if (tasks.isEmpty()) 0 else (completed * 100) / tasks.size

            appWidgetIds.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_dayora_today).apply {
                    setTextViewText(R.id.widget_date, "$jalaliToday  •  $pct%")
                    setTextViewText(
                        R.id.widget_summary,
                        "$completed completed • $remaining remaining"
                    )
                }
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }
}
