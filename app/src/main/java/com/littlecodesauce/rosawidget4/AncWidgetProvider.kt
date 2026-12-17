package com.littlecodesauce.rosawidget4

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews

class AncWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            render(context, appWidgetManager, appWidgetId, null)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_SET_MODE) {
            val mode = intent.getStringExtra(EXTRA_MODE) ?: RosaBridge.MODE_ANC
            updateAll(context, mode)
            RosaBridge.request(context, mode)
        }

        super.onReceive(context, intent)
    }

    companion object {
        const val ACTION_SET_MODE = "com.littlecodesauce.rosawidget4.SET_MODE"
        const val EXTRA_MODE = "mode"
        const val EXTRA_STATUS = "status"

        private data class ModeButton(val mode: String, val viewId: Int)

        private val buttons = listOf(
            ModeButton(RosaBridge.MODE_NORMAL, R.id.btn_normal),
            ModeButton(RosaBridge.MODE_TRANSPARENCY, R.id.btn_transparency),
            ModeButton(RosaBridge.MODE_WIND, R.id.btn_wind),
            ModeButton(RosaBridge.MODE_ANC, R.id.btn_anc)
        )

        private val pendingFlags: Int =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }

        fun updateAll(context: Context, activeMode: String? = null, status: String? = null) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, AncWidgetProvider::class.java))

            for (id in ids) {
                render(context, manager, id, activeMode, status)
            }
        }

        private fun render(
            context: Context,
            manager: AppWidgetManager,
            appWidgetId: Int,
            activeMode: String?,
            status: String? = null
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_anc)
            views.setTextViewText(
                R.id.widget_status,
                status ?: activeMode?.let { "已选：${RosaBridge.label(it)}" } ?: "ROSESELSA"
            )

            buttons.forEachIndexed { index, button ->
                views.setOnClickPendingIntent(
                    button.viewId,
                    clickIntent(context, appWidgetId, button.mode, index)
                )

                val active = button.mode == activeMode
                views.setInt(
                    button.viewId,
                    "setBackgroundResource",
                    if (active) R.drawable.button_active_bg else R.drawable.button_bg
                )
                views.setInt(
                    button.viewId,
                    "setTextColor",
                    if (active) context.getColor(R.color.active_text) else context.getColor(R.color.button_text)
                )
            }

            manager.updateAppWidget(appWidgetId, views)
        }

        private fun clickIntent(
            context: Context,
            appWidgetId: Int,
            mode: String,
            index: Int
        ): PendingIntent {
            val intent = Intent(context, AncWidgetProvider::class.java).apply {
                action = ACTION_SET_MODE
                putExtra(EXTRA_MODE, mode)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }

            return PendingIntent.getBroadcast(
                context,
                appWidgetId * 10 + index,
                intent,
                pendingFlags
            )
        }
    }
}
