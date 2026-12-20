package dev.nicholasnamle.just_balance

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.service.notification.NotificationListenerService
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        val store = Store.get(this)
        val channel = MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "just_balance")
        store.onChange = { runOnUiThread { channel.invokeMethod("changed", null) } }
        channel.setMethodCallHandler { call, result ->
            when (call.method) {
                "ledger" -> result.success(ledgerMap(store.ledger()))
                "setBalance" -> {
                    store.setBalance(
                        call.argument<Number>("cents")!!.toLong(),
                        call.argument<String>("note").orEmpty(),
                    )
                    result.success(null)
                }
                "openAccessSettings" -> {
                    openAccessSettings()
                    result.success(null)
                }
                else -> result.notImplemented()
            }
        }
    }

    override fun cleanUpFlutterEngine(flutterEngine: FlutterEngine) {
        Store.get(this).onChange = null
        super.cleanUpFlutterEngine(flutterEngine)
    }

    override fun onResume() {
        super.onResume()
        // Some phones stop background services. Opening the app starts ours again.
        if (AlertListener.isAllowed(this)) {
            NotificationListenerService.requestRebind(AlertListener.component(this))
        }
        BalanceWidget.refresh(this)
    }

    private fun ledgerMap(ledger: Ledger) = mapOf(
        "balanceCents" to ledger.balanceCents,
        "updatedAt" to ledger.updatedAt,
        "watching" to AlertListener.isAllowed(this),
        "entries" to ledger.newestFirst.map {
            mapOf("at" to it.at, "kind" to it.kind, "cents" to it.cents, "text" to it.text)
        },
    )

    private fun openAccessSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                startActivity(
                    Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).putExtra(
                        Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                        AlertListener.component(this).flattenToString(),
                    ),
                )
                return
            } catch (_: ActivityNotFoundException) {
                // Fall through to the general list.
            }
        }
        startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    }
}
