package com.example.schedulewidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews

class ScheduleWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_layout)
            
            val text = "Сегодня:\n\n" +
                       "08:00  Математика\n" +
                       "09:45  Физика\n" +
                       "11:30  История"

            views.setTextViewText(R.id.widget_text, text)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
