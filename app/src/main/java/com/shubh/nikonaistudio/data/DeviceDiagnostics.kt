package com.shubh.nikonaistudio.data

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.os.StatFs
import com.shubh.nikonaistudio.BuildConfig
import java.util.Locale

/** Snapshot of the facts needed to diagnose on-device behaviour. */
data class DeviceInfo(
    val manufacturer: String,
    val model: String,
    val device: String,
    val androidRelease: String,
    val sdkInt: Int,
    val abis: String,
    val screen: String,
    val totalRamMb: Long,
    val availableRamMb: Long,
    val appHeapLimitMb: Long,
    val lowMemory: Boolean,
    val freeStorageMb: Long,
    val thermalStatus: String,
    val appVersion: String,
)

object DeviceDiagnostics {
    fun collect(context: Context): DeviceInfo {
        val activityManager = context.getSystemService(ActivityManager::class.java)
        val memoryInfo = ActivityManager.MemoryInfo().also { info ->
            activityManager?.getMemoryInfo(info)
        }
        val powerManager = context.getSystemService(PowerManager::class.java)
        val metrics = context.resources.displayMetrics
        val statFs = runCatching { StatFs(context.filesDir.absolutePath) }.getOrNull()

        return DeviceInfo(
            manufacturer = Build.MANUFACTURER.orEmpty(),
            model = Build.MODEL.orEmpty(),
            device = Build.DEVICE.orEmpty(),
            androidRelease = Build.VERSION.RELEASE.orEmpty(),
            sdkInt = Build.VERSION.SDK_INT,
            abis = Build.SUPPORTED_ABIS.joinToString(", "),
            screen = "${metrics.widthPixels}x${metrics.heightPixels} @ ${metrics.densityDpi} dpi",
            totalRamMb = memoryInfo.totalMem / MIB,
            availableRamMb = memoryInfo.availMem / MIB,
            appHeapLimitMb = Runtime.getRuntime().maxMemory() / MIB,
            lowMemory = memoryInfo.lowMemory,
            freeStorageMb = (statFs?.availableBytes ?: 0L) / MIB,
            thermalStatus = thermalLabel(powerManager?.currentThermalStatus),
            appVersion = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
        )
    }

    private fun thermalLabel(status: Int?): String = when (status) {
        PowerManager.THERMAL_STATUS_NONE -> "None"
        PowerManager.THERMAL_STATUS_LIGHT -> "Light"
        PowerManager.THERMAL_STATUS_MODERATE -> "Moderate"
        PowerManager.THERMAL_STATUS_SEVERE -> "Severe"
        PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
        PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergency"
        PowerManager.THERMAL_STATUS_SHUTDOWN -> "Shutdown"
        else -> "Unknown"
    }

    private const val MIB = 1024L * 1024L

    fun format(info: DeviceInfo): String = buildString {
        appendLine("App: ${info.appVersion}")
        appendLine("Device: ${info.manufacturer} ${info.model} (${info.device})")
        appendLine("Android: ${info.androidRelease} (API ${info.sdkInt})")
        appendLine("ABIs: ${info.abis}")
        appendLine("Screen: ${info.screen}")
        appendLine("RAM total: ${info.totalRamMb} MB")
        appendLine("RAM available: ${info.availableRamMb} MB")
        appendLine("App heap limit: ${info.appHeapLimitMb} MB")
        appendLine("Low memory: ${info.lowMemory}")
        appendLine("Free app storage: ${info.freeStorageMb} MB")
        appendLine("Thermal status: ${info.thermalStatus}")
    }.trimEnd()

    fun formatNumber(value: Long): String = String.format(Locale.US, "%,d", value)
}
