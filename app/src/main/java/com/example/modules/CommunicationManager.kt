package com.example.modules

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import android.util.Log

class CommunicationManager(private val context: Context) {
    fun openDialer(numberOrName: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                if (numberOrName.all { it.isDigit() || it == '+' }) {
                    data = Uri.parse("tel:$numberOrName")
                }
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e("CommunicationManager", "Error opening dialer", e)
        }
    }
    
    fun sendSMS(numberOrName: String, message: String) {
        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                // If it looks like a number, pre-fill it. Otherwise, let user choose.
                if (numberOrName.all { it.isDigit() || it == '+' || it == ' ' || it == '-' }) {
                    data = Uri.parse("smsto:$numberOrName")
                } else {
                    data = Uri.parse("smsto:")
                    // We don't have a contact matcher yet, so just open SMS app with text
                }
                putExtra("sms_body", message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e("CommunicationManager", "Error opening SMS app", e)
        }
    }
}
