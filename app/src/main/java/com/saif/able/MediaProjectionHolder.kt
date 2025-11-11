package com.saif.able

import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager

object MediaProjectionHolder {
    private var resultCode: Int? = null
    private var resultData: Intent? = null
    private var mediaProjection: MediaProjection? = null

    fun hasPermission(): Boolean = resultCode != null && resultData != null

    fun storePermission(context: Context, resultCode: Int, data: Intent) {
        releaseProjection()
        this.resultCode = resultCode
        this.resultData = Intent(data)
        val manager = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        mediaProjection = manager.getMediaProjection(resultCode, this.resultData!!)
    }

    fun acquireProjection(context: Context): MediaProjection? {
        if (!hasPermission()) return null
        if (mediaProjection == null) {
            val manager = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            mediaProjection = manager.getMediaProjection(resultCode!!, resultData!!)
        }
        return mediaProjection
    }

    fun releaseProjection() {
        mediaProjection?.stop()
        mediaProjection = null
    }

    fun clear() {
        releaseProjection()
        resultCode = null
        resultData = null
    }
}
