package com.neko.camera_gps_map.data.repo

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class AppRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
}