package com.saif.able

import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.core.content.ContextCompat

class MyTileService : TileService() {

    override fun onClick() {
        super.onClick()
        if (!MediaProjectionHolder.hasPermission()) {
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivityAndCollapse(intent)
            qsTile?.apply {
                state = Tile.STATE_INACTIVE
                updateTile()
            }
        } else {
            val serviceIntent = Intent(this, CaptureService::class.java)
            ContextCompat.startForegroundService(this, serviceIntent)
            qsTile?.apply {
                state = Tile.STATE_ACTIVE
                updateTile()
            }
        }
    }
}
