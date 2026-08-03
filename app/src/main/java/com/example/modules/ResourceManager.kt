package com.example.modules

import android.app.ActivityManager
import android.content.Context
import androidx.core.content.edit
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class PerformanceMode {
    BATTERY_SAVER, BALANCED, MAXIMUM
}

class ResourceManager(private val context: Context) {
    private val prefs = context.getSharedPreferences("performance_prefs", Context.MODE_PRIVATE)

    private val _performanceMode = MutableStateFlow(
        PerformanceMode.valueOf(prefs.getString("perf_mode", PerformanceMode.BALANCED.name) ?: PerformanceMode.BALANCED.name)
    )
    val performanceMode: StateFlow<PerformanceMode> = _performanceMode.asStateFlow()

    fun setPerformanceMode(mode: PerformanceMode) {
        _performanceMode.value = mode
        prefs.edit().putString("perf_mode", mode.name).apply()
   }

    fun getBatteryLevel(): Int {
        val batteryStatus: Intent? = IntentFilter(Intent.ACTION_BATTERY_CHANGED).let { ifilter ->
            context.registerReceiver(null, ifilter)
       }
        val level: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        return if (level != -1 && scale != -1) {
            (level * 100 / scale.toFloat()).toInt()
       } else -1
   }

    fun isLowRamDevice(): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        return activityManager.isLowRamDevice
   }
    
    fun getAvailableRAM(): Long {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        return memoryInfo.availMem / (1024 * 1024) // MB
   }
    
    fun getTotalRAM(): Long {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        return memoryInfo.totalMem / (1024 * 1024) // MB
   }

    fun shouldPauseWakeWord(): Boolean {
        val mode = _performanceMode.value
        val battery = getBatteryLevel()

        if (mode == PerformanceMode.BATTERY_SAVER) return true
        if (mode == PerformanceMode.BALANCED && battery > 0 && battery < 20) return true
        return false
   }
}
