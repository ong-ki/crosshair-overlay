package com.crosshair.app

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class CrosshairTileService : TileService() {

    override fun onStartListening() {
        refresh()
    }

    override fun onClick() {
        when {
            OverlayService.running.value -> OverlayService.stop(this)
            !Settings.canDrawOverlays(this) -> openApp(null)
            else -> try {
                OverlayService.start(this)
            } catch (e: IllegalStateException) {
                // Background FGS start refused (e.g. ForegroundServiceStartNotAllowedException):
                // start it from the visible activity instead.
                openApp(MainActivity.ACTION_START_OVERLAY)
            }
        }
        refresh(optimisticToggle = true)
    }

    private fun refresh(optimisticToggle: Boolean = false) {
        val tile = qsTile ?: return
        val on = OverlayService.running.value.let { if (optimisticToggle) !it else it }
        tile.state = if (on) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.app_name)
        tile.icon = Icon.createWithResource(this, R.drawable.ic_crosshair)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) tile.subtitle = if (on) "On" else "Off"
        tile.updateTile()
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    private fun openApp(action: String?) {
        val intent = Intent(this, MainActivity::class.java)
            .setAction(action)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapse(
                PendingIntent.getActivity(this, 2, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            )
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    companion object {
        /** Ask the system to re-query the tile so it reflects the current overlay state. */
        fun requestUpdate(context: Context) {
            runCatching {
                requestListeningState(context, ComponentName(context, CrosshairTileService::class.java))
            }
        }
    }
}
