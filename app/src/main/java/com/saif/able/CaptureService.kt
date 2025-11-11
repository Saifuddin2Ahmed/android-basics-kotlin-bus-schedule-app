package com.saif.able

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.util.Log
import android.util.Size
import androidx.core.app.NotificationCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class CaptureService : Service() {

    private val handlerThread = HandlerThread("AbleCaptureThread")
    private var imageReader: ImageReader? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var processed = false
    private val handler by lazy { Handler(handlerThread.looper) }

    override fun onCreate() {
        super.onCreate()
        handlerThread.start()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, createNotification())
        val projection = MediaProjectionHolder.acquireProjection(this)
        if (projection == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        captureOnce(projection)
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        releaseResources()
        handlerThread.quitSafely()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotification(): Notification {
        val channelId = NOTIFICATION_CHANNEL_ID
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            manager.createNotificationChannel(channel)
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_message))
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun captureOnce(mediaProjection: MediaProjection) {
        val displaySize = getDisplaySize()
        val width = displaySize.width
        val height = displaySize.height
        val density = resources.displayMetrics.densityDpi

        imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
        virtualDisplay = mediaProjection.createVirtualDisplay(
            "AbleVirtualDisplay",
            width,
            height,
            density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader?.surface,
            null,
            handler
        )

        imageReader?.setOnImageAvailableListener({ reader ->
            if (processed) return@setOnImageAvailableListener
            val image = reader.acquireLatestImage() ?: return@setOnImageAvailableListener
            processed = true
            val bitmap = image.use { it.toBitmap() }
            if (bitmap != null) {
                processBitmap(bitmap)
            } else {
                launchResultActivity("")
                finishCapture()
            }
        }, handler)
    }

    private fun processBitmap(bitmap: Bitmap) {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val inputImage = InputImage.fromBitmap(bitmap, 0)
        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                launchResultActivity(visionText.text)
            }
            .addOnFailureListener { error ->
                Log.e(TAG, "Text recognition failed", error)
                launchResultActivity("")
            }
            .addOnCompleteListener {
                recognizer.close()
                bitmap.recycle()
                finishCapture()
            }
    }

    private fun launchResultActivity(text: String) {
        val resultIntent = Intent(this, ResultActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(ResultActivity.EXTRA_RECOGNIZED_TEXT, text)
        }
        startActivity(resultIntent)
    }

    private fun finishCapture() {
        releaseResources()
        stopSelf()
    }

    private fun releaseResources() {
        MediaProjectionHolder.releaseProjection()
        virtualDisplay?.release()
        virtualDisplay = null
        imageReader?.setOnImageAvailableListener(null, null)
        imageReader?.close()
        imageReader = null
        processed = false
    }

    private fun getDisplaySize(): Size {
        val metrics = resources.displayMetrics
        return Size(metrics.widthPixels, metrics.heightPixels)
    }

    private fun Image.toBitmap(): Bitmap? {
        val plane = planes.firstOrNull() ?: return null
        val buffer = plane.buffer
        val pixelStride = plane.pixelStride
        val rowStride = plane.rowStride
        val rowPadding = rowStride - pixelStride * width
        val bitmap = Bitmap.createBitmap(width + rowPadding / pixelStride, height, Bitmap.Config.ARGB_8888)
        bitmap.copyPixelsFromBuffer(buffer)
        return Bitmap.createBitmap(bitmap, 0, 0, width, height)
    }

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val NOTIFICATION_CHANNEL_ID = "able_capture"
        private const val TAG = "CaptureService"
    }
}
