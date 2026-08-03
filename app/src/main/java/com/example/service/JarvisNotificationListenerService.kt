package com.example.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.modules.AppNotification
import com.example.modules.NotificationRepository

class JarvisNotificationListenerService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        sbn?.let {
            val notification = it.notification
            val extras = notification.extras
            
            // Ignore ongoing (non-dismissible) notifications like background services
            if (notification.flags and Notification.FLAG_ONGOING_EVENT != 0) {
                return
            }

            val title = extras.getString(Notification.EXTRA_TITLE) ?: ""
            val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
            
            if (title.isBlank() && text.isBlank()) return
            
            val pm = applicationContext.packageManager
            val appName = try {
                val appInfo = pm.getApplicationInfo(it.packageName, 0)
                pm.getApplicationLabel(appInfo).toString()
            } catch (e: Exception) {
                it.packageName
            }
            
            val appNotification = AppNotification(
                id = "${it.packageName}_${it.id}",
                appName = appName,
                title = title,
                content = text,
                timestamp = it.postTime
            )
            
            Log.d("JarvisNotification", "Received: $appName - $title: $text")
            NotificationRepository.addNotification(appNotification)
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        sbn?.let {
            val id = "${it.packageName}_${it.id}"
            NotificationRepository.removeNotification(id)
        }
    }
}
