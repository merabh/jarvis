package com.example.modules

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.util.DisplayMetrics
import android.util.Log
import android.view.WindowManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class ScreenCaptureManager(private val context: Context) {
    private val projectionManager = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null

    companion object {
        var resultData: Intent? = null
        var resultCode: Int = 0
        var isPermissionGranted = false
    }

    fun getScreenCaptureIntent(): Intent {
        return projectionManager.createScreenCaptureIntent()
    }

    fun setProjectionData(code: Int, data: Intent) {
        resultCode = code
        resultData = data
        isPermissionGranted = true
    }
    
    fun clearProjectionData() {
        resultCode = 0
        resultData = null
        isPermissionGranted = false
        stopCapture()
    }

    @SuppressLint("WrongConstant")
    suspend fun captureScreen(): Bitmap? {
        if (!isPermissionGranted || resultData == null) {
            Log.e("ScreenCapture", "Permission not granted or resultData is null")
            return null
        }

        try {
            if (mediaProjection == null) {
                mediaProjection = projectionManager.getMediaProjection(resultCode, resultData!!)
            }

            val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.getRealMetrics(metrics)

            val width = metrics.widthPixels
            val height = metrics.heightPixels
            val density = metrics.densityDpi

            // Setup ImageReader
            imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)

            virtualDisplay = mediaProjection?.createVirtualDisplay(
                "JarvisScreenCapture",
                width, height, density,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                imageReader?.surface,
                null, null
            )

            // Wait a moment for the display to render the first frame
            delay(500)

            val image = imageReader?.acquireLatestImage()
            if (image != null) {
                val planes = image.planes
                val buffer = planes[0].buffer
                val pixelStride = planes[0].pixelStride
                val rowStride = planes[0].rowStride
                val rowPadding = rowStride - pixelStride * width

                val bitmap = Bitmap.createBitmap(
                    width + rowPadding / pixelStride,
                    height,
                    Bitmap.Config.ARGB_8888
                )
                bitmap.copyPixelsFromBuffer(buffer)
                image.close()
                
                // Crop the padding
                val croppedBitmap = Bitmap.createBitmap(bitmap, 0, 0, width, height)
                
                // Downscale for API efficiency
                val scaledWidth = (width * 0.5f).toInt()
                val scaledHeight = (height * 0.5f).toInt()
                val scaledBitmap = Bitmap.createScaledBitmap(croppedBitmap, scaledWidth, scaledHeight, true)
                
                return scaledBitmap
            }
        } catch (e: Exception) {
            Log.e("ScreenCapture", "Failed to capture screen", e)
        } finally {
            // We keep mediaProjection alive, but release virtual display and reader to save resources
            virtualDisplay?.release()
            imageReader?.close()
            virtualDisplay = null
            imageReader = null
        }
        
        return null
    }

    fun stopCapture() {
        virtualDisplay?.release()
        imageReader?.close()
        mediaProjection?.stop()
        mediaProjection = null
        virtualDisplay = null
        imageReader = null
    }
}
