package com.example.schedulewidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

data class Lesson(val num: Int, val start: String, val end: String, val name: String)

class ScheduleWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            
            val nowDate = LocalDate.now()
            val dayOfWeek = nowDate.dayOfWeek
            val today = dayOfWeek.getDisplayName(TextStyle.FULL, Locale("ru"))
            val capitalizedDay = today.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("ru")) else it.toString() }

            // --- 1. РАСПИСАНИЕ ПАР ---
            val scheduleMap = mapOf(
                "Понедельник" to listOf(
                    Lesson(3, "12:20", "13:50", "Математика"),
                    Lesson(4, "14:10", "15:40", "ОБЗР")
                ),
                "Вторник" to listOf(
                    Lesson(2, "10:20", "11:50", "География"),
                    Lesson(3, "12:20", "13:50", "Физ-ра"),
                    Lesson(4, "14:10", "15:40", "Хим.-2 физ-1"),
                    Lesson(5, "16:00", "17:30", "Хим.-2 физ-1")
                ),
                "Среда" to listOf(
                    Lesson(1, "08:30", "10:00", "Химия"),
                    Lesson(2, "10:20", "11:50", "Рус яз"),
                    Lesson(3, "12:20", "13:50", "Математика"),
                    Lesson(4, "14:10", "15:40", "Литература")
                ),
                "Четверг" to listOf(
                    Lesson(1, "08:30", "09:30", "Общество"),
                    Lesson(2, "09:50", "10:50", "Математика"),
                    Lesson(3, "11:10", "12:10", "час с куратора"),
                    Lesson(4, "12:20", "13:50", "Физика")
                ),
                "Пятница" to listOf(
                    Lesson(1, "08:30", "10:00", "Ин яз"),
                    Lesson(2, "10:20", "11:50", "ОПД"),
                    Lesson(3, "12:20", "13:50", "История"),
                    Lesson(4, "14:10", "15:40", "Информат."),
                    Lesson(5, "16:00", "17:30", "Математика")
                ),
                "Суббота" to listOf(
                    Lesson(1, "08:30", "09:30", "Физика"),
                    Lesson(2, "09:45", "10:45", "Ин яз")
                ),
                "Воскресенье" to emptyList()
            )

            val todayLessons = scheduleMap[capitalizedDay] ?: emptyList()
            
            // Формируем текст пар
            val textBuilder = StringBuilder("$capitalizedDay\n\n")
            var timeLeftMessage = ""

            if (todayLessons.isEmpty()) {
                textBuilder.append("Выходной! Отдыхаем 🎉")
            } else {
                val now = LocalTime.now()
                val formatter = DateTimeFormatter.ofPattern("HH:mm")
                var isLessonNow = false

                for (lesson in todayLessons) {
                    textBuilder.append("${lesson.num}. ${lesson.start}-${lesson.end} ${lesson.name}\n")
                    val startTime = LocalTime.parse(lesson.start, formatter)
                    val endTime = LocalTime.parse(lesson.end, formatter)

                    if (now.isAfter(startTime) && now.isBefore(endTime)) {
                        isLessonNow = true
                        val minutesLeft = Duration.between(now, endTime).toMinutes()
                        timeLeftMessage = "⏳ Идет ${lesson.num}-я пара!\nДо конца: $minutesLeft мин."
                    }
                }

                if (!isLessonNow) {
                    for (lesson in todayLessons) {
                        val startTime = LocalTime.parse(lesson.start, formatter)
                        if (now.isBefore(startTime)) {
                            val minutesUntil = Duration.between(now, startTime).toMinutes()
                            timeLeftMessage = "☕ Перемена\nДо ${lesson.num}-й пары: $minutesUntil мин."
                            break
                        }
                    }
                }
            }

            val finalText = if (timeLeftMessage.isNotEmpty()) {
                textBuilder.toString() + "\n" + timeLeftMessage
            } else {
                textBuilder.toString()
            }

            // --- 2. РАСПИСАНИЕ АВТОБУСА ---
            // Будни (Пн-Пт)
            val busWeekdays = listOf(
                "07:20", "07:45", "08:35", "09:00", "09:50", "10:15", "11:05", "11:30", 
                "12:20", "12:45", "13:35", "14:00", "14:50", "15:15", "16:05", "16:30", "17:20", "17:45"
            )
            // Выходные (Сб-Вс) - самая правая колонка
            val busWeekends = listOf(
                "06:55", "08:10", "09:25", "10:40", "11:55", "13:10", "14:25", "15:40", "16:55", "18:10"
            )

            val currentBuses = if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
                busWeekends
            } else {
                busWeekdays
            }

            val nowTime = LocalTime.now()
            val formatter = DateTimeFormatter.ofPattern("HH:mm")
            var nextBusMinutes = "--"

            // Ищем ближайший автобус
            for (busTimeStr in currentBuses) {
                val busTime = LocalTime.parse(busTimeStr, formatter)
                if (busTime.isAfter(nowTime)) {
                    val diff = Duration.between(nowTime, busTime).toMinutes()
                    nextBusMinutes = diff.toString()
                    break
                }
            }

            // --- 3. ОТРИСОВКА ВИДЖЕТА ---
            val views = RemoteViews(context.packageName, R.layout.widget_layout)
            views.setTextViewText(R.id.widget_text, finalText)
            views.setTextViewText(R.id.widget_bus_time, nextBusMinutes)

            // Обновление по нажатию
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
