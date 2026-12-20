package dev.nicholasnamle.just_balance

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.text.format.DateUtils
import android.widget.RemoteViews

/** Home screen widget: the number, and when it last changed. */
class BalanceWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        manager.updateAppWidget(ids, render(context))
    }

    companion object {
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, BalanceWidget::class.java))
            if (ids.isNotEmpty()) manager.updateAppWidget(ids, render(context))
        }

        private fun render(context: Context): RemoteViews {
            val ledger = Store.get(context).ledger()
            val status = when {
                ledger.balanceCents == null -> context.getString(R.string.widget_set_up)
                !AlertListener.isAllowed(context) -> context.getString(R.string.widget_not_watching)
                else -> {
                    val at = ledger.updatedAt!!
                    val flags = DateUtils.FORMAT_ABBREV_ALL or
                        if (DateUtils.isToday(at)) DateUtils.FORMAT_SHOW_TIME else DateUtils.FORMAT_SHOW_DATE
                    context.getString(R.string.widget_updated, DateUtils.formatDateTime(context, at, flags))
                }
            }
            val open = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
            )
            return RemoteViews(context.packageName, R.layout.balance_widget).apply {
                setTextViewText(R.id.balance, ledger.balanceCents?.let(::formatCents) ?: "$ —")
                setTextViewText(R.id.status, status)
                setOnClickPendingIntent(R.id.root, open)
            }
        }
    }
}
