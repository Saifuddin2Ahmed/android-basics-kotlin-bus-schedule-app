package com.saif.able

import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager

object MediaProjectionHolder {
    @Volatile
    private var storedIntent: Intent? = null

    @Volatile
    private var storedResultCode: Int? = null

    @Volatile
    private var storedProjection: MediaProjection? = null

    val projectionIntent: Intent?
        get() = storedIntent?.let { Intent(it) }

    val resultCode: Int?
        get() = storedResultCode

    fun store(resultCode: Int, data: Intent, projection: MediaProjection) {
        storedProjection?.stop()
        storedIntent = Intent(data)
        storedResultCode = resultCode
        storedProjection = projection
    }

    fun hasPermission(): Boolean = storedIntent != null && storedResultCode != null

    fun getOrCreateProjection(context: Context): MediaProjection? {
        storedProjection?.let { return it }
        val resultCode = storedResultCode ?: return null
        val intent = storedIntent ?: return null
        val manager = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        return manager.getMediaProjection(resultCode, intent).also { storedProjection = it }
    }

    fun clearProjection() {
        storedProjection?.stop()
        storedProjection = null
    }
}
