package com.example.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.abs

enum class ChargeSource(val label: String) {
    AC("Fast AC"),
    USB("USB"),
    WIRELESS("Wireless"),
    DOCK("Dock"),
    NONE("Battery")
}

data class BatteryTelemetry(
    val levelPercent: Int = 85,
    val isCharging: Boolean = false,
    val isFull: Boolean = false,
    val chargeSource: ChargeSource = ChargeSource.NONE,
    val temperatureCelsius: Float = 28.0f,
    val voltageVolts: Float = 4.1f,
    val estimatedWatts: Float? = null
)

object ChargingEventBus {
    val isPowerConnected = kotlinx.coroutines.flow.MutableStateFlow<Boolean?>(null)
}

class BatteryTelemetryMonitor(private val context: Context) {

    fun observeBattery(): Flow<BatteryTelemetry> = callbackFlow {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager

        fun readIntent(intent: Intent?): BatteryTelemetry {
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val percent = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 0

            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
            val isCharging = plugged != 0 ||
                status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            val isFull = status == BatteryManager.BATTERY_STATUS_FULL

            val source = when {
                (plugged and BatteryManager.BATTERY_PLUGGED_AC) != 0 -> ChargeSource.AC
                (plugged and BatteryManager.BATTERY_PLUGGED_WIRELESS) != 0 -> ChargeSource.WIRELESS
                (plugged and BatteryManager.BATTERY_PLUGGED_DOCK) != 0 -> ChargeSource.DOCK
                (plugged and BatteryManager.BATTERY_PLUGGED_USB) != 0 -> ChargeSource.USB
                isCharging -> ChargeSource.AC
                else -> ChargeSource.NONE
            }

            val tempTenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 280) ?: 280
            val tempC = tempTenths / 10f

            val voltageMv = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4000) ?: 4000
            val voltageV = if (voltageMv > 100) voltageMv / 1000f else voltageMv.toFloat()

            val currentMicroAmps = runCatching {
                batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
            }.getOrNull()

            val watts = if (isCharging && currentMicroAmps != null &&
                currentMicroAmps != Int.MIN_VALUE && currentMicroAmps != 0
            ) {
                val amps = abs(currentMicroAmps) / 1_000_000f
                val computed = amps * voltageV
                if (computed in 0.5f..150f) computed else null
            } else {
                null
            }

            return BatteryTelemetry(
                levelPercent = percent.coerceIn(0, 100),
                isCharging = isCharging,
                isFull = isFull,
                chargeSource = source,
                temperatureCelsius = tempC,
                voltageVolts = voltageV,
                estimatedWatts = watts
            )
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }

        val initialSticky = ContextCompat.registerReceiver(
            context,
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        trySend(readIntent(initialSticky))

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                when (intent?.action) {
                    Intent.ACTION_BATTERY_CHANGED -> trySend(readIntent(intent))
                    Intent.ACTION_POWER_CONNECTED -> {
                        val sticky = ContextCompat.registerReceiver(
                            context,
                            null,
                            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                            ContextCompat.RECEIVER_NOT_EXPORTED
                        )
                        trySend(readIntent(sticky).copy(isCharging = true))
                    }
                    Intent.ACTION_POWER_DISCONNECTED -> {
                        val sticky = ContextCompat.registerReceiver(
                            context,
                            null,
                            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                            ContextCompat.RECEIVER_NOT_EXPORTED
                        )
                        trySend(readIntent(sticky).copy(isCharging = false, chargeSource = ChargeSource.NONE))
                    }
                }
            }
        }

        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }.distinctUntilChanged()
}
