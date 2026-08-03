package com.example.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.BroadcastReceiver
import android.content.Context
import android.os.Build
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Path
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class JarvisAccessibilityService : AccessibilityService() {

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                "com.example.ACTION_CLICK_TEXT" -> {
                    val text = intent.getStringExtra("text") ?: return
                    clickElementByText(text)
                }
                "com.example.ACTION_SCROLL_DOWN" -> {
                    scrollDown()
                }
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    }

    override fun onInterrupt() {
        Log.d("JarvisAccessibility", "Accessibility Service Interrupted")
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d("JarvisAccessibility", "Accessibility Service Connected")
        val filter = IntentFilter().apply {
            addAction("com.example.ACTION_CLICK_TEXT")
            addAction("com.example.ACTION_SCROLL_DOWN")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            registerReceiver(receiver, filter)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(receiver)
    }

    private fun clickElementByText(text: String) {
        val rootNode = rootInActiveWindow ?: return
        val nodes = rootNode.findAccessibilityNodeInfosByText(text)
        
        for (node in nodes) {
            var clickableNode: AccessibilityNodeInfo? = node
            while (clickableNode != null) {
                if (clickableNode.isClickable) {
                    clickableNode.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    Log.d("JarvisAccessibility", "Clicked element containing: $text")
                    return
                }
                clickableNode = clickableNode.parent
            }
        }
        Log.d("JarvisAccessibility", "Could not find clickable element for text: $text")
    }
    
    private fun scrollDown() {
        val displayMetrics = resources.displayMetrics
        val middleX = displayMetrics.widthPixels / 2f
        val startY = displayMetrics.heightPixels * 0.8f
        val endY = displayMetrics.heightPixels * 0.2f

        val path = Path()
        path.moveTo(middleX, startY)
        path.lineTo(middleX, endY)

        val gestureBuilder = GestureDescription.Builder()
        gestureBuilder.addStroke(GestureDescription.StrokeDescription(path, 0, 500))
        dispatchGesture(gestureBuilder.build(), null, null)
        Log.d("JarvisAccessibility", "Performed scroll down gesture")
    }
}
