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
            
            // 1. Узнаем, какой сегодня день недели
            val today = LocalDate.now().dayOfWeek.getDisplayName(TextStyle.FULL, Locale("ru"))
            val capitalizedDay = today.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("ru")) else it.toString() }

            // 2. ВАШЕ РАСПИСАНИЕ (время указано точно по вашим звонкам)
            val scheduleMap = mapOf(
                "Понедельник" to "1. 08:30-10:00 Математика\n2. 10:20-11:50 Математика\n3. 12:20-13:50 ОБЗР",
                "Вторник" to "1. 08:30-10:00 География\n2. 10:20-11:50 География\n3. 12:20-13:50 Хим.-2 физ-1",
                "Среда" to "1. 08:30-10:00 Химия\n2. 10:20-11:50 Рус. яз\n3. 12:20-13:50 Литература",
                "Четверг" to "1. 08:30-09:30 Литература\n2. 09:50-10:50 Информатика", // Тут по часу, как вы и сказали
                "Пятница" to "1. 08:30-10:00 Ин. яз\n2. 10:20-11:50 ОПД\n3. 12:20-13:50 История",
                "Суббота" to "1. 08:30-09:30 Физика\n2. 09:45-10:45 Ин. яз", // Тут тоже по часу
                "Воскресенье" to "Выходной! Отдыхаем 🎉"
            )

            // 3. Берем расписание на сегодня
            val todaySchedule = scheduleMap[capitalizedDay] ?: "Пар нет"
            val finalText = "$capitalizedDay\n\n$todaySchedule"

            // 4. Рисуем виджет
            val views = RemoteViews(context.packageName, R.layout.widget_layout)
            views.setTextViewText(R.id.widget_text, finalText)

            // 5. Обновление при нажатии на виджет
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
