package com.example.schedulewidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

class ScheduleWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            
            // 1. Узнаем, какой сегодня день недели на русском
            val today = LocalDate.now().dayOfWeek.getDisplayName(TextStyle.FULL, Locale("ru"))
            val capitalizedDay = today.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("ru")) else it.toString() }

            // 2. ВАШЕ РАСПИСАНИЕ (можете менять как угодно)
            val scheduleMap = mapOf(
                "Понедельник" to "08:30 - 10:00  Математика\n10:15 - 11:45  Физика\n12:30 - 14:00  История",
                "Вторник" to "08:30 - 10:00  Информатика\n10:15 - 11:45  Русский язык",
                "Среда" to "08:30 - 10:00  Химия\n10:15 - 11:45  Биология",
                "Четверг" to "08:30 - 10:00  Английский\n10:15 - 11:45  Литература",
                "Пятница" to "08:30 - 10:00  Физкультура\n10:15 - 11:45  География",
                "Суббота" to "Выходной! Отдыхаем 🎉",
                "Воскресенье" to "Выходной! Отдыхаем 🎉"
            )

            // 3. Берем расписание на сегодня
            val todaySchedule = scheduleMap[capitalizedDay] ?: "Пар нет"
            val finalText = "$capitalizedDay\n\n$todaySchedule"

            // 4. Рисуем виджет
            val views = RemoteViews(context.packageName, R.layout.widget_layout)
            views.setTextViewText(R.id.widget_text, finalText)

            // 5. Делаем так, чтобы при нажатии виджет обновлялся вручную
            val intent = Intent(context, ScheduleWidget::class.java)
            intent.action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, appWidgetIds)
            val pendingIntent = PendingIntent.getBroadcast(
                context, 0, intent, 
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_text, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
