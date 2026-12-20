package dev.nicholasnamle.just_balance

import android.app.Notification
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/** Runs in the background. Reads alerts from the CommBank app and ignores every other app. */
class AlertListener : NotificationListenerService() {

    override fun onListenerConnected() {
        // Pick up alerts that arrived while we weren't running and are still on screen.
        activeNotifications?.forEach(::save)
        BalanceWidget.refresh(this)
    }

    override fun onListenerDisconnected() = BalanceWidget.refresh(this)

    override fun onNotificationPosted(sbn: StatusBarNotification) = save(sbn)

    private fun save(sbn: StatusBarNotification) {
        if (sbn.packageName != COMMBANK) return
        val notification = sbn.notification
        if (notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        val extras = notification.extras
        val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString()?.trim()
        if (!text.isNullOrEmpty()) Store.get(this).addAlert(sbn.key, sbn.postTime, text)
    }

    companion object {
        const val COMMBANK = "com.commbank.netbank"

        fun component(context: Context) = ComponentName(context, AlertListener::class.java)

        fun isAllowed(context: Context): Boolean =
            context.getSystemService(NotificationManager::class.java)
                .isNotificationListenerAccessGranted(component(context))
    }
}
