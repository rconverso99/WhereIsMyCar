package com.riccardoconverso.whereismycar.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.riccardoconverso.whereismycar.R

/**
 * Widget home screen: un solo "bottone" che apre [WidgetParkActivity] (dialog
 * trasparente) per scegliere l'auto e salvare la posizione.
 *
 * Scelta: `AppWidgetProvider` + `RemoteViews` (non Glance). Il widget è un
 * singolo bottone, quindi RemoteViews è più semplice, non aggiunge dipendenze e
 * non introduce rischi di compatibilità con il built-in Kotlin di AGP 9.
 */
class CarWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { widgetId -> updateWidget(context, appWidgetManager, widgetId) }
    }

    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        widgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_car)
        views.setOnClickPendingIntent(R.id.widget_root, parkActivityPendingIntent(context))
        appWidgetManager.updateAppWidget(widgetId, views)
    }

    private fun parkActivityPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, WidgetParkActivity::class.java)
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }
}
