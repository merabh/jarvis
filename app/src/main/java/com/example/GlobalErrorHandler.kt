package com.example

import android.util.Log

class GlobalErrorHandler : Thread.UncaughtExceptionHandler {
    private val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()

    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        Log.e("JarvisErrorHandler", "CRITICAL FAILURE in thread ${thread.name}", throwable)
        
        // Log to local file/db if needed here
        
        defaultHandler?.uncaughtException(thread, throwable)
    }

    companion object {
        fun initialize() {
            Thread.setDefaultUncaughtExceptionHandler(GlobalErrorHandler())
        }
    }
}
