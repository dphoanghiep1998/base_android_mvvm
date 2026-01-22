package com.neko.camera_gps_map.common.other

import android.Manifest
import android.os.Build
import androidx.annotation.RequiresApi

object Constant {
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    const val NOTIFICATION_PERMISSION = Manifest.permission.POST_NOTIFICATIONS
}